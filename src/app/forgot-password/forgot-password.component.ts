import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-forgot-password',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './forgot-password.component.html',
  styleUrls: ['./forgot-password.component.css']
})
export class ForgotPasswordComponent {

  email = '';

  message = '';

  constructor(private http: HttpClient) {}

  sendResetLink() {

    this.http.post(
      'http://localhost:8080/api/auth/forgot-password',
      { email: this.email }
    ).subscribe({

      next: () => {
        this.message = 'Reset link sent to email';
      },

      error: () => {
        this.message = 'Failed to send reset link';
      }
    });
  }
}