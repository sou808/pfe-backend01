package com.pfe.carbontracker.dto;

import java.util.List;
import java.util.Map;

public class SectorDTO {

    public Long   id;
    public String name;
    public String description;
    public String icon;
    public String color;
    public String unitLabel;
    public List<ScopeDefDTO>  scopes;
    public List<EquipmentDTO> equipments;

    public static class ScopeDefDTO {
        public Long   id;
        public int    scopeNumber;
        public String label;
        public String title;
        public String description;
        public String formula;
        public String norm;      // source normative
        public String unit;
        public List<Map<String, String>> variables;
    }

    public static class EquipmentDTO {
        public Long   id;
        public String name;
        public String manufacturer;
        public String family;
        public String category;      // Militaire / Commercial / Affaires...
        public String subcategory;   // Type précis
        public String approxNote;
        public List<String>          changedParams;   // params qui changent vs autre type
        public List<Map<String, String>> specs;
        public Map<String, Double>   presetValues;
    }

    public static class VarDTO {
        public Long   id;
        public String key;
        public String description;
    }

    public static class SpecDTO {
        public String label;
        public String value;
        public String icon;
    }

    public static class SectorRequest {
        public String name;
        public String description;
        public String icon;
        public String color;
        public String unitLabel;
        public List<ScopeRequest> scopes;
    }

    public static class ScopeRequest {
        public int    scopeNumber;
        public String label;
        public String title;
        public String description;
        public String formula;
        public String norm;
        public String unit;
        public List<Map<String, String>> variables;
    }

    public static class EquipmentRequest {
        public String name;
        public String manufacturer;
        public String family;
        public String category;
        public String subcategory;
        public String approxNote;
        public List<String>          changedParams;
        public Map<String, Double>   presetValues;
        public List<Map<String, String>> specs;
    }
}
