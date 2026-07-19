package com.suptechnology.bibliotheque.security;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Configuration générale de Spring Security.
 *
 * Cette configuration :
 * - autorise publiquement les routes d'authentification ;
 * - protège les routes de gestion des livres ;
 * - utilise des JWT ;
 * - désactive les sessions HTTP ;
 * - autorise les appels provenant d'Angular.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /**
     * Clé secrète déclarée dans application.properties.
     */
    @Value("${application.security.jwt.secret}")
    private String jwtSecret;

    /**
     * Configure les règles de sécurité HTTP.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                // API REST sans formulaire HTML :
                // la protection CSRF n'est pas nécessaire ici.
                .csrf(csrf -> csrf.disable())

                // Utilise la configuration CORS déclarée plus bas.
                .cors(Customizer.withDefaults())

                // Aucun état de connexion n'est conservé côté serveur.
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // Règles d'accès aux endpoints.
                .authorizeHttpRequests(authorize -> authorize

                        // Inscription et connexion accessibles sans JWT.
                        .requestMatchers("/api/auth/**")
                        .permitAll()

                        // Les requêtes OPTIONS de contrôle CORS sont autorisées.
                        .requestMatchers(HttpMethod.OPTIONS, "/**")
                        .permitAll()

                        // Consultation des livres :
                        // USER et ADMIN peuvent accéder.
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/books/**"
                        )
                        .hasAnyRole("USER", "ADMIN")

                        // Ajout d'un livre réservé à ADMIN.
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/books/**"
                        )
                        .hasRole("ADMIN")

                        // Modification réservée à ADMIN.
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/books/**"
                        )
                        .hasRole("ADMIN")

                        // Suppression réservée à ADMIN.
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/books/**"
                        )
                        .hasRole("ADMIN")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/categories/**"
                        ).hasAnyRole("USER", "ADMIN")

                        .requestMatchers(
                                "/api/categories/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/loans/mine"
                        ).hasAnyRole("USER", "ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/loans"
                        ).hasAnyRole("USER", "ADMIN")

                        .requestMatchers(
                                "/api/loans/**"
                        ).hasRole("ADMIN")
                        // Toute autre requête exige une authentification.
                        .anyRequest()
                        .authenticated()
                )

                // Active la vérification des JWT Bearer.
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                );

        return http.build();
    }

    /**
     * Encode les mots de passe avant leur enregistrement.
     *
     * Le préfixe de l'algorithme sera conservé dans la valeur,
     * par exemple : {bcrypt}...
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    /**
     * Configure l'authentification par nom d'utilisateur
     * et mot de passe.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    /**
     * Construit la clé secrète HMAC utilisée pour les JWT.
     */
    @Bean
    public SecretKey jwtSecretKey() {
        return new SecretKeySpec(
                jwtSecret.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );
    }

    /**
     * Encode et signe les JWT en HS256.
     */
    @Bean
    public JwtEncoder jwtEncoder(
            SecretKey secretKey
    ) {
        return NimbusJwtEncoder
                .withSecretKey(secretKey)
                .algorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Vérifie la signature et la validité des JWT reçus.
     */
    @Bean
    public JwtDecoder jwtDecoder(
            SecretKey secretKey
    ) {
        return NimbusJwtDecoder
                .withSecretKey(secretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
    }

    /**
     * Indique à Spring Security que les rôles sont placés
     * dans la propriété JWT nommée "roles".
     *
     * Exemple :
     * "roles": ["ROLE_ADMIN"]
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter authoritiesConverter =
                new JwtGrantedAuthoritiesConverter();

        // Nom de la propriété contenant les autorités dans le JWT.
        authoritiesConverter.setAuthoritiesClaimName("roles");

        /*
         * Les valeurs sont déjà de la forme ROLE_ADMIN et ROLE_USER.
         * Aucun préfixe supplémentaire ne doit donc être ajouté.
         */
        authoritiesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter.setJwtGrantedAuthoritiesConverter(
                authoritiesConverter
        );

        return authenticationConverter;
    }

    /**
     * Autorise le frontend Angular à appeler le backend.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        // Adresse du frontend Angular.
        configuration.setAllowedOrigins(
                List.of("http://localhost:4200")
        );

        // Méthodes HTTP autorisées.
        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "OPTIONS"
                )
        );

        // En-têtes acceptés.
        configuration.setAllowedHeaders(
                List.of(
                        "Authorization",
                        "Content-Type"
                )
        );

        /*
         * Permet éventuellement au frontend de lire certains
         * en-têtes de réponse.
         */
        configuration.setExposedHeaders(
                List.of("Authorization")
        );

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }
}