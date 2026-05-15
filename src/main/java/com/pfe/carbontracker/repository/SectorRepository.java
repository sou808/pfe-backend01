package com.pfe.carbontracker.repository;

import com.pfe.carbontracker.model.Sector;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface SectorRepository extends JpaRepository<Sector, Long> {

    @Query("SELECT DISTINCT s FROM Sector s LEFT JOIN FETCH s.scopes ORDER BY s.id")
    List<Sector> findAllWithScopes();

    @Query("SELECT DISTINCT s FROM Sector s LEFT JOIN FETCH s.scopes sc LEFT JOIN FETCH sc.vars ORDER BY s.id")
    List<Sector> findAllWithScopeVars();

    @Query("SELECT DISTINCT s FROM Sector s LEFT JOIN FETCH s.equipments eq LEFT JOIN FETCH eq.specs ORDER BY s.id")
    List<Sector> findAllWithEquipmentSpecs();
}
