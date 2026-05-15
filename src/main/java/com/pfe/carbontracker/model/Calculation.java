package com.pfe.carbontracker.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "calculations")
public class Calculation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ← La relation doit avoir ce nom "user" pour que deleteByUserId fonctionne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Double scope1;
    private Double scope2;
    private Double scope3;
    private Double total;

    private String sectorName;
    private String equipmentName;
    private Integer quantity;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    // ── Getters / Setters ─────────────────────────────────────────────
    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }
    public User getUser()                       { return user; }
    public void setUser(User user)              { this.user = user; }
    public Double getScope1()                   { return scope1; }
    public void setScope1(Double scope1)        { this.scope1 = scope1; }
    public Double getScope2()                   { return scope2; }
    public void setScope2(Double scope2)        { this.scope2 = scope2; }
    public Double getScope3()                   { return scope3; }
    public void setScope3(Double scope3)        { this.scope3 = scope3; }
    public Double getTotal()                    { return total; }
    public void setTotal(Double total)          { this.total = total; }
    public String getSectorName()               { return sectorName; }
    public void setSectorName(String s)         { this.sectorName = s; }
    public String getEquipmentName()            { return equipmentName; }
    public void setEquipmentName(String e)      { this.equipmentName = e; }
    public Integer getQuantity()                { return quantity; }
    public void setQuantity(Integer quantity)   { this.quantity = quantity; }
    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime t)   { this.createdAt = t; }
}