package com.pfe.carbontracker.mapper;

import com.pfe.carbontracker.dto.SectorDTO;
import com.pfe.carbontracker.model.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;
import java.util.stream.Collectors;

public class SectorMapper {

    private static final ObjectMapper mapper = new ObjectMapper();

    private SectorMapper() {}

    public static SectorDTO toDTO(Sector sector) {
        SectorDTO dto   = new SectorDTO();
        dto.id          = sector.getId();
        dto.name        = sector.getName();
        dto.description = sector.getDescription();
        dto.icon        = sector.getIcon();
        dto.color       = sector.getColor();
        dto.unitLabel   = sector.getUnitLabel();

        dto.scopes = sector.getScopes().stream()
            .map(SectorMapper::mapScope)
            .collect(Collectors.toList());

        dto.equipments = sector.getEquipments().stream()
            .map(SectorMapper::mapEquipment)
            .collect(Collectors.toList());

        return dto;
    }

    private static SectorDTO.ScopeDefDTO mapScope(ScopeDefinition sc) {
        SectorDTO.ScopeDefDTO sdto = new SectorDTO.ScopeDefDTO();
        sdto.id          = sc.getId();
        sdto.scopeNumber = sc.getScopeNumber();
        sdto.label       = sc.getLabel();
        sdto.title       = sc.getTitle();
        sdto.description = sc.getDescription();
        sdto.formula     = sc.getFormula();
        sdto.unit        = sc.getUnit();
        sdto.variables   = parseVariablesJson(sc.getVariablesJson());
        return sdto;
    }

    private static SectorDTO.EquipmentDTO mapEquipment(EquipmentPreset eq) {
        SectorDTO.EquipmentDTO edto = new SectorDTO.EquipmentDTO();
        edto.id           = eq.getId();
        edto.name         = eq.getName();
        edto.manufacturer = eq.getManufacturer();
        edto.family       = eq.getFamily();
        edto.category     = eq.getCategory();

        // specs from equipment_specs table
        edto.specs = eq.getSpecs().stream()
            .sorted(Comparator.comparingInt(s -> (s.getSortOrder() == null ? 0 : s.getSortOrder())))
            .map(SectorMapper::mapSpec)
            .collect(Collectors.toList());

        // presetValues from JSON column
        edto.presetValues = parsePresetValuesJson(eq.getPresetValuesJson());

        return edto;
    }

    private static Map<String, String> mapSpec(EquipmentSpec sp) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("label", sp.getLabel() != null ? sp.getLabel() : "");
        m.put("value", sp.getValue() != null ? sp.getValue() : "");
        m.put("icon",  sp.getIcon()  != null ? sp.getIcon()  : "");
        return m;
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, String>> parseVariablesJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyList();
        try { return mapper.readValue(json, new TypeReference<List<Map<String, String>>>() {}); }
        catch (Exception e) { return Collections.emptyList(); }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Double> parsePresetValuesJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        try { return mapper.readValue(json, new TypeReference<Map<String, Double>>() {}); }
        catch (Exception e) { return Collections.emptyMap(); }
    }
}
