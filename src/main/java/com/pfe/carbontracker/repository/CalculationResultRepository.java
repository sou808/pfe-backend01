package com.pfe.carbontracker.repository;

import com.pfe.carbontracker.model.CalculationResult;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CalculationResultRepository extends JpaRepository<CalculationResult, Long> {

    // FIX: user_Id (underscore) = navigation de relation JPA (user.id)
    // "userId" sans underscore cherche un champ direct → IllegalArgumentException au démarrage
    Page<CalculationResult> findByUser_IdOrderByCalculatedAtDesc(Long userId, Pageable pageable);

    Optional<CalculationResult> findByIdAndUser_Id(Long id, Long userId);

    long countByUser_Id(Long userId);

    @Query("SELECT COALESCE(SUM(c.totalValue), 0) FROM CalculationResult c WHERE c.user.id = :userId")
    double sumTotalByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(c.scope1Value), 0) FROM CalculationResult c WHERE c.user.id = :userId")
    double sumScope1ByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(c.scope2Value), 0) FROM CalculationResult c WHERE c.user.id = :userId")
    double sumScope2ByUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(SUM(c.scope3Value), 0) FROM CalculationResult c WHERE c.user.id = :userId")
    double sumScope3ByUserId(@Param("userId") Long userId);

    // FIX: JPQL ne supporte pas LIMIT — utiliser Pageable à la place
    @Query("SELECT c.sector.name FROM CalculationResult c WHERE c.user.id = :userId " +
           "GROUP BY c.sector.name ORDER BY COUNT(c) DESC")
    Page<String> findTopSectorNamesByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("SELECT c.equipmentName FROM CalculationResult c WHERE c.user.id = :userId " +
           "GROUP BY c.equipmentName ORDER BY COUNT(c) DESC")
    Page<String> findTopEquipmentNamesByUserId(@Param("userId") Long userId, Pageable pageable);

    @Modifying
    @Query("DELETE FROM CalculationResult c WHERE c.user.id = :userId")
    void deleteByUser_Id(@Param("userId") Long userId);
}
