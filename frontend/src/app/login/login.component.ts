import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { HttpClient } from '@angular/common/http';

import { AuthService } from '../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginComponent {

  email = '';
  password = '';
  message = '';

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  // ========================
  // LOGIN
  // ========================
  login() {
  const data = {
    email: this.email,
    password: this.password
  };

  this.authService.login(data).subscribe({

    next: (res) => {

      console.log("LOGIN RESPONSE >>>", res);

      const role = (res.role || '').toUpperCase().trim();
      // console.log("NORMALIZED ROLE =", role);

      // ✅ SAVE AUTH DATA (IMPORTANT for dashboard)
      localStorage.setItem('token', res.token);
      localStorage.setItem('role', res.role);

      this.message = "Login successful";

      // ================= REDIRECT =================
      const target = role.includes('ADMIN')
        ? '/admin-dashboard'
        : '/user/dashboard';

      this.router.navigate([target]).then(() => {
        // optional refresh trigger (safe)
         setTimeout(() => {
      window.dispatchEvent(new Event('dashboard-refresh'));
    }, 200);
  });
    },

    error: (err) => {
      console.error("Login error:", err);

      if (err.error?.message) {
        this.message = err.error.message;
      } else if (typeof err.error === 'string') {
        this.message = err.error;
      } else if (err.status === 0) {
        this.message = "Cannot connect to server";
      } else {
        this.message = "Invalid credentials";
      }
    }
  });
}// ========================
  // NAV TO SIGNUP
  // ========================
  goToSignup() {
    this.router.navigate(['/signup']);
  }
}