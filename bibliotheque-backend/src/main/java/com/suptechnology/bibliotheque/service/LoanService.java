package com.suptechnology.bibliotheque.service;

import com.suptechnology.bibliotheque.dto.BorrowRequest;
import com.suptechnology.bibliotheque.dto.LoanResponse;
import com.suptechnology.bibliotheque.entity.AppUser;
import com.suptechnology.bibliotheque.entity.Book;
import com.suptechnology.bibliotheque.entity.Loan;
import com.suptechnology.bibliotheque.entity.LoanStatus;
import com.suptechnology.bibliotheque.exception.ResourceNotFoundException;
import com.suptechnology.bibliotheque.repository.AppUserRepository;
import com.suptechnology.bibliotheque.repository.BookRepository;
import com.suptechnology.bibliotheque.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Service de gestion des emprunts.
 */
@Service
@Transactional
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final AppUserRepository userRepository;

    public LoanService(
            LoanRepository loanRepository,
            BookRepository bookRepository,
            AppUserRepository userRepository
    ) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.userRepository = userRepository;
    }

    /**
     * Retourne tous les emprunts.
     */
    @Transactional(readOnly = true)
    public List<LoanResponse> getAll() {
        return loanRepository
                .findAllByOrderByLoanDateDesc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Retourne les emprunts d'un utilisateur.
     */
    @Transactional(readOnly = true)
    public List<LoanResponse> getMyLoans(
            String username
    ) {
        return loanRepository
                .findByBorrower_UsernameOrderByLoanDateDesc(
                        username
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /**
     * Enregistre un nouvel emprunt.
     */
    public LoanResponse borrow(
            BorrowRequest request,
            String username
    ) {
        Book book = bookRepository
                .findById(request.bookId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Livre introuvable : "
                                        + request.bookId()
                        )
                );

        boolean alreadyBorrowed =
                loanRepository.existsByBook_IdAndStatus(
                        book.getId(),
                        LoanStatus.ACTIVE
                );

        if (!book.isAvailable() || alreadyBorrowed) {
            throw new IllegalArgumentException(
                    "Ce livre n'est pas disponible."
            );
        }

        AppUser borrower = userRepository
                .findByUsername(username)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable : "
                                        + username
                        )
                );

        LocalDate loanDate = LocalDate.now();
        LocalDate dueDate = request.dueDate();

        if (dueDate.isBefore(loanDate)) {
            throw new IllegalArgumentException(
                    "La date de retour prévue ne peut pas "
                            + "être antérieure à aujourd'hui."
            );
        }

        Loan loan = new Loan();

        loan.setBook(book);
        loan.setBorrower(borrower);
        loan.setLoanDate(loanDate);
        loan.setDueDate(dueDate);
        loan.setReturnDate(null);
        loan.setStatus(LoanStatus.ACTIVE);

        book.setAvailable(false);
        bookRepository.save(book);

        Loan savedLoan =
                loanRepository.save(loan);

        return toResponse(savedLoan);
    }

    /**
     * Enregistre le retour d'un livre.
     */
    public LoanResponse returnBook(Long id) {

        Loan loan = loanRepository
                .findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Emprunt introuvable : " + id
                        )
                );

        if (loan.getStatus() == LoanStatus.RETURNED) {
            throw new IllegalArgumentException(
                    "Ce livre a déjà été retourné."
            );
        }

        loan.setStatus(LoanStatus.RETURNED);
        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setAvailable(true);

        bookRepository.save(book);

        Loan savedLoan =
                loanRepository.save(loan);

        return toResponse(savedLoan);
    }

    /**
     * Transforme une entité en réponse API.
     */
    private LoanResponse toResponse(Loan loan) {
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