import { inject } from '@angular/core';
import { Router, CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';
import { map, catchError, of } from 'rxjs';

export const authGuard: CanActivateFn = () => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // Check localStorage as a quick check
  const isLoggedIn = localStorage.getItem('isLoggedIn') === 'true';
  
  if (!isLoggedIn) {
    return router.createUrlTree(['/login']);
  }

  // Verify with backend
  return authService.checkAuth().pipe(
    map((isAuthenticated: boolean) => {
      console.log("AUTH GUARD - Is authenticated:", isAuthenticated);
      if (isAuthenticated) {
        return true;
      }
      localStorage.removeItem('isLoggedIn');
      return router.createUrlTree(['/login']);
    }),
    catchError(() => {
      localStorage.removeItem('isLoggedIn');
      return of(router.createUrlTree(['/login']));
    })
  );
};
// export const authGuard: CanActivateFn = () => {
//   const authService = inject(AuthService);
//   const router = inject(Router);

//   const token = document.cookie.includes('token=');
//   console.log("AUTH GUARD CHECK - TOKEN PRESENT:", token);
//   if(!token) return of(router.createUrlTree(['/login']));  // No token, redirect to login

//   return authService.checkAuth().pipe(
//     map((isAuthenticated: boolean) => {
//       if (isAuthenticated) {
//         return true;
//       }
//       return router.createUrlTree(['/login']);
//     }),
//     catchError(() => {
//       return of(router.createUrlTree(['/login']));
//     })
//   );
// };

// import { inject } from '@angular/core';
// import { Router, CanActivateFn } from '@angular/router';
// import { AuthService } from '../services/auth.service';
// import { map, catchError, of } from 'rxjs';

// export const authGuard: CanActivateFn = () => {
//   const authService = inject(AuthService);
//   const router = inject(Router);
//   // const token = document.cookie.includes('token=');
//   // console.log("AUTH GUARD CHECK - TOKEN PRESENT:", token);
//   // if(!token) return of(router.createUrlTree(['/login']));  // No token, redirect to login
//   // // Token exists, check if it's valid
//   // return true;

//     return authService.checkAuth().pipe(
//     map(() => true),
//     catchError(() => of(router.createUrlTree(['/login'])))
//   );
// };