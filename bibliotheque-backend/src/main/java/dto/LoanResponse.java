package com.suptechnology.bibliotheque.dto;

import com.suptechnology.bibliotheque.entity.Loan;
import com.suptechnology.bibliotheque.entity.LoanStatus;

import java.time.LocalDate;

/**
 * DTO renvoyé par les API concernant les emprunts.
 */
public record LoanResponse(

        Long id,
        Long bookId,
        String bookTitle,
        String borrower,
        LocalDate loanDate,
        LocalDate dueDate,
        LocalDate returnDate,
        LoanStatus status

) {

    /**
     * Convertit une entité Loan en LoanResponse.
     *
     * @param loan emprunt
     * @return DTO de réponse
     */
    public static LoanResponse fromEntity(Loan loan) {

        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getBorrower().getUsername(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getReturnDate(),
                loan.getStatus()
        );
    }
}