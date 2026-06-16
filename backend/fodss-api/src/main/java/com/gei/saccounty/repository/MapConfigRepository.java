package com.gei.saccounty.repository;

import com.gei.saccounty.domain.MapConfig;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MapConfigRepository extends JpaRepository<MapConfig, Long> {
    MapConfig findByAppId(String appId);
}
