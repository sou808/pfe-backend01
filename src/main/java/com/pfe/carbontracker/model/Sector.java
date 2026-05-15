package com.pfe.carbontracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sectors")
public class Sector {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 20)
    private String icon;

    @Column(length = 20)
    private String color;

    @Column(name = "unit_label", length = 50)
    private String unitLabel;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToMany(mappedBy = "sector", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("scopeNumber ASC")
    private List<ScopeDefinition> scopes = new ArrayList<>();

    @OneToMany(mappedBy = "sector", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<EquipmentPreset> equipments = new ArrayList<>();

    // ── Getters / Setters ────────────────────────────────────────────────
    public Long              getId()                              { return id; }
    public void              setId(Long id)                       { this.id = id; }
    public String            getName()                            { return name; }
    public void              setName(String name)                 { this.name = name; }
    public String            getDescription()                     { return description; }
    public void              setDescription(String description)   { this.description = description; }
    public String            getIcon()                            { return icon; }
    public void              setIcon(String icon)                 { this.icon = icon; }
    public String            getColor()                           { return color; }
    public void              setColor(String color)               { this.color = color; }
    public String            getUnitLabel()                       { return unitLabel; }
    public void              setUnitLabel(String unitLabel)       { this.unitLabel = unitLabel; }
    public LocalDateTime     getCreatedAt()                       { return createdAt; }
    public void              setCreatedAt(LocalDateTime v)        { this.createdAt = v; }
    public List<ScopeDefinition>  getScopes()                    { return scopes; }
    public void              setScopes(List<ScopeDefinition> s)   { this.scopes = s; }
    public List<EquipmentPreset>  getEquipments()                { return equipments; }
    public void              setEquipments(List<EquipmentPreset> e){ this.equipments = e; }
}