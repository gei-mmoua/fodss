package com.gei.saccounty.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "SACCOUNTY_ACCESS_ROLE")
public class Role {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "ACCESS_ROLE_ID")
    private Long id;

    @Column(name = "ACCESS_ROLE_NAME")
    private String name;

    public Role() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
