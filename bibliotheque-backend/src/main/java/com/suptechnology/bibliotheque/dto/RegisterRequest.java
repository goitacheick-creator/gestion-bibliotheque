package com.suptechnology.bibliotheque.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Informations nécessaires à la création d'un compte.
 */
public record RegisterRequest(

        @NotBlank(message = "Le nom d'utilisateur est obligatoire")
        @Size(min = 3, max = 100)
        String username,

        @NotBlank(message = "Le mot de passe est obligatoire")
        @Size(
                min = 8,
                message = "Le mot de passe doit contenir au moins 8 caractères"
        )
        String password
) {
}