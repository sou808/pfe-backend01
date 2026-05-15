package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.AuthRequest;
import com.pfe.carbontracker.dto.AuthResponse;
import com.pfe.carbontracker.dto.RegisterRequest;
import com.pfe.carbontracker.model.User;
import com.pfe.carbontracker.repository.UserRepository;
import com.pfe.carbontracker.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final UserRepository  userRepository;
    private final JwtService      jwtService;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          JwtService jwtService,
                          PasswordEncoder passwordEncoder) {
        this.userRepository  = userRepository;
        this.jwtService      = jwtService;
        this.passwordEncoder = passwordEncoder;
    }

    // ─── LOGIN ────────────────────────────────────────────────────────────────
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest req) {
        try {
            if (req.getEmail() == null || req.getPassword() == null)
                return ResponseEntity.badRequest().body("Email et mot de passe requis");

            User user = userRepository.findByEmailContact(req.getEmail()).orElse(null);
            if (user == null)
                return ResponseEntity.status(401).body("Utilisateur non trouvé");

            if (user.getPassword() == null ||
                !passwordEncoder.matches(req.getPassword(), user.getPassword()))
                return ResponseEntity.status(401).body("Mot de passe incorrect");

            String token = jwtService.generateToken(
                user.getEmailContact(),
                List.of(user.getRole())
            );
            return ResponseEntity.ok(new AuthResponse(token));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body("Erreur serveur: " + e.getMessage());
        }
    }

    // ─── REGISTER ─────────────────────────────────────────────────────────────
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        try {
            if (req.getEmail() == null || req.getPassword() == null || req.getName() == null)
                return ResponseEntity.badRequest().body("Champs obligatoires manquants");

            if (userRepository.findByEmailContact(req.getEmail()).isPresent())
                return ResponseEntity.status(409).body("Email déjà utilisé");

            User user = new User();
            user.setName(req.getName());
            user.setEmailContact(req.getEmail());
            user.setPassword(passwordEncoder.encode(req.getPassword()));
            user.setCompanyName(req.getCompanyName());
            user.setAddress(req.getAddress());
            user.setPhone(req.getPhone());
            user.setRole("USER");

            userRepository.save(user);

            String token = jwtService.generateToken(
                user.getEmailContact(),
                List.of(user.getRole())
            );
            return ResponseEntity.status(201).body(new AuthResponse(token));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError()
                .body("Erreur serveur: " + e.getMessage());
        }
    }
}