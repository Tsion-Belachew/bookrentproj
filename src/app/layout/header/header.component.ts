import { Component } from '@angular/core';
import { Router, NavigationEnd } from '@angular/router';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { HttpClient } from '@angular/common/http';
@Component({
  selector: 'app-header',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './header.component.html',
  styleUrls: ['./header.component.css']
})
export class HeaderComponent {

  menuOpen = false;
  currentRoute = '';

   // LANGUAGE
  currentLang = 'en';

  translations: any = {
    en: {
      login: 'Login',
      signup: 'Signup'
    },
    am: {
      login: 'ግባ',
      signup: 'ይመዝገቡ'
    }
  };


  constructor(private router: Router, private http: HttpClient) {

    // track route changes
    this.router.events.subscribe(event => {
      if (event instanceof NavigationEnd) {
        this.currentRoute = event.urlAfterRedirects;
      }
    });
  }

 setLanguage(lang: string) {
    this.currentLang = lang;
  }

  toggleMenu() {
    this.menuOpen = !this.menuOpen;
  }

  closeMenu() {
    this.menuOpen = false;
  }

  logout() {
    this.http.post(
      'http://localhost:8080/api/auth/logout',
      {},
      { withCredentials: true }
    ).subscribe({
      next: () => {
        this.router.navigate(['/login']);
      }
    });
  }

  // ✅ show login/signup ONLY on home page
  isHome(): boolean {
    return this.currentRoute === '/' || this.currentRoute === '/home';
  }
}