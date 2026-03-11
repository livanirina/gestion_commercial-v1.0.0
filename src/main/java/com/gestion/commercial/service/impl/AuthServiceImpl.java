package com.gestion.commercial.service.impl;

import com.gestion.commercial.dto.AuthDTO;
import com.gestion.commercial.entity.Utilisateur;
import com.gestion.commercial.exception.BusinessException;
import com.gestion.commercial.repository.UtilisateurRepository;
import com.gestion.commercial.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl {

    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final AuthenticationManager authenticationManager;

    public AuthDTO.AuthResponse login(AuthDTO.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        Utilisateur user = (Utilisateur) auth.getPrincipal();
        String token = jwtUtils.generateToken(user);
        return new AuthDTO.AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }

    public AuthDTO.AuthResponse register(AuthDTO.RegisterRequest request) {
        if (utilisateurRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Le nom d'utilisateur '" + request.getUsername() + "' est déjà pris");
        }
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("L'email '" + request.getEmail() + "' est déjà utilisé");
        }

        Utilisateur user = Utilisateur.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .role(request.getRole())
                .build();

        user = utilisateurRepository.save(user);
        String token = jwtUtils.generateToken(user);
        return new AuthDTO.AuthResponse(token, user.getUsername(), user.getRole().name(), user.getId());
    }
}
