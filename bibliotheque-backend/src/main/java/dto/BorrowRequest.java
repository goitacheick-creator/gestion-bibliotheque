package com.suptechnology.bibliotheque.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record BorrowRequest(

        @NotNull(message = "Le livre est obligatoire")
        Long bookId,

        @Future(message =
                "La date limite doit être dans le futur")
        LocalDate dueDate
) {
}