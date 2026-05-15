package com.pfe.carbontracker.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Un modèle d'équipement.
 * Hiérarchie : Sector → category (ex: "Militaire") → subcategory (ex: "Rafale F3-R")
 *
 * category    = la catégorie (Militaire / Commercial / Affaires)
 * subcategory = le type précis / modèle
 * family      = description courte de la famille
 */
@Entity
@Table(name = "equipment_presets")
public class EquipmentPreset {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String manufacturer;
    private String family;

    /** ex: "Militaire", "Commercial", "Affaires", "Poids Lourd", "Hôpital"... */
    private String category;

    /** ex: "Chasse polyvalent", "Long courrier", "Jet léger"... */
    private String subcategory;

    /** Paramètres qui changent vs. l'autre type de la même catégorie */
    @Column(name = "changed_params_json", columnDefinition = "TEXT")
    private String changedParamsJson;

    /** Note d'approximation spécifique à ce modèle */
    @Column(name = "approx_note", columnDefinition = "TEXT")
    private String approxNote;

    @Column(name = "preset_values_json", columnDefinition = "TEXT")
    private String presetValuesJson;

    @OneToMany(mappedBy = "equipment", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sortOrder ASC")
    private List<EquipmentSpec> specs = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id")
    @JsonIgnore
    private Sector sector;

    public EquipmentPreset() {}

    public Long   getId()                       { return id; }
    public void   setId(Long v)                 { this.id = v; }
    public String getName()                     { return name; }
    public void   setName(String v)             { this.name = v; }
    public String getManufacturer()             { return manufacturer; }
    public void   setManufacturer(String v)     { this.manufacturer = v; }
    public String getFamily()                   { return family; }
    public void   setFamily(String v)           { this.family = v; }
    public String getCategory()                 { return category; }
    public void   setCategory(String v)         { this.category = v; }
    public String getSubcategory()              { return subcategory; }
    public void   setSubcategory(String v)      { this.subcategory = v; }
    public String getChangedParamsJson()        { return changedParamsJson; }
    public void   setChangedParamsJson(String v){ this.changedParamsJson = v; }
    public String getApproxNote()               { return approxNote; }
    public void   setApproxNote(String v)       { this.approxNote = v; }
    public String getPresetValuesJson()         { return presetValuesJson; }
    public void   setPresetValuesJson(String v) { this.presetValuesJson = v; }
    public List<EquipmentSpec> getSpecs()       { return specs; }
    public void   setSpecs(List<EquipmentSpec> v){ this.specs = v; }
    public Sector getSector()                   { return sector; }
    public void   setSector(Sector v)           { this.sector = v; }
}
