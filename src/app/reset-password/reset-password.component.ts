import { Component, OnInit } from '@angular/core';

import { ActivatedRoute } from '@angular/router';

import { HttpClient } from '@angular/common/http';

import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent implements OnInit {

  token = '';

  password = '';

  message = '';

  constructor(
    private route: ActivatedRoute,
    private http: HttpClient
  ) {}

  ngOnInit(): void {

    this.token =
      this.route.snapshot.paramMap.get('token') || '';
  }

  resetPassword() {

    this.http.post(
      'http://localhost:8080/api/auth/reset-password',
      {
        token: this.token,
        password: this.password
      }
    ).subscribe({

      next: () => {
        this.message = 'Password reset successful';
      },

      error: () => {
        this.message = 'Reset failed';
      }
    });
  }
}