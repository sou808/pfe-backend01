package com.pfe.carbontracker.model;

import jakarta.persistence.*;

@Entity
@Table(name = "calculation_inputs")
public class CalculationInput {

   @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "calculation_id", nullable = false)
   private Calculation calculation;

   @Column(name = "var_key", nullable = false, length = 80)
   private String key;

   // FIX: était Double (objet) → double (primitif) pour éviter l'ALTER DDL
   // qui échoue si l'user PostgreSQL n'est pas propriétaire de la table
   @Column(nullable = false)
   private double value;

   public Long getId()                        { return id; }
   public void setId(Long id)                 { this.id = id; }
   public Calculation getCalculation()        { return calculation; }
   public void setCalculation(Calculation c)  { this.calculation = c; }
   public String getKey()                     { return key; }
   public void setKey(String k)               { this.key = k; }
   public double getValue()                   { return value; }
   public void setValue(double v)             { this.value = v; }
}
