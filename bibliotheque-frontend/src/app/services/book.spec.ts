import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import { BookService } from './book';
import { Book } from '../models/book';

describe('BookService', () => {

  let service: BookService;
  let httpTesting: HttpTestingController;

  const apiUrl =
    'http://localhost:8080/api/books';

  beforeEach(() => {

    TestBed.configureTestingModule({
      providers: [
        BookService,

        // Toujours avant provideHttpClientTesting().
        provideHttpClient(),

        // Remplace le véritable backend HTTP.
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(BookService);

    httpTesting =
      TestBed.inject(HttpTestingController);
  });

  afterEach(() => {

    // Vérifie qu'aucune requête HTTP imprévue ne reste ouverte.
    httpTesting.verify();
  });

  it('doit être créé', () => {
    expect(service).toBeTruthy();
  });

  it('doit récupérer tous les livres', () => {

    const expectedBooks: Book[] = [
      {
        id: 1,
        title: 'Spring Boot',
        author: 'Tarik Haddane',
        isbn: '9781234567890',
        publicationYear: 2026,
        available: true
      },
      {
        id: 2,
        title: 'Angular',
        author: 'Cheick Salla Goïta',
        isbn: '9781234567891',
        publicationYear: 2026,
        available: false
      }
    ];

    service.getAllBooks().subscribe(
      (books: Book[]) => {
        expect(books).toEqual(expectedBooks);
        expect(books.length).toBe(2);
      }
    );

    const request =
      httpTesting.expectOne(apiUrl);

    expect(request.request.method).toBe('GET');

    request.flush(expectedBooks);
  });

  it('doit récupérer les livres disponibles', () => {

    const expectedBooks: Book[] = [
      {
        id: 1,
        title: 'Spring Boot',
        author: 'Tarik Haddane',
        isbn: '9781234567890',
        publicationYear: 2026,
        available: true
      }
    ];

    service.getAvailableBooks().subscribe(
      (books: Book[]) => {
        expect(books).toEqual(expectedBooks);
        expect(books[0].available).toBe(true);
      }
    );

    const request =
      httpTesting.expectOne(
        `${apiUrl}/available`
      );

    expect(request.request.method).toBe('GET');

    request.flush(expectedBooks);
  });

  it('doit récupérer un livre par son ID', () => {

    const expectedBook: Book = {
      id: 1,
      title: 'Spring Boot',
      author: 'Tarik Haddane',
      isbn: '9781234567890',
      publicationYear: 2026,
      available: true
    };

    service.getBookById(1).subscribe(
      (book: Book) => {
        expect(book).toEqual(expectedBook);
        expect(book.id).toBe(1);
      }
    );

    const request =
      httpTesting.expectOne(
        `${apiUrl}/1`
      );

    expect(request.request.method).toBe('GET');

    request.flush(expectedBook);
  });

  it('doit ajouter un livre', () => {

    const newBook: Book = {
      title: 'Tests Angular',
      author: 'Cheick Salla Goïta',
      isbn: '9781234567892',
      publicationYear: 2026,
      available: true
    };

    const savedBook: Book = {
      ...newBook,
      id: 3
    };

    service.createBook(newBook).subscribe(
      (book: Book) => {
        expect(book).toEqual(savedBook);
        expect(book.id).toBe(3);
      }
    );

    const request =
      httpTesting.expectOne(apiUrl);

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(newBook);

    request.flush(savedBook);
  });

  it('doit modifier un livre', () => {

    const updatedBook: Book = {
      id: 1,
      title: 'Spring Boot avancé',
      author: 'Tarik Haddane',
      isbn: '9781234567890',
      publicationYear: 2027,
      available: false
    };

    service.updateBook(1, updatedBook).subscribe(
      (book: Book) => {
        expect(book).toEqual(updatedBook);
        expect(book.available).toBe(false);
      }
    );

    const request =
      httpTesting.expectOne(
        `${apiUrl}/1`
      );

    expect(request.request.method).toBe('PUT');
    expect(request.request.body).toEqual(updatedBook);

    request.flush(updatedBook);
  });

  it('doit supprimer un livre', () => {

    service.deleteBook(1).subscribe(
      (response: void) => {
        expect(response).toBeNull();
      }
    );

    const request =
      httpTesting.expectOne(
        `${apiUrl}/1`
      );

    expect(request.request.method).toBe('DELETE');

    request.flush(null);
  });

  it('doit rechercher les livres par auteur', () => {

    const expectedBooks: Book[] = [
      {
        id: 1,
        title: 'Spring Boot',
        author: 'Tarik Haddane',
        isbn: '9781234567890',
        publicationYear: 2026,
        available: true
      }
    ];

    service.searchByAuthor('Tarik').subscribe(
      (books: Book[]) => {
        expect(books).toEqual(expectedBooks);
      }
    );

    const request =
      httpTesting.expectOne(
        request =>
          request.url === `${apiUrl}/search` &&
          request.params.get('author') === 'Tarik'
      );

    expect(request.request.method).toBe('GET');

    request.flush(expectedBooks);
  });

});
