import { Component } from '@angular/core';
import { RouterOutlet, RouterModule } from '@angular/router';
import { HTTP_INTERCEPTORS } from '@angular/common/http';
import { AuthInterceptor } from './interceptors/auth.interceptor';
import { HeaderComponent } from './layout/header/header.component';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-root',
  standalone: true,

  imports: [
    RouterModule,
    RouterOutlet,
    HeaderComponent
  ],

  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    }
  ],

  template: `
    <app-header></app-header>
    <div style="text-align:center">
      <router-outlet></router-outlet>
    </div>
  `
})
export class AppComponent {

  constructor(private translate: TranslateService) {
    this.translate.setDefaultLang('en');
    this.translate.use('en');
    this.translate.use('am');
  }
}