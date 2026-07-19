import { CommonModule } from '@angular/common';
import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component,
  OnInit
} from '@angular/core';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';

import { Book } from '../../models/book';
import { AuthService } from '../../services/auth';
import { BookService } from '../../services/book';

@Component({
  selector: 'app-book-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './book-list.html',
  styleUrl: './book-list.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class BookList implements OnInit {

  books: Book[] = [];
  loading = false;
  errorMessage = '';

  constructor(
    private readonly bookService: BookService,
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly changeDetectorRef: ChangeDetectorRef
  ) {
  }

  ngOnInit(): void {
    this.loadBooks();
  }

  /**
   * Retourne le nom de l'utilisateur actuellement connecté.
   */
  get username(): string {
    return this.authService.currentUsername();
  }

  /**
   * Déconnecte l'utilisateur puis redirige vers la page de connexion.
   */
  logout(): void {
    this.authService.logout();

    void this.router.navigate(['/login']);
  }

  /**
   * Charge la liste des livres depuis le backend.
   */
  loadBooks(): void {
    this.loading = true;
    this.errorMessage = '';

    this.changeDetectorRef.markForCheck();

    this.bookService.getAllBooks()
      .pipe(
        finalize(() => {
          this.loading = false;
          this.changeDetectorRef.markForCheck();
        })
      )
      .subscribe({
        next: (books: Book[]) => {
          this.books = books;

          console.log('Livres reçus :', books);

          this.changeDetectorRef.markForCheck();
        },

        error: (error: unknown) => {
          console.error(
            'Erreur lors du chargement des livres :',
            error
          );

          this.errorMessage =
            'Impossible de charger les livres depuis le serveur.';

          this.changeDetectorRef.markForCheck();
        }
      });
  }
}
