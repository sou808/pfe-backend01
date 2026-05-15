package com.pfe.carbontracker.controller;

import com.pfe.carbontracker.dto.RegisterRequest;
import com.pfe.carbontracker.dto.UserDTO;
import com.pfe.carbontracker.model.User;
import com.pfe.carbontracker.repository.UserRepository;
import com.pfe.carbontracker.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private final UserService    userService;
    private final UserRepository userRepository;

    public UserController(UserService userService, UserRepository userRepository) {
        this.userService    = userService;
        this.userRepository = userRepository;
    }

    @GetMapping("/me")
    public ResponseEntity<UserDTO> getMe(Authentication auth) {
        User user = userRepository.findByEmailContact(auth.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(new UserDTO(user));
    }

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(new UserDTO(userService.getUserById(id)));
    }

    @PostMapping
    public ResponseEntity<UserDTO> createUser(@RequestBody RegisterRequest req) {
        User user = userService.register(req);
        return ResponseEntity.ok(new UserDTO(user));
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(@PathVariable Long id,
                                               @RequestBody User updatedUser) {
        User saved = userService.updateUser(id, updatedUser);
        return ResponseEntity.ok(new UserDTO(saved));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}