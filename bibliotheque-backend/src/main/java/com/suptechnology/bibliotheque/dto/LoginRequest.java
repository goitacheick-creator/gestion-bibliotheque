package com.suptechnology.bibliotheque.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Informations envoyées lors de la connexion.
 */
public record LoginRequest(

        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire")
        String password
) {
}