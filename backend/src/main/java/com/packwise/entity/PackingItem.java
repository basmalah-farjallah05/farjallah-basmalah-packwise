package com.packwise.entity;

import jakarta.persistence.*;

/** Objet de la valise d'un voyage (entité CRUD n°2). */
@Entity
@Table(name = "packing_item")
public class PackingItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trip_id")
    private Trip trip;

    @ManyToOne(optional = false)
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private int quantity;

    /** Poids unitaire en grammes. */
    @Column(name = "weight_grams", nullable = false)
    private int weightGrams;

    /** Objet déjà rangé dans la valise. */
    @Column(nullable = false)
    private boolean packed;

    /** false = "Je ne l'ai pas" : l'objet est manquant et des alternatives sont proposées. */
    @Column(nullable = false)
    private boolean owned = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemSource source = ItemSource.MANUAL;

    @Column(name = "source_detail")
    private String sourceDetail;

    /** Nom de l'objet d'origine si celui-ci a été remplacé par une alternative. */
    @Column(name = "replaced_from")
    private String replacedFrom;

    public int getTotalWeightGrams() { return weightGrams * quantity; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Trip getTrip() { return trip; }
    public void setTrip(Trip trip) { this.trip = trip; }
    public Category getCategory() { return category; }
    public void setCategory(Category category) { this.category = category; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public int getWeightGrams() { return weightGrams; }
    public void setWeightGrams(int weightGrams) { this.weightGrams = weightGrams; }
    public boolean isPacked() { return packed; }
    public void setPacked(boolean packed) { this.packed = packed; }
    public boolean isOwned() { return owned; }
    public void setOwned(boolean owned) { this.owned = owned; }
    public ItemSource getSource() { return source; }
    public void setSource(ItemSource source) { this.source = source; }
    public String getSourceDetail() { return sourceDetail; }
    public void setSourceDetail(String sourceDetail) { this.sourceDetail = sourceDetail; }
    public String getReplacedFrom() { return replacedFrom; }
    public void setReplacedFrom(String replacedFrom) { this.replacedFrom = replacedFrom; }
}
