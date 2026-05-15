package com.pfe.carbontracker.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pfe.carbontracker.dto.SectorDTO;
import com.pfe.carbontracker.model.*;
import com.pfe.carbontracker.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class SectorService {

    private final SectorRepository    sectorRepo;
    private final EquipmentRepository equipmentRepo;
    private final ObjectMapper        mapper = new ObjectMapper();

    public SectorService(SectorRepository sectorRepo, EquipmentRepository equipmentRepo) {
        this.sectorRepo    = sectorRepo;
        this.equipmentRepo = equipmentRepo;
    }

    @Transactional(readOnly = true)
    public List<SectorDTO> getAll() {
        return sectorRepo.findAll().stream().map(this::toDTO).toList();
    }

    @Transactional(readOnly = true)
    public SectorDTO getById(Long id) { return toDTO(findSector(id)); }

    public SectorDTO create(SectorDTO.SectorRequest req) {
        Sector s = new Sector(); applyRequest(req, s); return toDTO(sectorRepo.save(s));
    }

    public SectorDTO update(Long id, SectorDTO.SectorRequest req) {
        Sector s = findSector(id);
        s.getScopes().clear(); s.getEquipments().clear();
        applyRequest(req, s); return toDTO(sectorRepo.save(s));
    }

    public void delete(Long id) {
        if (!sectorRepo.existsById(id))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Secteur introuvable");
        sectorRepo.deleteById(id);
    }

    public SectorDTO.EquipmentDTO addEquipment(Long sectorId, SectorDTO.EquipmentRequest req) {
        Sector s = findSector(sectorId);
        EquipmentPreset eq = new EquipmentPreset();
        applyEquipmentRequest(req, eq, s);
        return toEquipmentDTO(equipmentRepo.save(eq));
    }

    public SectorDTO.EquipmentDTO updateEquipment(Long eqId, SectorDTO.EquipmentRequest req) {
        EquipmentPreset eq = findEquipment(eqId);
        applyEquipmentRequest(req, eq, eq.getSector());
        return toEquipmentDTO(equipmentRepo.save(eq));
    }

    public void deleteEquipment(Long eqId) {
        if (!equipmentRepo.existsById(eqId))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipement introuvable");
        equipmentRepo.deleteById(eqId);
    }

    // ── entity → DTO ──────────────────────────────────────────────────────
    public SectorDTO toDTO(Sector s) {
        SectorDTO dto   = new SectorDTO();
        dto.id          = s.getId();
        dto.name        = s.getName();
        dto.description = s.getDescription();
        dto.icon        = s.getIcon();
        dto.color       = s.getColor();
        dto.unitLabel   = s.getUnitLabel();
        dto.scopes      = s.getScopes().stream()
                           .sorted(Comparator.comparingInt(ScopeDefinition::getScopeNumber))
                           .map(this::toScopeDTO).toList();
        dto.equipments  = s.getEquipments().stream().map(this::toEquipmentDTO).toList();
        return dto;
    }

    private SectorDTO.ScopeDefDTO toScopeDTO(ScopeDefinition sc) {
        SectorDTO.ScopeDefDTO d = new SectorDTO.ScopeDefDTO();
        d.id          = sc.getId();
        d.scopeNumber = sc.getScopeNumber();
        d.label       = sc.getLabel();
        d.title       = sc.getTitle();
        d.description = sc.getDescription();
        d.formula     = sc.getFormula();
        d.unit        = sc.getUnit();
        d.variables   = fromJson(sc.getVariablesJson(), new TypeReference<List<Map<String,String>>>(){});
        return d;
    }

    public SectorDTO.EquipmentDTO toEquipmentDTO(EquipmentPreset eq) {
        SectorDTO.EquipmentDTO d = new SectorDTO.EquipmentDTO();
        d.id           = eq.getId();
        d.name         = eq.getName();
        d.manufacturer = eq.getManufacturer();
        d.family       = eq.getFamily();
        d.category     = eq.getCategory();
        d.subcategory  = eq.getSubcategory();
        d.approxNote   = eq.getApproxNote();
        d.changedParams= fromJson(eq.getChangedParamsJson(), new TypeReference<List<String>>(){});
        d.presetValues = fromJson(eq.getPresetValuesJson(), new TypeReference<Map<String,Double>>(){});
        d.specs = eq.getSpecs().stream()
                .sorted(Comparator.comparingInt(s -> (s.getSortOrder() == null ? 0 : s.getSortOrder())))
                .map(sp -> {
                    Map<String,String> m = new LinkedHashMap<>();
                    m.put("label", sp.getLabel() != null ? sp.getLabel() : "");
                    m.put("value", sp.getValue() != null ? sp.getValue() : "");
                    m.put("icon",  sp.getIcon()  != null ? sp.getIcon()  : "");
                    return m;
                }).toList();
        return d;
    }

    // ── request → entity ──────────────────────────────────────────────────
    private void applyRequest(SectorDTO.SectorRequest req, Sector s) {
        s.setName(req.name != null ? req.name.trim() : "");
        s.setDescription(req.description);
        s.setIcon(req.icon != null ? req.icon.trim() : "🏭");
        s.setColor(req.color);
        s.setUnitLabel(req.unitLabel != null ? req.unitLabel.trim() : "unité");
        if (req.scopes != null) {
            for (int i = 0; i < req.scopes.size(); i++) {
                SectorDTO.ScopeRequest sr = req.scopes.get(i);
                ScopeDefinition sc = new ScopeDefinition();
                sc.setScopeNumber(sr.scopeNumber > 0 ? sr.scopeNumber : i + 1);
                sc.setLabel(sr.label  != null ? sr.label  : "Scope " + (i+1));
                sc.setTitle(sr.title  != null ? sr.title  : "");
                sc.setDescription(sr.description);
                sc.setFormula(sr.formula != null ? sr.formula.trim() : "0");
                sc.setUnit(sr.unit != null ? sr.unit : "tCO₂e");
                sc.setVariablesJson(toJson(sr.variables));
                sc.setSector(s);
                s.getScopes().add(sc);
            }
        }
    }

    private void applyEquipmentRequest(SectorDTO.EquipmentRequest req, EquipmentPreset eq, Sector sector) {
        eq.setName(req.name != null ? req.name.trim() : "");
        eq.setManufacturer(req.manufacturer);
        eq.setFamily(req.family);
        eq.setCategory(req.category);
        eq.setSubcategory(req.subcategory);
        eq.setApproxNote(req.approxNote);
        eq.setChangedParamsJson(toJson(req.changedParams));
        eq.setPresetValuesJson(toJson(req.presetValues));
        eq.setSector(sector);
        eq.getSpecs().clear();
        if (req.specs != null) {
            for (int i = 0; i < req.specs.size(); i++) {
                Map<String,String> sp = req.specs.get(i);
                EquipmentSpec spec = new EquipmentSpec();
                spec.setLabel(sp.get("label"));
                spec.setValue(sp.get("value"));
                spec.setIcon(sp.get("icon"));
                spec.setSortOrder(i);
                spec.setEquipment(eq);
                eq.getSpecs().add(spec);
            }
        }
    }

    private Sector findSector(Long id) {
        return sectorRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Secteur introuvable : id="+id));
    }
    private EquipmentPreset findEquipment(Long id) {
        return equipmentRepo.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Équipement introuvable : id="+id));
    }
    private String toJson(Object o) {
        if (o == null) return "[]";
        try { return mapper.writeValueAsString(o); } catch (Exception e) { return "[]"; }
    }
    @SuppressWarnings("unchecked")
    private <T> T fromJson(String json, TypeReference<T> type) {
        if (json == null || json.isBlank()) {
            try { return mapper.readValue("[]", type); } catch (Exception ex) { return (T) new ArrayList<>(); }
        }
        try { return mapper.readValue(json, type); } catch (Exception e) { return (T) new ArrayList<>(); }
    }
}
