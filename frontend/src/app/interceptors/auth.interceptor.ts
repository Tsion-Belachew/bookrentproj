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

@Injectable()
export class AuthInterceptor implements HttpInterceptor {

  private router = inject(Router);
  private isLoggingOut = false;

  intercept(req: HttpRequest<any>, next: HttpHandler): Observable<HttpEvent<any>> {

    console.log("🔐 INTERCEPTOR CALLED:", req.url);

    // ✅ Skip auth endpoints ONLY (important fix)
    if (
      req.url.includes('/api/auth/login') ||
      req.url.includes('/api/auth/signup')
    ) {
      return next.handle(req);
    }

    const token = localStorage.getItem('token');

    console.log("TOKEN:", token);

    // ❌ If no token, DO NOT break request (just continue)
    if (!token) {
      console.log("❌ NO TOKEN FOUND");
      return next.handle(req);
    }

    // ✅ attach token
    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      }
    });

    console.log("✅ TOKEN ATTACHED");

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {

        if ((error.status === 401 || error.status === 403) && !this.isLoggingOut) {

          console.log("🚨 Session expired or invalid token");

          this.isLoggingOut = true;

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