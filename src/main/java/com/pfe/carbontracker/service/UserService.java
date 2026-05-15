package com.pfe.carbontracker.service;

import com.pfe.carbontracker.dto.RegisterRequest;
import com.pfe.carbontracker.dto.UserDTO;
import com.pfe.carbontracker.model.User;
import com.pfe.carbontracker.repository.CalculationResultRepository;
import com.pfe.carbontracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {

    private final UserRepository              userRepository;
    private final PasswordEncoder             passwordEncoder;
    private final CalculationResultRepository calculationResultRepository;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       CalculationResultRepository calculationRepository) {
        this.userRepository             = userRepository;
        this.passwordEncoder            = passwordEncoder;
        this.calculationResultRepository = calculationRepository;
    }

    public User register(RegisterRequest req) {
        if (userRepository.findByEmailContact(req.getEmail()).isPresent()) {
            throw new RuntimeException("Email déjà utilisé");
        }
        User user = new User();
        user.setName(req.getName());
        user.setEmailContact(req.getEmail());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole("USER");
        user.setAddress(req.getAddress());
        user.setPhone(req.getPhone());
        user.setCompanyName(req.getCompanyName());
        return userRepository.save(user);
    }

    public List<UserDTO> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserDTO::new)
                .collect(Collectors.toList());
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
    }

    public User updateUser(Long id, User updatedUser) {
        User user = getUserById(id);
        user.setName(updatedUser.getName());
        user.setEmailContact(updatedUser.getEmailContact());
        user.setAddress(updatedUser.getAddress());
        user.setPhone(updatedUser.getPhone());
        user.setCompanyName(updatedUser.getCompanyName());
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }
        return userRepository.save(user);
    }

    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));
        // FIX: méthode renommée deleteByUser_Id dans le repository
        calculationResultRepository.deleteByUser_Id(id);
        userRepository.delete(user);
    }
}
