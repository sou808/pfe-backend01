package com.pfe.carbontracker.dto;

public class UserStatsDTO {

    public long   totalCalcs;
    public double totalCO2;
    public double scope1;
    public double scope2;
    public double scope3;
    public String topSector;
    public String topEquipment;

    public UserStatsDTO() {}

    public UserStatsDTO(long totalCalcs, double totalCO2,
                        double scope1, double scope2, double scope3,
                        String topSector, String topEquipment) {
        this.totalCalcs   = totalCalcs;
        this.totalCO2     = totalCO2;
        this.scope1       = scope1;
        this.scope2       = scope2;
        this.scope3       = scope3;
        this.topSector    = topSector;
        this.topEquipment = topEquipment;
    }
}
