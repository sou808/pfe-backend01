package com.pfe.carbontracker.dto;

import com.pfe.carbontracker.model.User;

public class UserDTO {
    private Long id;
    private String name;
    private String emailContact;
    private String role;
    private String companyName;
    private String address;
    private String phone;

    public UserDTO() {}

    public UserDTO(User user) {
        this.id           = user.getId();
        this.name         = user.getName();
        this.emailContact = user.getEmailContact();
        this.role         = user.getRole();
        this.companyName  = user.getCompanyName();
        this.address      = user.getAddress();
        this.phone        = user.getPhone();
    }

    public Long getId()                        { return id; }
    public void setId(Long id)                 { this.id = id; }
    public String getName()                    { return name; }
    public void setName(String name)           { this.name = name; }
    public String getEmailContact()            { return emailContact; }
    public void setEmailContact(String e)      { this.emailContact = e; }
    public String getRole()                    { return role; }
    public void setRole(String role)           { this.role = role; }
    public String getCompanyName()             { return companyName; }
    public void setCompanyName(String c)       { this.companyName = c; }
    public String getAddress()                 { return address; }
    public void setAddress(String address)     { this.address = address; }
    public String getPhone()                   { return phone; }
    public void setPhone(String phone)         { this.phone = phone; }
}