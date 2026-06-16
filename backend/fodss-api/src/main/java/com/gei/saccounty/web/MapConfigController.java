package com.gei.saccounty.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gei.saccounty.domain.MapConfig;
import com.gei.saccounty.repository.MapConfigRepository;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/service/maps")
public class MapConfigController {

    private final MapConfigRepository repo;
    private final ObjectMapper mapper;

    public MapConfigController(MapConfigRepository repo, ObjectMapper mapper) {
        this.repo = repo; this.mapper = mapper;
    }

    @GetMapping(value = "/{app}/config", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getConfig(@PathVariable String app) {
        MapConfig cfg = repo.findByAppId(app);
        if (cfg == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(cfg.getConfigJson());
    }

    @PostMapping(value = "/{app}/config", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> saveConfig(@PathVariable String app, @RequestBody String payload) {
        MapConfig cfg = repo.findByAppId(app);
        if (cfg == null) { cfg = new MapConfig(); cfg.setAppId(app); cfg.setCreatedAt(Instant.now()); }
        cfg.setConfigJson(payload);
        cfg.setUpdatedAt(Instant.now());
        repo.save(cfg);
        return ResponseEntity.ok().build();
    }
}
