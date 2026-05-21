import { Component } from '@angular/core';
import { RouterOutlet, RouterModule } from '@angular/router';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { HeaderComponent } from './layout/header/header.component';

@Component({
  selector: 'app-root',
  standalone: true,

  imports: [
    RouterModule, RouterOutlet, HeaderComponent],

  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],

  template: `
    <div style="text-align:center">
      <router-outlet></router-outlet>
    </div>
  `
})
export class AppComponent {}