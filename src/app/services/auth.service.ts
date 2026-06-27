import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { map, Observable, throwError, BehaviorSubject, of } from 'rxjs';
import { tap, catchError } from 'rxjs/operators';
import { ResetPasswordRequest } from '../models/reset-password.model';

@Injectable({
  providedIn: 'root'
})

export class AuthService {

  private baseUrl = 'http://localhost:8080/api/auth';

  // Track login state
  private loggedIn = new BehaviorSubject<boolean>(false);
  isLoggedIn$ = this.loggedIn.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {
    // Check auth status on app startup
    this.checkAuthStatus();
  }

  // Check auth status on app load
  checkAuthStatus(): void {
    this.checkAuth().subscribe({
      next: (isAuthenticated) => {
        this.loggedIn.next(isAuthenticated);
      },
      error: () => {
        this.loggedIn.next(false);
      }
    });
  }

  // ========================
  // LOGIN (FIXED - Clears old tokens)
  // ========================
  login(data: any): Observable<any> {
    console.log("LOGIN DATA:", JSON.stringify(data, null, 2));

    // 🔥 CRITICAL FIX: Clear ALL old tokens before login
    sessionStorage.clear();
    localStorage.removeItem('token');
    localStorage.removeItem('authority');
    localStorage.removeItem('user');
    localStorage.removeItem('authority');
    
    console.log('🧹 Cleared all old tokens and user data');

    // Extract email from data
    const email = data.email || data.username;
    
    // Use the new login approach with withCredentials
    return this.http.post('http://localhost:8080/api/auth/login', data, { withCredentials: true }).pipe(
      tap((response: any) => {
        this.loggedIn.next(true);
        console.log("LOGIN RESPONSE >>>", response);

        // Store token in sessionStorage first
        if (response.token || response.accessToken) {
          const token = response.token || response.accessToken;
          sessionStorage.setItem('token', token);
          sessionStorage.setItem('token_version', response.tokenVersion || '');
          console.log('✅ New token stored in sessionStorage:', token.substring(0, 20) + '...');
        }
        
        // Store user data
        if (response.email || response.username) {
          const userData = {
            username: response.username || response.name || (email ? email.split('@')[0] : 'User'),
            email: response.email || email || '',
            authority: response.authority || response.authorityS || 'USER',
            token: response.token || response.accessToken || ''
          };
          
          localStorage.setItem('user', JSON.stringify(userData));
          
          // Store authority separately for quick access
          if (userData.authority) {
            localStorage.setItem('authority', userData.authority);
          }
          
          console.log('✅ User session stored in localStorage');
          console.log('👤 User:', userData.username);
          console.log('🔑 Authority:', userData.authority);
        }
      })
    );
  }

  // ========================
  // STORE USER SESSION
  // ========================
  setUserSession(response: any, email: string) {
    // Extract username from email (tsion@gmail.com -> tsion)
    const usernameFromEmail = email ? email.split('@')[0] : 'User';
    
    const userData = {
      username: response.username || response.name || usernameFromEmail,
      email: email || response.email || '',
      authority: response.authority || response.authorityS || 'USER',
      token: response.token || response.accessToken || ''
    };
    
    // Store user data in localStorage
    localStorage.setItem('user', JSON.stringify(userData));
    
    // Store token separately if needed
    if (userData.token) {
      localStorage.setItem('token', userData.token);
    }
    
    // Store authority separately for quick access
    if (userData.authority) {
      localStorage.setItem('authority', userData.authority);
    }
    
    return userData;
  }

  // ========================
  // GET USER FROM STORAGE
  // ========================
  getUserFromStorage() {
    const stored = localStorage.getItem('user');
    if (stored) {
      try {
        return JSON.parse(stored);
      } catch (e) {
        console.error('Error parsing user data:', e);
        return null;
      }
    }
    return null;
  }

  // ========================
  // REGISTER
  // ========================
  register(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/signup`, data);
  }

  // ========================
  // FORGOT PASSWORD (SEND OTP)
  // ========================
  forgotPassword(email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/forgot-password`, { email });
  }

  // ========================
  // VERIFY OTP  
  // ========================
  verifyOtp(payload: { email: string; otp: string }): Observable<any> {
    return this.http.post(`${this.baseUrl}/verify-otp`, payload);
  }

  // ========================
  // RESET PASSWORD (OTP + NEW PASSWORD)
  // ========================
  resetPassword(data: ResetPasswordRequest): Observable<any> {
    return this.http.post(`${this.baseUrl}/reset-password`, data);
  }

  // ========================
  // LOGOUT
  // ========================
  logout(): Observable<any> {
    // Clear all storage
    localStorage.removeItem('token');
    localStorage.removeItem('authority');
    localStorage.removeItem('user');
    sessionStorage.clear();
    this.loggedIn.next(false);

    // Call backend logout
    return this.http.post(`${this.baseUrl}/logout`, {}, { withCredentials: true }).pipe(
      tap(() => {
        this.loggedIn.next(false);
        this.router.navigate(['/login']);
      }),
      catchError((error) => {
        console.error('Logout error:', error);
        this.router.navigate(['/login']);
        return throwError(() => error);
      })
    );
  }

  // ========================
  // CHECK AUTH
  // ========================
  checkAuth(): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/check`, { withCredentials: true }).pipe(
      catchError(() => {
        return of(false);
      })
    );
  }

  // ========================
  // GET USER AUTHORITY
  // ========================
  getUserAuthority(): Observable<string> {
    return this.http.get<{ authority: string }>(`${this.baseUrl}/authority`, {
      withCredentials: true
    }).pipe(
      map(res => res.authority),
      catchError(() => of('USER'))
    );
  }

  // ========================
  // REFRESH TOKEN
  // ========================
  refreshToken(): Observable<any> {
    return this.http.post(`${this.baseUrl}/refresh-token`, {}, {
      withCredentials: true
    }).pipe(
      tap((response: any) => {
        if (response.token) {
          // Clear old token and store new one
          sessionStorage.removeItem('token');
          sessionStorage.setItem('token', response.token);
          localStorage.setItem('token', response.token);
          console.log('✅ Token refreshed');
        }
      }),
      catchError((error) => {
        console.error('Refresh token failed:', error);
        return throwError(() => error);
      })
    );
  }

  // ========================
  // GET TOKEN
  // ========================
  getToken(): string | null {
    // Check sessionStorage first, then localStorage
    const token = sessionStorage.getItem('token') || localStorage.getItem('token');
    console.log('🔑 getToken called, token exists:', !!token);
    return token;
  }

  // ========================
  // GET AUTHORITY
  // ========================
  getAuthority(): string | null {
    // Check localStorage first, then sessionStorage
    return localStorage.getItem('authority') || sessionStorage.getItem('authority');
  }

  // ========================
  // GET USERNAME
  // ========================
  getUsername(): string | null {
    const user = this.getUserFromStorage();
    return user ? user.username : null;
  }

  // ========================
  // GET CURRENT USER
  // ========================
  getCurrentUser(): any {
    return this.getUserFromStorage();
  }

  // ========================
  // CLEAR SESSION
  // ========================
  clearUserSession() {
    localStorage.removeItem('user');
    localStorage.removeItem('token');
    localStorage.removeItem('authority');
    sessionStorage.clear();
    this.loggedIn.next(false);
  }
}