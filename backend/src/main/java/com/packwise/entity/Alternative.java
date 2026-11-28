package com.packwise.entity;

import jakarta.persistence.*;

/** Objet de remplacement proposé quand l'utilisateur ne possède pas un objet recommandé. */
@Entity
public class Alternative {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "item_name")
    private String itemName;
    private String name;
    private String description;
    private String qualities;
    private String drawback;
    @Column(name = "weight_grams")
    private int weightGrams;
    private String icon;
    @Column(name = "activity_codes")
    private String activityCodes;

    public Long getId() { return id; }
    public String getItemName() { return itemName; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getQualities() { return qualities; }
    public String getDrawback() { return drawback; }
    public int getWeightGrams() { return weightGrams; }
    public String getIcon() { return icon; }
    public String getActivityCodes() { return activityCodes; }
}
