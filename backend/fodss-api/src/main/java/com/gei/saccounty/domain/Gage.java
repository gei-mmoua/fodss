package com.gei.saccounty.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "SACCOUNTY_GAGE")
public class Gage {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "GAGE_ID")
    private Long id;

    @Column(name = "NAME")
    private String name;

    @Column(name = "CODE")
    private String code;

    public Gage() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}
