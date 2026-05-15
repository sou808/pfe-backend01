package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.SectorDTO;
import com.pfe.carbontracker.mapper.SectorMapper;
import com.pfe.carbontracker.model.Sector;
import com.pfe.carbontracker.repository.SectorRepository;
import com.pfe.carbontracker.service.SectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/sectors")
@CrossOrigin(origins = "*")
public class SectorController {

    private static final Logger log = LoggerFactory.getLogger(SectorController.class);

    private final SectorRepository sectorRepo;
    private final SectorService    sectorService;

    public SectorController(SectorRepository sectorRepo, SectorService sectorService) {
        this.sectorRepo    = sectorRepo;
        this.sectorService = sectorService;
    }

    // ── PUBLIC : GET all sectors ─────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<SectorDTO>> getAllSectors() {
        log.info(">>> GET /api/sectors HIT");
        List<Sector> sectors = sectorRepo.findAll();
        List<SectorDTO> dtos = sectors.stream()
                .map(SectorMapper::toDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectorDTO> getSectorById(@PathVariable Long id) {
        return sectorRepo.findById(id)
                .map(SectorMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ── ADMIN : CREATE ────────────────────────────────────────────────────
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SectorDTO> createSector(@RequestBody SectorDTO.SectorRequest req) {
        SectorDTO created = sectorService.create(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ── ADMIN : UPDATE ────────────────────────────────────────────────────
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SectorDTO> updateSector(@PathVariable Long id,
                                                   @RequestBody SectorDTO.SectorRequest req) {
        return ResponseEntity.ok(sectorService.update(id, req));
    }

    // ── ADMIN : DELETE ────────────────────────────────────────────────────
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSector(@PathVariable Long id) {
        sectorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // ── ADMIN : EQUIPMENT CRUD ────────────────────────────────────────────
    @PostMapping("/{sectorId}/equipments")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SectorDTO.EquipmentDTO> addEquipment(
            @PathVariable Long sectorId,
            @RequestBody SectorDTO.EquipmentRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(sectorService.addEquipment(sectorId, req));
    }

    @PutMapping("/equipments/{eqId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SectorDTO.EquipmentDTO> updateEquipment(
            @PathVariable Long eqId,
            @RequestBody SectorDTO.EquipmentRequest req) {
        return ResponseEntity.ok(sectorService.updateEquipment(eqId, req));
    }

    @DeleteMapping("/equipments/{eqId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long eqId) {
        sectorService.deleteEquipment(eqId);
        return ResponseEntity.noContent().build();
    }
}
