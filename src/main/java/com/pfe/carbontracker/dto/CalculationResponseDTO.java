package com.pfe.carbontracker.dto;

import com.pfe.carbontracker.model.CalculationResult;
import java.time.LocalDateTime;

public class CalculationResponseDTO {

    public Long          id;
    public String        sectorName;
    public String        equipmentName;
    public int           quantity;
    public double        scope1;
    public double        scope2;
    public double        scope3;
    public double        total;
    public LocalDateTime calculatedAt;

    public CalculationResponseDTO() {}

    public CalculationResponseDTO(CalculationResult r) {
        this.id            = r.getId();
        this.sectorName    = r.getSector() != null ? r.getSector().getName() : "";
        this.equipmentName = r.getEquipmentName();
        this.quantity      = r.getQuantity() != null ? r.getQuantity() : 1;
        this.scope1        = r.getScope1Value() != null ? r.getScope1Value() : 0;
        this.scope2        = r.getScope2Value() != null ? r.getScope2Value() : 0;
        this.scope3        = r.getScope3Value() != null ? r.getScope3Value() : 0;
        this.total         = r.getTotalValue()  != null ? r.getTotalValue()  : 0;
        this.calculatedAt  = r.getCalculatedAt();
    }
}
