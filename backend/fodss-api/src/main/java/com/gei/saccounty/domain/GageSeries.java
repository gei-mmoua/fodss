package com.gei.saccounty.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SACCOUNTY_GAGE_SERIES")
public class GageSeries {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "GAGE_SERIES_ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "GAGE_ID")
    private Gage gage;

    @Column(name = "TS")
    private Instant timestamp;

    @Column(name = "VALUE")
    private Double value;

    public GageSeries() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Gage getGage() { return gage; }
    public void setGage(Gage gage) { this.gage = gage; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Double getValue() { return value; }
    public void setValue(Double value) { this.value = value; }
}
