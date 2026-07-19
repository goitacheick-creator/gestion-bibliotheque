package com.suptechnology.bibliotheque.controller;

import com.suptechnology.bibliotheque.entity.Book;
import com.suptechnology.bibliotheque.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Contrôleur REST permettant de gérer les livres.
 */
@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "http://localhost:4200")
public class BookController {

    private final BookService bookService;

    /**
     * Injection du service par constructeur.
     */
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    /**
     * GET /api/books
     * Retourne tous les livres.
     */
    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks() {

        return ResponseEntity.ok(
                bookService.getAllBooks()
        );
    }

    /**
     * GET /api/books/available
     * Retourne uniquement les livres disponibles.
     */
    @GetMapping("/available")
    public ResponseEntity<List<Book>> getAvailableBooks() {

        return ResponseEntity.ok(
                bookService.getAvailableBooks()
        );
    }

    /**
     * GET /api/books/{id}
     * Retourne un livre selon son identifiant.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                bookService.getBook(id)
        );
    }

    /**
     * POST /api/books
     * Crée un nouveau livre.
     */
    @PostMapping
    public ResponseEntity<Book> createBook(
            @Valid @RequestBody Book book
    ) {

        Book savedBook =
                bookService.createBook(book);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedBook);
    }

    /**
     * PUT /api/books/{id}
     * Modifie un livre existant.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody Book book
    ) {

        Book updatedBook =
                bookService.updateBook(id, book);

        return ResponseEntity.ok(updatedBook);
    }

    /**
     * DELETE /api/books/{id}
     * Supprime un livre.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id
    ) {

        bookService.deleteBook(id);

        return ResponseEntity
                .noContent()
                .build();
    }

    /**
     * GET /api/books/search?author=Tarik
     * Recherche les livres par auteur.
     */
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchByAuthor(
            @RequestParam String author
    ) {

        return ResponseEntity.ok(
                bookService.searchByAuthor(author)
        );
    }

    /**
     * GET /api/books/category/{categoryId}
     * Retourne les livres d'une catégorie.
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Book>> getBooksByCategory(
            @PathVariable Long categoryId
    ) {

        return ResponseEntity.ok(
                bookService.getBooksByCategory(categoryId)
        );
    }
}