package com.suptechnology.bibliotheque.repository;

import com.suptechnology.bibliotheque.entity.Loan;
import com.suptechnology.bibliotheque.entity.LoanStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository de gestion des emprunts.
 */
@Repository
public interface LoanRepository
        extends JpaRepository<Loan, Long> {

    /**
     * Vérifie si un livre possède déjà un emprunt
     * dans un statut donné.
     */
    boolean existsByBook_IdAndStatus(
            Long bookId,
            LoanStatus status
    );

    /**
     * Retourne les emprunts d'un utilisateur,
     * du plus récent au plus ancien.
     */
    List<Loan> findByBorrower_UsernameOrderByLoanDateDesc(
            String username
    );

    /**
     * Retourne tous les emprunts,
     * du plus récent au plus ancien.
     */
    List<Loan> findAllByOrderByLoanDateDesc();

    /**
     * Retourne les emprunts selon leur statut.
     */
    List<Loan> findByStatus(LoanStatus status);
}