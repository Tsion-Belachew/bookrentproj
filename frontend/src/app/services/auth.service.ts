import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl = 'http://localhost:8080/api/auth';

  // Track login state
  private loggedIn = new BehaviorSubject<boolean>(this.hasToken());
  isLoggedIn$ = this.loggedIn.asObservable();

  constructor(
    private http: HttpClient,
    private router: Router
  ) {}

  // ========================
  // LOGIN
  // ========================
 login(data: any): Observable<any> {
  console.log("this is the login data"+JSON.stringify(data, null, 2))
  return this.http.post(`${this.baseUrl}/login`, data).pipe(
    tap((res: any) => {

      localStorage.setItem('token', res.token);
      localStorage.setItem('role', res.role);
      localStorage.setItem('userId', res.userId);

      this.loggedIn.next(true); // sync state
    })
  );
}

  // ========================
  // LOGOUT
  // ========================
logout(): void {
  localStorage.clear(); // removes ALL stored session data

  this.loggedIn.next(false);

  this.router.navigate(['/login']).then(() => {
    window.location.reload(); // forces full app reset
  });
}

  // ========================
  // TOKEN HANDLING
  // ========================
  getToken(): string | null {
    return localStorage.getItem('token');
  }

  hasToken(): boolean {
    return !!localStorage.getItem('token');
  }

  // ========================
  // OPTIONAL: REGISTER
  // ========================
  register(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, data);
  }

  // ========================
  // OPTIONAL: GET USER ROLE
  // ========================
  getUserRole(): string | null {
    const token = this.getToken();
    if (!token) return null;

    // Decode JWT payload
    const payload = JSON.parse(atob(token.split('.')[1]));
    return payload.role || null;
  }
}