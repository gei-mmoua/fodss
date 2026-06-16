package com.gei.saccounty.repository;

import com.gei.saccounty.domain.Gage;
import com.gei.saccounty.domain.GageSeries;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface GageSeriesRepository extends JpaRepository<GageSeries, Long> {
    boolean existsByGageAndTimestamp(Gage gage, Instant timestamp);
    List<GageSeries> findTop100ByGageOrderByTimestampDesc(Gage gage);
}
