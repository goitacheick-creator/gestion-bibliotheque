package com.suptechnology.bibliotheque.controller;

import com.suptechnology.bibliotheque.dto.BorrowRequest;
import com.suptechnology.bibliotheque.dto.LoanResponse;
import com.suptechnology.bibliotheque.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST de gestion des emprunts.
 */
@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "http://localhost:4200")
public class LoanController {

    private final LoanService loanService;

    public LoanController(
            LoanService loanService
    ) {
        this.loanService = loanService;
    }

    /**
     * ADMIN : consulter tous les emprunts.
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<LoanResponse> getAll() {
        return loanService.getAll();
    }

    /**
     * Utilisateur connecté : consulter ses emprunts.
     */
    @GetMapping("/mine")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<LoanResponse> getMyLoans(
            Authentication authentication
    ) {
        return loanService.getMyLoans(
                authentication.getName()
        );
    }

    /**
     * Enregistrer un emprunt pour l'utilisateur connecté.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public LoanResponse borrow(
            @Valid @RequestBody BorrowRequest request,
            Authentication authentication
    ) {
        return loanService.borrow(
                request,
                authentication.getName()
        );
    }

    /**
     * Enregistrer le retour d'un livre.
     */
    @PutMapping("/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public LoanResponse returnBook(
            @PathVariable Long id
    ) {
        return loanService.returnBook(id);
    }
}