package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.CalculationRequestDTO;
import com.pfe.carbontracker.dto.CalculationResponseDTO;
import com.pfe.carbontracker.dto.UserStatsDTO;
import com.pfe.carbontracker.repository.UserRepository;
import com.pfe.carbontracker.service.CalculationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/calculations")
@CrossOrigin(origins = "*")
public class CalculationController {

    private final CalculationService calcService;
    private final UserRepository     userRepository;

    public CalculationController(CalculationService calcService,
                                 UserRepository userRepository) {
        this.calcService    = calcService;
        this.userRepository = userRepository;
    }

    // ── Helper : extrait l'ID depuis l'email mis dans le principal par JwtAuthenticationFilter ──

    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Non authentifié");
        }
        String email = (String) auth.getPrincipal();   // JwtAuthenticationFilter met l'email ici
        return userRepository.findByEmailContact(email)
                .map(u -> u.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Utilisateur introuvable pour : " + email));
    }

    // ── POST /api/calculations ────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<CalculationResponseDTO> calculate(
            @Valid @RequestBody CalculationRequestDTO req) {

        Long userId = getCurrentUserId();
        CalculationResponseDTO result = calcService.calculate(userId, req);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    // ── GET /api/calculations?page=0&size=20 ─────────────────────────────

    @GetMapping
    public ResponseEntity<Page<CalculationResponseDTO>> getHistory(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(calcService.getHistory(getCurrentUserId(), page, size));
    }

    // ── GET /api/calculations/stats ──────────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<UserStatsDTO> getStats() {
        return ResponseEntity.ok(calcService.getStats(getCurrentUserId()));
    }

    // ── DELETE /api/calculations/{id} ────────────────────────────────────

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCalculation(@PathVariable Long id) {
        calcService.deleteCalculation(getCurrentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    // ── DELETE /api/calculations ─────────────────────────────────────────

    @DeleteMapping
    public ResponseEntity<Void> clearHistory() {
        calcService.clearHistory(getCurrentUserId());
        return ResponseEntity.noContent().build();
    }
}