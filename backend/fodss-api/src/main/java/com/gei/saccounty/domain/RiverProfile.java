package com.gei.saccounty.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "SACCOUNTY_RIVER_PROFILE")
public class RiverProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "RIVER_PROFILE_ID")
    private Long id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "GEOMETRY")
    private String geometry; // stored as GeoJSON or WKT depending on source

    public RiverProfile() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGeometry() { return geometry; }
    public void setGeometry(String geometry) { this.geometry = geometry; }
}
