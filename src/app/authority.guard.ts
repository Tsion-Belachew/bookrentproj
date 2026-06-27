import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from './services/auth.service';
import { map, catchError, of } from 'rxjs';

export const AuthorityGuard = (requiredAuthority: string): CanActivateFn => {
  return () => {
    const authService = inject(AuthService);
    const router = inject(Router);

    return authService.getUserAuthority().pipe(
      map((authority: string) => {
        if (authority === requiredAuthority) {
          return true;
        }
        // Redirect based on authority
        if (authority === 'ADMIN') {
          return router.createUrlTree(['/admin-dashboard']);
        } else if (authority === 'USER') {
          return router.createUrlTree(['/user-dashboard']);
        }
        return router.createUrlTree(['/login']);
      }),
      catchError(() => {
        return of(router.createUrlTree(['/login']));
      })
    );
  };
};