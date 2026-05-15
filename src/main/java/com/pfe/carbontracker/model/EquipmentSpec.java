package com.pfe.carbontracker.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "equipment_specs")
public class EquipmentSpec {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "equipment_id", nullable = false)
    @JsonIgnore
    private EquipmentPreset equipment;

    @Column(length = 150)
    private String label;

    @Column(length = 255)
    private String value;

    @Column(length = 50)
    private String icon;

    @Column(name = "sort_order")
    private Integer sortOrder;

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public EquipmentPreset getEquipment()        { return equipment; }
    public void setEquipment(EquipmentPreset e)  { this.equipment = e; }
    public String getLabel()                     { return label; }
    public void setLabel(String l)               { this.label = l; }
    public String getValue()                     { return value; }
    public void setValue(String v)               { this.value = v; }
    public String getIcon()                      { return icon; }
    public void setIcon(String i)                { this.icon = i; }
    public Integer getSortOrder()                { return sortOrder; }
    public void setSortOrder(Integer s)          { this.sortOrder = s; }
}
