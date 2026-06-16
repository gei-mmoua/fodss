package com.gei.saccounty.service;

import com.gei.saccounty.domain.Gage;
import com.gei.saccounty.domain.GageSeries;
import com.gei.saccounty.repository.GageRepository;
import com.gei.saccounty.repository.GageSeriesRepository;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class GageService {

    private final RestTemplate rest = new RestTemplate();
    private final GageRepository gageRepository;
    private final GageSeriesRepository seriesRepository;
    private final CacheManager cacheManager;

    // Template expects one %s for station code
    private String sourceUrlTemplate = "https://cdec.water.ca.gov/dynamicapp/req/CSVDataServlet?Stations=%s&dur=1day";

    public GageService(GageRepository gageRepository, GageSeriesRepository seriesRepository, CacheManager cacheManager) {
        this.gageRepository = gageRepository;
        this.seriesRepository = seriesRepository;
        this.cacheManager = cacheManager;
    }

    @Scheduled(fixedDelayString = "${gage.fetch.interval.ms:300000}")
    public void fetchAndCache() {
        List<Gage> gages = gageRepository.findAll();
        for (Gage g : gages) {
            try {
                String url = String.format(Locale.ROOT, sourceUrlTemplate, g.getCode());
                String csv = rest.getForObject(url, String.class);
                if (csv == null) continue;
                List<GageSeries> parsed = parseCsv(g, csv);
                boolean savedAny = false;
                for (GageSeries s : parsed) {
                    if (!seriesRepository.existsByGageAndTimestamp(g, s.getTimestamp())) {
                        seriesRepository.save(s);
                        savedAny = true;
                    }
                }
                if (savedAny && cacheManager.getCache("gageValues") != null) {
                    cacheManager.getCache("gageValues").evict(g.getId());
                }
            } catch (Exception e) {
                // ignore individual gage failures
            }
        }
    }

    private List<GageSeries> parseCsv(Gage gage, String csv) {
        List<GageSeries> out = new ArrayList<>();
        String[] lines = csv.split("\r?\n");
        DateTimeFormatter fmt1 = DateTimeFormatter.ISO_DATE_TIME;
        DateTimeFormatter fmt2 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.ROOT);
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (line.startsWith("#")) continue;
            String[] toks = line.split(",");
            if (toks.length < 2) continue;
            String t = toks[0].trim();
            String v = toks[toks.length - 1].trim();
            try {
                Instant ts;
                try {
                    ts = Instant.parse(t);
                } catch (Exception ex) {
                    // try parse as local date time
                    LocalDateTime ldt = LocalDateTime.parse(t, fmt2);
                    ts = ldt.toInstant(ZoneOffset.UTC);
                }
                Double val = Double.parseDouble(v);
                GageSeries s = new GageSeries();
                s.setGage(gage);
                s.setTimestamp(ts);
                s.setValue(val);
                out.add(s);
            } catch (Exception ex) {
                // ignore parse errors
            }
        }
        return out;
    }

    @Cacheable(value = "gageValues", key = "#gageId")
    public List<Double> getRecentValues(Long gageId) {
        Gage g = gageRepository.findById(gageId).orElse(null);
        if (g == null) return List.of();
        var series = seriesRepository.findTop100ByGageOrderByTimestampDesc(g);
        List<Double> vals = new ArrayList<>();
        for (GageSeries s : series) vals.add(s.getValue());
        return vals;
    }
}
