package com.packwise.entity;

import jakarta.persistence.*;

/** Activité prévue pendant un voyage. Le code relie l'activité à son Agent Skill. */
@Entity
public class Activity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String code;
    private String name;
    private String icon;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
}
