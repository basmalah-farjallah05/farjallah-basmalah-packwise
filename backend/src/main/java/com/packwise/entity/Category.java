package com.packwise.entity;

import jakarta.persistence.*;

/** Catégorie d'objets (Vêtements, Accessoires, ...). Données de référence. */
@Entity
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String icon;
    @Column(name = "sort_order")
    private int sortOrder;

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getIcon() { return icon; }
    public int getSortOrder() { return sortOrder; }
}
