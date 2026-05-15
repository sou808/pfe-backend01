package com.pfe.carbontracker.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scope_definitions")
public class ScopeDefinition {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id", nullable = false)
    private Sector sector;

    @Column(name = "scope_number", nullable = false)
    private int scopeNumber;

    @Column(nullable = false, length = 20)
    private String label;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String formula;

    @Column(length = 30)
    private String unit = "tCO₂e";

    /**
     * Variables stockées en JSON : [{"key":"heures_vol","description":"Heures de vol annuelles"}]
     */
    @Column(name = "variables_json", columnDefinition = "TEXT")
    private String variablesJson;

    @OneToMany(mappedBy = "scope", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ScopeVariable> vars = new ArrayList<>();

    public Long getId()                           { return id; }
    public void setId(Long id)                    { this.id = id; }
    public Sector getSector()                     { return sector; }
    public void setSector(Sector s)               { this.sector = s; }
    public int getScopeNumber()                   { return scopeNumber; }
    public void setScopeNumber(int n)             { this.scopeNumber = n; }
    public String getLabel()                      { return label; }
    public void setLabel(String l)                { this.label = l; }
    public String getTitle()                      { return title; }
    public void setTitle(String t)                { this.title = t; }
    public String getDescription()                { return description; }
    public void setDescription(String d)          { this.description = d; }
    public String getFormula()                    { return formula; }
    public void setFormula(String f)              { this.formula = f; }
    public String getUnit()                       { return unit; }
    public void setUnit(String u)                 { this.unit = u; }
    public String getVariablesJson()              { return variablesJson; }
    public void setVariablesJson(String v)        { this.variablesJson = v; }
    public List<ScopeVariable> getVars()          { return vars; }
    public void setVars(List<ScopeVariable> vars) { this.vars = vars; }
}
