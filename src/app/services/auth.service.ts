
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, BehaviorSubject, of } from 'rxjs';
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
  // LOGIN
  // ========================
  login(data: any): Observable<any> {
    console.log("LOGIN DATA:", JSON.stringify(data, null, 2));

    // Interceptor will add withCredentials, so we don't need to specify it here
    return this.http.post('http://localhost:8080/api/auth/login', data).pipe(
      tap((response: any) => {
        this.loggedIn.next(true);
        console.log("LOGIN RESPONSE >>>", response);
      })
    );
  }

  // ========================
  // REGISTER
  // ========================
  register(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/signup`, data); // Fixed endpoint
  }

  // FORGOT PASSWORD (SEND OTP)
  // ========================
  forgotPassword(email: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/forgot-password`, { email });
  }

  // VERIFY OTP  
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
  // LOGOUT - FIXED to call backend
  // ========================
  logout(): Observable<any> {
    localStorage.removeItem('isLoggedIn');
  localStorage.removeItem('user');
  this.loggedIn.next(false);
    return this.http.post(`${this.baseUrl}/logout`, {}).pipe(
      tap(() => {
        this.loggedIn.next(false);
        this.router.navigate(['/login']);
      })
    );
  }

  // ========================
  // CHECK AUTH - FIXED return type
  // ========================
  checkAuth(): Observable<boolean> {
    return this.http.get<boolean>(`${this.baseUrl}/check`).pipe(  // Note: /s not /check
      catchError(() => {
        return of(false);
      })
    );
  }
}

// import { Injectable } from '@angular/core';
// import { HttpClient } from '@angular/common/http';
// import { Router } from '@angular/router';
// import { Observable, BehaviorSubject } from 'rxjs';
// import { tap } from 'rxjs/operators';
// import { ResetPasswordRequest } from '../models/reset-password.model';

// @Injectable({
//   providedIn: 'root'
// })
// export class AuthService {

//   private baseUrl = 'http://localhost:8080/api/auth';

//   // Track login state
//   private loggedIn = new BehaviorSubject<boolean>(false);
//   isLoggedIn$ = this.loggedIn.asObservable();

//   constructor(
//     private http: HttpClient,
//     private router: Router
//   ) {}

//   // ========================
//   // LOGIN
//   // ========================
// login(data: any): Observable<any> {
//   console.log("LOGIN DATA:", JSON.stringify(data, null, 2));

//   return this.http.post(
//     'http://localhost:8080/api/auth/login',
//     data,
//     { withCredentials: true }   //  IMPORTANT for cookie auth
//   ).pipe(
//     tap(() => {
//       // No JWT storage anymore (cookie handles auth)
//       this.loggedIn.next(true);
//     })
//   );
// }
//   // ========================
//   // REGISTER
//   // ========================
//   register(data: any): Observable<any> {
//     return this.http.post(`${this.baseUrl}/register`, data);
//   }

//   // FORGOT PASSWORD (SEND OTP)
//   // ========================
//   forgotPassword(email: string): Observable<any> {
//     return this.http.post(`${this.baseUrl}/forgot-password`, { email });
//   }

// // VERIFY OTP  
// verifyOtp(payload: { email: string; otp: string }): Observable<any> {
//   return this.http.post(
//     `${this.baseUrl}/verify-otp`,
//     payload
//   );
// }

//   // ========================
//   // RESET PASSWORD (OTP + NEW PASSWORD)
//   // ========================
//   resetPassword(data: ResetPasswordRequest): Observable<any> {
//     return this.http.post(`${this.baseUrl}/reset-password`, data);
//   }

//   // ========================
//   // LOGOUT
//   // ========================
//   logout(): void {
   
//     this.loggedIn.next(false);

//     this.router.navigate(['/login']);
//   }

// checkAuth(): Observable<void> {
//   return this.http.get<void>(
//     'http://localhost:8080/api/auth/check',
//     { withCredentials: true }
//   );
// }


// }