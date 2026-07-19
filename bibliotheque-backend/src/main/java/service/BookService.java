package com.suptechnology.bibliotheque.service;

import com.suptechnology.bibliotheque.entity.Book;
import com.suptechnology.bibliotheque.entity.Category;
import com.suptechnology.bibliotheque.exception.ResourceNotFoundException;
import com.suptechnology.bibliotheque.repository.BookRepository;
import com.suptechnology.bibliotheque.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service contenant les règles métier liées aux livres.
 */
@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final CategoryRepository categoryRepository;

    /**
     * Injection des repositories par constructeur.
     */
    public BookService(
            BookRepository bookRepository,
            CategoryRepository categoryRepository
    ) {
        this.bookRepository = bookRepository;
        this.categoryRepository = categoryRepository;
    }

    /**
     * Retourne tous les livres.
     */
    @Transactional(readOnly = true)
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }

    /**
     * Retourne uniquement les livres disponibles.
     */
    @Transactional(readOnly = true)
    public List<Book> getAvailableBooks() {
        return bookRepository.findByAvailable(true);
    }

    /**
     * Recherche un livre par son identifiant.
     */
    @Transactional(readOnly = true)
    public Book getBook(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Livre introuvable : " + id
                        )
                );
    }

    /**
     * Crée un nouveau livre.
     */
    public Book createBook(Book book) {

        String isbn = normalizeIsbn(book.getIsbn());

        if (bookRepository.existsByIsbn(isbn)) {
            throw new IllegalArgumentException(
                    "Un livre ayant cet ISBN existe déjà."
            );
        }

        validateCategory(book);

        book.setId(null);
        book.setIsbn(isbn);

        return bookRepository.save(book);
    }

    /**
     * Modifie un livre existant.
     */
    public Book updateBook(Long id, Book newBook) {

        Book existingBook = getBook(id);

        String isbn = normalizeIsbn(newBook.getIsbn());

        bookRepository.findByIsbn(isbn)
                .filter(book -> !book.getId().equals(id))
                .ifPresent(book -> {
                    throw new IllegalArgumentException(
                            "Cet ISBN appartient déjà à un autre livre."
                    );
                });

        validateCategory(newBook);

        existingBook.setTitle(newBook.getTitle());
        existingBook.setAuthor(newBook.getAuthor());
        existingBook.setIsbn(isbn);
        existingBook.setPublicationYear(
                newBook.getPublicationYear()
        );
        existingBook.setAvailable(
                newBook.isAvailable()
        );
        existingBook.setCategory(
                newBook.getCategory()
        );

        return bookRepository.save(existingBook);
    }

    /**
     * Supprime un livre.
     */
    public void deleteBook(Long id) {

        Book book = getBook(id);

        bookRepository.delete(book);
    }

    /**
     * Recherche les livres par auteur.
     */
    @Transactional(readOnly = true)
    public List<Book> searchByAuthor(String author) {

        if (author == null || author.trim().isEmpty()) {
            return getAllBooks();
        }

        return bookRepository
                .findByAuthorContainingIgnoreCase(
                        author.trim()
                );
    }

    /**
     * Retourne les livres d'une catégorie.
     */
    @Transactional(readOnly = true)
    public List<Book> getBooksByCategory(Long categoryId) {

        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException(
                    "Catégorie introuvable : " + categoryId
            );
        }

        return bookRepository.findByCategory_Id(categoryId);
    }

    /**
     * Vérifie que la catégorie transmise existe réellement.
     */
    private void validateCategory(Book book) {

        if (
                book.getCategory() == null ||
                        book.getCategory().getId() == null
        ) {
            book.setCategory(null);
            return;
        }

        Long categoryId = book.getCategory().getId();

        Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Catégorie introuvable : " +
                                        categoryId
                        )
                );

        book.setCategory(category);
    }

    /**
     * Nettoie l'ISBN avant la recherche ou l'enregistrement.
     */
    private String normalizeIsbn(String isbn) {

        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "L'ISBN est obligatoire."
            );
        }

        return isbn.trim();
    }
}