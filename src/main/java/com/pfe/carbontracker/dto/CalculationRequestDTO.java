package com.pfe.carbontracker.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * Corps de la requête POST /api/calculations
 * Envoyé par le frontend Angular (CalculatorComponent).
 */
public class CalculationRequestDTO {

    @NotNull(message = "sectorId est requis")
    private Long sectorId;

    @NotNull(message = "equipmentId est requis")
    private Long equipmentId;

    @Min(value = 1, message = "La quantité doit être >= 1")
    private int quantity;

    /**
     * Valeurs des variables saisies par l'utilisateur.
     * Ex : {"heures_vol": 3500, "consommation_horaire": 2200, ...}
     * nb_appareils est injecté automatiquement depuis quantity.
     */
    @NotNull(message = "Les inputs sont requis")
    private Map<String, Double> inputs;

    /**
     * Indices des scopes à calculer : [0, 1, 2]
     * Si null → tous les scopes sont calculés.
     */
    private List<Integer> selectedScopes;

    // ── Getters / Setters ────────────────────────────────────────────────
    public Long              getSectorId()        { return sectorId; }
    public void              setSectorId(Long v)  { this.sectorId = v; }

    public Long              getEquipmentId()       { return equipmentId; }
    public void              setEquipmentId(Long v) { this.equipmentId = v; }

    public int               getQuantity()        { return quantity; }
    public void              setQuantity(int v)   { this.quantity = v; }

    public Map<String,Double> getInputs()          { return inputs; }
    public void               setInputs(Map<String,Double> v) { this.inputs = v; }

    public List<Integer>     getSelectedScopes()          { return selectedScopes; }
    public void              setSelectedScopes(List<Integer> v) { this.selectedScopes = v; }
}