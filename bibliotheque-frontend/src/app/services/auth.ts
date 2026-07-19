import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

import {
  AuthResponse,
  LoginRequest
} from '../models/auth';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private readonly apiUrl =
    'http://localhost:8080/api/auth';

  private readonly tokenKey =
    'bibliotheque_token';

  private readonly usernameKey =
    'bibliotheque_username';

  private readonly roleKey =
    'bibliotheque_role';

  /**
   * Indique si l'utilisateur est connecté.
   */
  readonly authenticated = signal(
    this.hasToken()
  );

  /**
   * Nom de l'utilisateur connecté.
   */
  readonly currentUsername = signal(
    localStorage.getItem(this.usernameKey) ?? ''
  );

  /**
   * Envoie les identifiants à Spring Boot.
   */
  constructor(
    private readonly http: HttpClient
  ) {
  }

  login(
    credentials: LoginRequest
  ): Observable<AuthResponse> {

    return this.http
      .post<AuthResponse>(
        `${this.apiUrl}/login`,
        credentials
      )
      .pipe(
        tap((response: AuthResponse) => {
          this.saveSession(response);
        })
      );
  }

  /**
   * Enregistre le JWT et les informations utilisateur.
   */
  private saveSession(
    response: AuthResponse
  ): void {

    localStorage.setItem(
      this.tokenKey,
      response.token
    );

    localStorage.setItem(
      this.usernameKey,
      response.username
    );

    localStorage.setItem(
      this.roleKey,
      response.role
    );

    this.authenticated.set(true);
    this.currentUsername.set(response.username);
  }

  /**
   * Retourne le JWT enregistré.
   */
  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  /**
   * Retourne le rôle enregistré.
   */
  getRole(): string | null {
    return localStorage.getItem(this.roleKey);
  }

  /**
   * Vérifie si l'utilisateur est administrateur.
   */
  isAdmin(): boolean {
    return this.getRole() === 'ROLE_ADMIN';
  }

  /**
   * Vérifie la présence d'un JWT.
   */
  isAuthenticated(): boolean {
    return this.hasToken();
  }

  private hasToken(): boolean {
    const token =
      localStorage.getItem(this.tokenKey);

    return token !== null && token.length > 0;
  }

  /**
   * Déconnecte l'utilisateur.
   */
  logout(): void {

    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.usernameKey);
    localStorage.removeItem(this.roleKey);

    this.authenticated.set(false);
    this.currentUsername.set('');
  }
}
