import { Routes } from '@angular/router';

import { LoginComponent } from './login/login.component';
import { SignupComponent } from './signup/signup.component';

import { AdminLayoutComponent } from './layout/admin-layout.component';
import { AdminDashboardComponent } from './admin-dashboard/admin-dashboard.component';
import { UsersComponent } from './users/users';
import { BooksComponent } from './books/books';
import { BorrowListComponent } from './borrow-list/borrow-list.component';
import { BorrowComponent } from './borrow/borrow';

import { UserLayoutComponent } from './layout/user-layout.component';
import { UserDashboardComponent } from './user-dashboard/user-dashboard.component';
import { UserBooksComponent } from './user-books/user-books.component';
import { MyBorrowsComponent } from './my-borrows/my-borrows.component';

import { authGuard } from './guards/auth.guard';

import { LandingComponent } from './pages/landing/landing.component';
import { ContactComponent } from './pages/contact/contact.component';

import { ReportsComponent } from './reports/reports.component';
import { ResetPasswordComponent } from './reset-password/reset-password.component';
import { ForgotPasswordComponent } from './forgot-password/forgot-password.component';
import { SuperAdminDashboardComponent } from './super-admin-dashboard/super-admin-dashboard.component';
import { AuthorityGuard } from './authority.guard';

export const routes: Routes = [

  // =========================
  // DEFAULT
  // =========================
  // { path: '', redirectTo: 'login', pathMatch: 'full' },
{ path: '', component: LandingComponent },   // landing page..first page user sees

{ path: 'contact', component: ContactComponent },
  // =========================
  // AUTH
  // =========================
 
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },

{ path: 'forgot-password', component: ForgotPasswordComponent },

{ path: 'reset-password/:token', component: ResetPasswordComponent },


  // =========================
// SUPER ADMIN ROUTES
  // =========================

{
  path: 'super-admin-dashboard',
  component: SuperAdminDashboardComponent,
  canActivate: [authGuard, AuthorityGuard('SUPER_ADMIN')]
},

  // =========================
  // ADMIN ROUTES
  // =========================
  {
      path: 'admin-dashboard',
      component: AdminLayoutComponent,
      //canActivate: [authGuard],   // ✅ FIXED POSITION

    children: [

         // DEFAULT
      {
        path: '',
        redirectTo: 'home',
        pathMatch: 'full'
      },

      // DASHBOARD

      { path: 'home', component: AdminDashboardComponent },
      { path: 'users', component: UsersComponent },
      { path: 'books', component: BooksComponent },
      { path: 'borrow', component: BorrowComponent },
      { path: 'borrow-list', component: BorrowListComponent },
      { path: 'reports', component: ReportsComponent },
    ]
  },

  // =========================
  // USER ROUTES
  // =========================
  {
    path: 'user',
    component: UserLayoutComponent,
   // canActivate: [authGuard],   // ✅ FIXED POSITION

    children: [
      { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
      { path: 'dashboard', component: UserDashboardComponent },
      { path: 'books', component: UserBooksComponent },
      { path: 'my-borrows', component: MyBorrowsComponent }
    ]
  },

  // =========================
  // FALLBACK
  // =========================
  { path: '**', redirectTo: 'login' }
];