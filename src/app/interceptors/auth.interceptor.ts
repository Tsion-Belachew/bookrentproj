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

    // ALWAYS add withCredentials for ALL API requests (including login)
    const authReq = req.clone({
      withCredentials: true
    });

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        console.log("HTTP ERROR:", error);

        // Handle 401 unauthorized errors (but not during logout)
        if (error.status === 401 && !this.isLoggingOut) {
          this.isLoggingOut = true;
          console.log("Session expired or invalid cookie session");
          
          // Add return here and navigate after logout completes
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