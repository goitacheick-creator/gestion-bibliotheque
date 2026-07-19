import { Routes } from '@angular/router';

import {
  Login
} from './components/login/login';

import {
  BookList
} from './components/book-list/book-list';

import {
  authGuard
} from './guards/auth-guard';

export const routes: Routes = [

  {
    path: 'login',
    component: Login
  },

  {
    path: 'books',
    component: BookList,
    canActivate: [authGuard]
  },

  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'books'
  },

  {
    path: '**',
    redirectTo: 'books'
  }
];
