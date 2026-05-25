import { Injectable, inject } from '@angular/core';
import {
  HttpInterceptor,
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpErrorResponse
} from '@angular/common/http';

import { Observable, throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  private router = inject(Router);
  private authService = inject(AuthService);

  private isLoggingOut = false;

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {

    console.log("🔐 INTERCEPTOR CALLED:", req.url);

    // ✅ Skip auth endpoints ONLY
    if (
      req.url.includes('/api/auth/login') ||
      req.url.includes('/api/auth/signup')
    ) {
      return next.handle(req);
    }

    const token = localStorage.getItem('token');

    console.log("TOKEN:", token);

    // ❌ No token → continue request safely
    if (!token) {
      console.log("❌ NO TOKEN FOUND");
      return next.handle(req);
    }

    // ✅ Attach token
    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    console.log("✅ TOKEN ATTACHED");

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {

        console.log("🚨 HTTP ERROR:", error);

        // ✅ Only logout on unauthorized
        if (error.status === 401 && !this.isLoggingOut) {

          this.isLoggingOut = true;

          console.log("🚨 Session expired or invalid token");

          this.authService.logout(); // clears storage etc.
          localStorage.removeItem('token');

          this.router.navigate(['/login']);

          setTimeout(() => {
            this.isLoggingOut = false;
          }, 2000);
        }

        return throwError(() => error);
      })
    );
  }
}