package com.pfe.carbontracker.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pfe.carbontracker.dto.CalculationRequestDTO;
import com.pfe.carbontracker.dto.CalculationResponseDTO;
import com.pfe.carbontracker.dto.UserStatsDTO;
import com.pfe.carbontracker.model.*;
import com.pfe.carbontracker.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
@Transactional
public class CalculationService {

    private final SectorRepository            sectorRepo;
    private final EquipmentRepository         equipmentRepo;
    private final CalculationResultRepository resultRepo;
    private final UserRepository              userRepo;
    private final ObjectMapper                mapper = new ObjectMapper();

    public CalculationService(SectorRepository            sectorRepo,
                               EquipmentRepository         equipmentRepo,
                               CalculationResultRepository resultRepo,
                               UserRepository              userRepo) {
        this.sectorRepo    = sectorRepo;
        this.equipmentRepo = equipmentRepo;
        this.resultRepo    = resultRepo;
        this.userRepo      = userRepo;
    }

    // ── CALCULATE ────────────────────────────────────────────────────────

    public CalculationResponseDTO calculate(Long userId, CalculationRequestDTO req) {

        Sector sector = sectorRepo.findById(req.getSectorId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Secteur introuvable : id=" + req.getSectorId()));

        EquipmentPreset equipment = equipmentRepo.findById(req.getEquipmentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Équipement introuvable : id=" + req.getEquipmentId()));

        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable : id=" + userId));

        Map<String, Double> inputs = new HashMap<>(req.getInputs());
        inputs.put("nb_appareils", (double) req.getQuantity());

        List<ScopeDefinition> scopes = sector.getScopes().stream()
                .sorted(Comparator.comparingInt(ScopeDefinition::getScopeNumber))
                .toList();

        double s1 = 0, s2 = 0, s3 = 0;
        for (int i = 0; i < scopes.size(); i++) {
            if (req.getSelectedScopes() != null && !req.getSelectedScopes().contains(i)) continue;
            double val = evalFormula(scopes.get(i).getFormula(), inputs);
            if      (i == 0) s1 = val;
            else if (i == 1) s2 = val;
            else if (i == 2) s3 = val;
        }
        double total = s1 + s2 + s3;

        CalculationResult result = new CalculationResult();
        result.setUser(user);
        result.setSector(sector);
        result.setEquipmentName(equipment.getName());
        result.setEquipmentCategory(equipment.getCategory());
        result.setQuantity(req.getQuantity());
        result.setScope1Value(s1);
        result.setScope2Value(s2);
        result.setScope3Value(s3);
        result.setTotalValue(total);
        result.setInputsJson(toJson(inputs));

        CalculationResult saved = resultRepo.save(result);
        return new CalculationResponseDTO(saved);
    }

    // ── HISTORIQUE ───────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<CalculationResponseDTO> getHistory(Long userId, int page, int size) {
        if (page < 0)   page = 0;
        if (size < 1)   size = 10;
        if (size > 100) size = 100;
        Pageable pageable = PageRequest.of(page, size);
        // FIX: user_Id (navigation relation)
        return resultRepo.findByUser_IdOrderByCalculatedAtDesc(userId, pageable)
                .map(CalculationResponseDTO::new);
    }

    // ── STATS ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public UserStatsDTO getStats(Long userId) {
        long   total   = resultRepo.countByUser_Id(userId);
        double co2e    = resultRepo.sumTotalByUserId(userId);
        double scope1  = resultRepo.sumScope1ByUserId(userId);
        double scope2  = resultRepo.sumScope2ByUserId(userId);
        double scope3  = resultRepo.sumScope3ByUserId(userId);
        // FIX: LIMIT remplacé par Pageable(0,1)
        String topSect = resultRepo.findTopSectorNamesByUserId(userId, PageRequest.of(0, 1))
                .stream().findFirst().orElse("—");
        String topEq   = resultRepo.findTopEquipmentNamesByUserId(userId, PageRequest.of(0, 1))
                .stream().findFirst().orElse("—");
        return new UserStatsDTO(total, co2e, scope1, scope2, scope3, topSect, topEq);
    }

    // ── SUPPRESSION ──────────────────────────────────────────────────────

    public void deleteCalculation(Long userId, Long calcId) {
        // FIX: user_Id navigation
        resultRepo.findByIdAndUser_Id(calcId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Calcul introuvable ou non autorisé : id=" + calcId));
        resultRepo.deleteById(calcId);
    }

    public void clearHistory(Long userId) {
        // FIX: user_Id navigation
        resultRepo.deleteByUser_Id(userId);
    }

    // ── ÉVALUATION DES FORMULES ──────────────────────────────────────────

    double evalFormula(String formula, Map<String, Double> values) {
        if (formula == null || formula.isBlank()) return 0;
        String expr = formula.trim();

        List<String> keys = new ArrayList<>(values.keySet());
        keys.sort((a, b) -> b.length() - a.length());

        for (String key : keys) {
            double val = values.getOrDefault(key, 0.0);
            expr = expr.replace(key, String.valueOf(val));
        }

        if (expr.matches(".*[a-zA-Z_]+.*")) {
            System.err.printf("[CalculationService] Variable non résolue dans : %s%n", expr);
            return 0;
        }
        if (!expr.matches("[\\d\\s+\\-*/().,eE]+")) {
            System.err.printf("[CalculationService] Expression invalide : %s%n", expr);
            return 0;
        }
        try {
            return new ArithmeticParser(expr).parse();
        } catch (Exception e) {
            System.err.printf("[CalculationService] Erreur d'évaluation : %s — %s%n", expr, e.getMessage());
            return 0;
        }
    }

    private String toJson(Object obj) {
        try { return mapper.writeValueAsString(obj); }
        catch (Exception e) { return "{}"; }
    }

    // ── PARSER ARITHMÉTIQUE ──────────────────────────────────────────────

    static class ArithmeticParser {
        private final String input;
        private int pos = 0;

        ArithmeticParser(String input) { this.input = input.trim(); }

        double parse() {
            skipWs();
            double v = parseExpr();
            skipWs();
            if (pos < input.length())
                throw new IllegalArgumentException("Caractère inattendu à pos " + pos + " : '" + input.charAt(pos) + "'");
            return v;
        }

        private double parseExpr() {
            double v = parseTerm(); skipWs();
            while (pos < input.length() && (peek() == '+' || peek() == '-')) {
                char op = next(); skipWs();
                double right = parseTerm();
                v = (op == '+') ? v + right : v - right; skipWs();
            }
            return v;
        }

        private double parseTerm() {
            double v = parseFactor(); skipWs();
            while (pos < input.length() && (peek() == '*' || peek() == '/')) {
                char op = next(); skipWs();
                double right = parseFactor();
                if (op == '/') { if (right == 0) throw new ArithmeticException("Division par zéro"); v = v / right; }
                else v = v * right;
                skipWs();
            }
            return v;
        }

        private double parseFactor() {
            skipWs();
            if (pos >= input.length()) return 0;
            if (peek() == '-') { next(); return -parseFactor(); }
            if (peek() == '(') {
                next();
                double v = parseExpr(); skipWs();
                if (pos < input.length() && peek() == ')') next();
                return v;
            }
            return parseNumber();
        }

        private double parseNumber() {
            StringBuilder sb = new StringBuilder();
            while (pos < input.length() &&
                   (Character.isDigit(peek()) || peek() == '.' || peek() == 'e' || peek() == 'E' ||
                    ((peek() == '+' || peek() == '-') && sb.length() > 0 &&
                     (sb.charAt(sb.length()-1) == 'e' || sb.charAt(sb.length()-1) == 'E')))) {
                sb.append(next());
            }
            if (sb.isEmpty()) throw new IllegalArgumentException("Nombre attendu à pos " + pos);
            return Double.parseDouble(sb.toString());
        }

        private char peek()   { return input.charAt(pos); }
        private char next()   { return input.charAt(pos++); }
        private void skipWs() { while (pos < input.length() && input.charAt(pos) == ' ') pos++; }
    }
}
