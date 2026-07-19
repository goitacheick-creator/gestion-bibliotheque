import { TestBed } from '@angular/core/testing';

import {
  provideHttpClient,
  withInterceptors
} from '@angular/common/http';

import {
  HttpClient
} from '@angular/common/http';

import {
  HttpTestingController,
  provideHttpClientTesting
} from '@angular/common/http/testing';

import {
  provideRouter
} from '@angular/router';

import {
  afterEach,
  beforeEach,
  describe,
  expect,
  it
} from 'vitest';

import {
  authInterceptor
} from './auth-interceptor';

describe('authInterceptor', () => {

  let httpClient: HttpClient;
  let httpTesting: HttpTestingController;

  beforeEach(() => {

    localStorage.clear();

    TestBed.configureTestingModule({
      providers: [

        provideRouter([]),

        provideHttpClient(
          withInterceptors([
            authInterceptor
          ])
        ),

        provideHttpClientTesting()
      ]
    });

    httpClient =
      TestBed.inject(HttpClient);

    httpTesting =
      TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
    localStorage.clear();
  });

  it('doit ajouter le token JWT à une requête protégée', () => {

    localStorage.setItem(
      'bibliotheque_token',
      'token-jwt-test'
    );

    httpClient
      .get('http://localhost:8080/api/books')
      .subscribe();

    const request =
      httpTesting.expectOne(
        'http://localhost:8080/api/books'
      );

    expect(
      request.request.headers.get(
        'Authorization'
      )
    ).toBe('Bearer token-jwt-test');

    request.flush([]);
  });

  it('ne doit pas ajouter le token à la connexion', () => {

    localStorage.setItem(
      'bibliotheque_token',
      'token-jwt-test'
    );

    httpClient
      .post(
        'http://localhost:8080/api/auth/login',
        {
          username: 'admin',
          password: 'Admin@2026'
        }
      )
      .subscribe();

    const request =
      httpTesting.expectOne(
        'http://localhost:8080/api/auth/login'
      );

    expect(
      request.request.headers.has(
        'Authorization'
      )
    ).toBe(false);

    request.flush({
      token: 'nouveau-token',
      tokenType: 'Bearer',
      expiresIn: 3600,
      username: 'admin',
      role: 'ROLE_ADMIN'
    });
  });

});
