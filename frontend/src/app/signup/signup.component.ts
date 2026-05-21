import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';
import { ApiResponse } from '../models/api-response';
import { Router } from '@angular/router';

@Component({
  selector: 'app-signup',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './signup.html',
  styleUrls: ['./signup.css']
})
export class SignupComponent {

  user = {
    userName: '',
    phoneNumber: '',
    email: '',
    password: ''
  };

  message = '';

  phonePattern: string = '^(\\+251|251|0)?9\\d{8}$';

  constructor(private userService: UserService, private router: Router   // ✅ FIXED
) {}

  signup() {
  console.log("Signup clicked", this.user);

  this.userService.signup(this.user).subscribe({
   
   next: (res: any) => {
  const msg = (res as any).message || res;
   setTimeout(() => {
      this.router.navigate(['/login']); // 👈 redirect here
    }, 1000);

  alert(msg || "Signup successful"),

      // OPTIONAL: reset form
      this.user = { userName: '', phoneNumber: '', email: '', password: '' };
    },
    error: (err) => {
      console.error("ERROR:", err);
      alert("Signup failed!");
    }
  });
}
}