package com.pfe.carbontracker.repository;

import com.pfe.carbontracker.model.EquipmentPreset;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EquipmentRepository extends JpaRepository<EquipmentPreset, Long> {
    List<EquipmentPreset> findBySectorId(Long sectorId);
}
