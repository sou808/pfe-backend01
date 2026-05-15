package com.pfe.carbontracker.config;

import com.pfe.carbontracker.repository.UserRepository;
import com.pfe.carbontracker.security.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService     jwtService;
    private final UserRepository userRepository;

    public JwtAuthenticationFilter(JwtService jwtService, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {

        String header = req.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(req, res); return;
        }

        String jwt = header.substring(7);
        String email;
        try { email = jwtService.extractUsername(jwt); }
        catch (Exception e) { chain.doFilter(req, res); return; }

        if (email == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            chain.doFilter(req, res); return;
        }

        userRepository.findByEmailContact(email).ifPresent(user -> {
            org.springframework.security.core.userdetails.UserDetails ud =
                org.springframework.security.core.userdetails.User.builder()
                    .username(user.getEmailContact())
                    .password(user.getPassword() != null ? user.getPassword() : "")
                    .authorities(buildAuthorities(user.getRole()))
                    .build();

            if (!jwtService.isTokenValid(jwt, ud)) return;

            UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(
                    user.getEmailContact(),  // ← FIX : email au lieu de getId()
                    null,
                    buildAuthorities(user.getRole())
                );
            auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
            SecurityContextHolder.getContext().setAuthentication(auth);
        });

        chain.doFilter(req, res);
    }

    private List<SimpleGrantedAuthority> buildAuthorities(String role) {
        if (role == null) role = "USER";
        return List.of(new SimpleGrantedAuthority(role.startsWith("ROLE_") ? role : "ROLE_" + role));
    }
}