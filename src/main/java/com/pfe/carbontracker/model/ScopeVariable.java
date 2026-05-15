package com.pfe.carbontracker.model;


import jakarta.persistence.*;

@Entity
@Table(name = "scope_variables")
public class ScopeVariable {

   @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

   @ManyToOne(fetch = FetchType.LAZY)
   @JoinColumn(name = "scope_id", nullable = false)
   private ScopeDefinition scope;

   @Column(name = "var_key", nullable = false, length = 80)
   private String key;

   @Column(length = 255)
   private String description;

   public Long getId()                   { return id; }
   public void setId(Long id)            { this.id = id; }
   public ScopeDefinition getScope()     { return scope; }
   public void setScope(ScopeDefinition s){ this.scope = s; }
   public String getKey()                { return key; }
   public void setKey(String k)          { this.key = k; }
   public String getDescription()        { return description; }
   public void setDescription(String d)  { this.description = d; }
}