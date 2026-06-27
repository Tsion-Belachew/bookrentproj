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

    // ✅ Skip adding token for auth endpoints (login, register, etc.)
    const isAuthEndpoint = req.url.includes('/api/auth/login') || 
                           req.url.includes('/api/auth/signup') ||
                           req.url.includes('/api/auth/forgot-password') ||
                           req.url.includes('/api/auth/verify-otp') ||
                           req.url.includes('/api/auth/reset-password');
    
    if (isAuthEndpoint) {
      console.log('🔓 Auth endpoint, skipping token');
      return next.handle(req);
    }

    const token = this.authService.getToken();
    console.log('Token exists:', !!token);

    let authReq = req.clone({
      withCredentials: true  // Sends the JSESSIONID cookie for session state
    });

    // ADD the Authorization header for API calls
    if (token) {
      authReq = authReq.clone({
        setHeaders: {
          Authorization: `Bearer ${token}`
        }
      });
      console.log('✅ Authorization header added for:', req.url);
    } else {
      console.warn('⚠️ No token found for:', req.url);
    }

    return next.handle(authReq).pipe(
      catchError((error: HttpErrorResponse) => {
        console.log("HTTP ERROR:", error.status, error.url);

        // ✅ Improved 401 handling - only logout if appropriate
        if (error.status === 401 && !this.isLoggingOut) {
          console.log("🔐 401 Unauthorized detected");
          
          // Check if this is a login endpoint (shouldn't happen with skip logic)
          if (req.url.includes('/api/auth/login')) {
            console.log('❌ Login failed with 401 - invalid credentials');
            return throwError(() => error);
          }
          
          // Check if we're already on login page
          if (this.router.url === '/login') {
            console.log('⏭️ Already on login page, not logging out again');
            return throwError(() => error);
          }
          
          // ✅ Only logout for protected endpoints
          const shouldLogout = !req.url.includes('/api/auth/') &&
                               !req.url.includes('/assets/') &&
                               !req.url.includes('.json');
          
          if (shouldLogout) {
            this.isLoggingOut = true;
            console.log("🔄 Session expired or invalid - logging out");
            
            // Clear session and navigate to login
            this.authService.clearUserSession();
            
            // Try to call logout API (but don't wait for it)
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
        }
        
        // For 403 or other errors, just pass through without logout
        return throwError(() => error);
      })
    );
  }
}