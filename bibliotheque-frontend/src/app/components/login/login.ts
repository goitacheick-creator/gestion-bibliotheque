import {
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  Component
} from '@angular/core';

import {
  CommonModule
} from '@angular/common';

import {
  FormsModule
} from '@angular/forms';

import {
  ActivatedRoute,
  Router
} from '@angular/router';

import {
  finalize
} from 'rxjs';

import {
  LoginRequest
} from '../../models/auth';

import {
  AuthService
} from '../../services/auth';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './login.html',
  styleUrl: './login.css',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class Login {

  credentials: LoginRequest = {
    username: '',
    password: ''
  };

  loading = false;
  errorMessage = '';
  showPassword = false;

  constructor(
    private readonly authService: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly changeDetectorRef:
      ChangeDetectorRef
  ) {
  }

  /**
   * Envoie les identifiants à Spring Boot.
   */
  submit(): void {

    this.errorMessage = '';

    if (
      !this.credentials.username.trim() ||
      !this.credentials.password
    ) {
      this.errorMessage =
        'Veuillez saisir le nom d’utilisateur et le mot de passe.';

      this.changeDetectorRef.markForCheck();
      return;
    }

    this.loading = true;
    this.changeDetectorRef.markForCheck();

    this.authService
      .login({
        username:
          this.credentials.username.trim(),
        password:
          this.credentials.password
      })
      .pipe(
        finalize(() => {
          this.loading = false;
          this.changeDetectorRef.markForCheck();
        })
      )
      .subscribe({
        next: () => {

          const returnUrl =
            this.route.snapshot.queryParamMap
              .get('returnUrl') ?? '/books';

          void this.router.navigateByUrl(returnUrl);
        },

        error: error => {

          console.error(
            'Erreur de connexion :',
            error
          );

          if (
            error.status === 401 ||
            error.status === 403
          ) {
            this.errorMessage =
              'Nom d’utilisateur ou mot de passe incorrect.';
          } else {
            this.errorMessage =
              'Impossible de contacter le serveur.';
          }

          this.changeDetectorRef.markForCheck();
        }
      });
  }

  togglePassword(): void {
    this.showPassword = !this.showPassword;
  }
}
