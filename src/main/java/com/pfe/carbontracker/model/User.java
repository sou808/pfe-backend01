package com.pfe.carbontracker.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true, nullable = false)
    private String emailContact;

    @JsonIgnore
    private String password;

    private String role;

    private String companyName;

    // FIX : EAGER évite le LazyInitializationException hors session JPA
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = true)
    @JsonIgnore
    private Company company;

    private String address;
    private String phone;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmailContact() { return emailContact; }
    public void setEmailContact(String e) { this.emailContact = e; }

    public String getPassword() { return password; }
    public void setPassword(String p) { this.password = p; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String c) { this.companyName = c; }

    public Company getCompany() { return company; }
    public void setCompany(Company company) { this.company = company; }

    public String getAddress() { return address; }
    public void setAddress(String a) { this.address = a; }

    public String getPhone() { return phone; }
    public void setPhone(String p) { this.phone = p; }
}