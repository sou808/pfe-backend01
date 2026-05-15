package com.pfe.carbontracker.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "calculation_results")
public class CalculationResult {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sector_id")
    private Sector sector;

    @Column(name = "equipment_name", length = 150)
    private String equipmentName;

    @Column(name = "equipment_category", length = 100)
    private String equipmentCategory;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(name = "scope1_value", nullable = false)
    private Double scope1Value = 0.0;

    @Column(name = "scope2_value", nullable = false)
    private Double scope2Value = 0.0;

    @Column(name = "scope3_value", nullable = false)
    private Double scope3Value = 0.0;

    @Column(name = "total_value", nullable = false)
    private Double totalValue;

    @Column(name = "inputs_json", columnDefinition = "TEXT")
    private String inputsJson;

    @Column(name = "calculated_at")
    private LocalDateTime calculatedAt = LocalDateTime.now();

    public Long getId()                          { return id; }
    public void setId(Long id)                   { this.id = id; }
    public User getUser()                        { return user; }
    public void setUser(User u)                  { this.user = u; }
    public Sector getSector()                    { return sector; }
    public void setSector(Sector s)              { this.sector = s; }
    public String getEquipmentName()             { return equipmentName; }
    public void setEquipmentName(String e)       { this.equipmentName = e; }
    public String getEquipmentCategory()         { return equipmentCategory; }
    public void setEquipmentCategory(String e)   { this.equipmentCategory = e; }
    public Integer getQuantity()                 { return quantity; }
    public void setQuantity(Integer q)           { this.quantity = q; }
    public Double getScope1Value()               { return scope1Value; }
    public void setScope1Value(Double s)         { this.scope1Value = s; }
    public Double getScope2Value()               { return scope2Value; }
    public void setScope2Value(Double s)         { this.scope2Value = s; }
    public Double getScope3Value()               { return scope3Value; }
    public void setScope3Value(Double s)         { this.scope3Value = s; }
    public Double getTotalValue()                { return totalValue; }
    public void setTotalValue(Double t)          { this.totalValue = t; }
    public String getInputsJson()                { return inputsJson; }
    public void setInputsJson(String j)          { this.inputsJson = j; }
    public LocalDateTime getCalculatedAt()       { return calculatedAt; }
    public void setCalculatedAt(LocalDateTime t) { this.calculatedAt = t; }

    // Helper: expose userId for repository queries
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }
}
