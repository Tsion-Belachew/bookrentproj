//interceptor is angular JWT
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

    console.log("INTERCEPTOR CALLED:", req.url);

    // Skip assets
    if (req.url.includes('/assets/')) {
      return next.handle(req);
    }

    // ADD TOKEN (ONLY ADDITION YOU REQUESTED)
    const token = localStorage.getItem('token');

    const authReq = req.clone({
      setHeaders: {
        Authorization: `Bearer ${token}`
      },
      withCredentials: true
    });

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        console.log("HTTP ERROR:", error);

        // Handle 401 unauthorized errors (but not during logout)
        if (error.status === 401 && !this.isLoggingOut) {
          this.isLoggingOut = true;
          console.log("Session expired or invalid cookie session");
          
          this.authService.logout().subscribe({
            next: () => {
              this.router.navigate(['/login']);
              this.isLoggingOut = false;
            },
            error: () => {
              this.router.navigate(['/login']);
              this.isLoggingOut = false;
            }
          });
        }
    
        return throwError(() => error);
      })
    );
  }
}