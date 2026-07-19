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

import { AuthService } from './auth';

import {
  AuthResponse,
  LoginRequest
} from '../models/auth';

describe('AuthService', () => {

  let service: AuthService;
  let httpTesting: HttpTestingController;

  const apiUrl =
    'http://localhost:8080/api/auth';

  beforeEach(() => {

    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting()
      ]
    });

    service = TestBed.inject(AuthService);

    httpTesting =
      TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
    localStorage.clear();
  });

  it('doit être créé', () => {
    expect(service).toBeTruthy();
  });

  it('doit connecter un utilisateur et stocker le JWT', () => {

    const credentials: LoginRequest = {
      username: 'admin',
      password: 'Admin@2026'
    };

    const response: AuthResponse = {
      token: 'jwt-token-de-test',
      tokenType: 'Bearer',
      expiresIn: 3600,
      username: 'admin',
      role: 'ROLE_ADMIN'
    };

    service.login(credentials).subscribe(
      (authResponse: AuthResponse) => {

        expect(authResponse).toEqual(response);

        expect(service.getToken())
          .toBe('jwt-token-de-test');

        expect(service.getRole())
          .toBe('ROLE_ADMIN');

        expect(service.isAuthenticated())
          .toBe(true);

        expect(service.isAdmin())
          .toBe(true);
      }
    );

    const request =
      httpTesting.expectOne(
        `${apiUrl}/login`
      );

    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual(credentials);

    request.flush(response);
  });

  it('doit détecter un utilisateur non connecté', () => {

    expect(service.getToken()).toBeNull();

    expect(service.isAuthenticated())
      .toBe(false);

    expect(service.isAdmin())
      .toBe(false);
  });

  it('doit déconnecter l’utilisateur', () => {

    localStorage.setItem(
      'bibliotheque_token',
      'token-de-test'
    );

    localStorage.setItem(
      'bibliotheque_username',
      'admin'
    );

    localStorage.setItem(
      'bibliotheque_role',
      'ROLE_ADMIN'
    );

    service.logout();

    expect(
      localStorage.getItem('bibliotheque_token')
    ).toBeNull();

    expect(
      localStorage.getItem('bibliotheque_username')
    ).toBeNull();

    expect(
      localStorage.getItem('bibliotheque_role')
    ).toBeNull();

    expect(service.authenticated()).toBe(false);

    expect(service.currentUsername()).toBe('');
  });

});
