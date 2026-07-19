package com.suptechnology.bibliotheque.controller;

import com.suptechnology.bibliotheque.dto.AuthResponse;
import com.suptechnology.bibliotheque.dto.LoginRequest;
import com.suptechnology.bibliotheque.dto.RegisterRequest;
import com.suptechnology.bibliotheque.entity.AppUser;
import com.suptechnology.bibliotheque.repository.AppUserRepository;
import com.suptechnology.bibliotheque.security.JwtService;
import com.suptechnology.bibliotheque.security.Role;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

/**
 * Inscription et connexion des utilisateurs.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthController(
            AppUserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Crée un compte utilisateur simple.
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AppUser register(
            @Valid @RequestBody RegisterRequest request
    ) {
        String username = request.username().trim();

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Ce nom d'utilisateur existe déjà."
            );
        }

        AppUser user = new AppUser();

        user.setUsername(username);
        user.setPassword(
                passwordEncoder.encode(request.password())
        );
        user.setRole(Role.USER);
        user.setEnabled(true);

        AppUser savedUser = userRepository.save(user);

        // Le mot de passe ne doit jamais être renvoyé au client.
        savedUser.setPassword(null);

        return savedUser;
    }

    /**
     * Vérifie les identifiants et renvoie un JWT.
     */
    @PostMapping("/login")
    public AuthResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.username(),
                                request.password()
                        )
                );

        String token =
                jwtService.generateToken(authentication);

        String role = authentication
                .getAuthorities()
                .stream()
                .findFirst()
                .map(authority -> authority.getAuthority())
                .orElse("");

        return new AuthResponse(
                token,
                "Bearer",
                jwtService.getExpiration(),
                authentication.getName(),
                role
        );
    }
}