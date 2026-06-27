import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { DashboardRefreshService } from '../services/dashboard-refresh.service';
import { AuthService } from '../services/auth.service';
import { CommonModule } from '@angular/common';
import { TranslateService } from '@ngx-translate/core';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, RouterLink, CommonModule, TranslateModule],
  templateUrl: './login.html',
  styleUrl: './login.css',
})
export class LoginComponent {

  // LOGIN FIELDS
  email = '';
  password = '';
  message = '';

  // FORGOT PASSWORD (OTP)
  step = 0; // 0 = email, 1 = OTP, 2 = new password

  showForgot = false;
  forgotEmail = '';
  otp = '';
  newPassword = '';

  constructor(
    private router: Router,
    private authService: AuthService,
    private translate: TranslateService,
    private refreshService: DashboardRefreshService
  ) {
    translate.setDefaultLang('en');
    this.translate.use('en');
  }

  // LANGUAGE SWITCH
  switchLanguage(language: string) {
    this.translate.use(language);

  }

  // ========================
// LOGIN - With Username from Email
// ========================
login() {
  const data = {
    email: this.email,
    password: this.password
  };

  this.authService.login(data).subscribe({
    next: (res) => {
      console.log("LOGIN RESPONSE >>>", res);

      // Extract username from email (e.g., tsion@gmail.com -> tsion)
      const username = this.email.split('@')[0];
      console.log("Extracted username:", username);

      // Handle both 'authority' and 'Authority' cases
      const authorityValue = res.authority || res.Authority || '';
      const authority = authorityValue.toUpperCase().trim();

      console.log("Authority value:", authorityValue);
      console.log("Authority after conversion:", authority);
      
      this.message = "Login successful";

      // Create user data object with username from email
      const userData = {
        username: username,
        email: this.email,
        authority: authorityValue,
        token: res.token || res.accessToken || '',
        // Include any other response data
        ...res
      };

      // Store user data in localStorage using the new approach
      localStorage.setItem('user', JSON.stringify(userData));
      localStorage.setItem('isLoggedIn', 'true');
      
      // Also store token separately for easier access
      if (userData.token) {
        localStorage.setItem('token', userData.token);
      }

      // Store authority separately for quick access
      localStorage.setItem('authority', authority);

      console.log("User data stored:", userData);

      const target = authority.includes('ADMIN')
        ? '/admin-dashboard'
        : '/user/dashboard';

      console.log("Navigating to:", target);
      console.log("Success Login ..", res);

      // Small delay to ensure cookie is set
      setTimeout(() => {
        this.router.navigate([target]).then(() => {
          this.refreshService.triggerRefresh();
        });
      }, 100);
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
}

  // // LOGIN
  // login() {
  //   const data = {
  //     email: this.email,
  //     password: this.password
  //   };

  //   this.authService.login(data).subscribe({
  //     next: (res) => {
  //       console.log("LOGIN RESPONSE >>>", res);

  //       // Handle both 'authority' and 'Authority' cases
  //       const authorityValue = res.authority || res.Authority || '';
  //       const authority = authorityValue.toUpperCase().trim();

  //       console.log("Authority value:", authorityValue);
  //       console.log("Authority after conversion:", authority); this.message = "Login successful";

  //       this.message = "Login successful";

  //       const target = authority.includes('ADMIN')
  //         ? '/admin-dashboard'
  //         : '/user/dashboard';

  //       console.log("Navigating to:", target);
  //       console.log("Success Login ..", res);

  //       //Store on local storage for testing
  //       localStorage.setItem('user', JSON.stringify(res));
  //       localStorage.setItem('isLoggedIn', 'true');

  //       // Small delay to ensure cookie is set
  //       setTimeout(() => {
  //         this.router.navigate([target]).then(() => {
  //           this.refreshService.triggerRefresh();
  //         });
  //       }, 100);
  //     },
  //     error: (err) => {
  //       console.error("Login error:", err);

  //       if (err.error?.message) {
  //         this.message = err.error.message;
  //       } else if (typeof err.error === 'string') {
  //         this.message = err.error;
  //       } else if (err.status === 0) {
  //         this.message = "Cannot connect to server";
  //       } else {
  //         this.message = "Invalid credentials";
  //       }
  //     }
  //   });
  // }

  // loginv1() {
  //   const data = {
  //     email: this.email,
  //     password: this.password
  //   };

  //   this.authService.login(data).subscribe({

  //     next: (res) => {

  //       console.log("LOGIN RESPONSE >>>", res);

  //       const authority = (res.authority || '').toUpperCase().trim();

  //       this.message = "Login successful";

  //       const target = authority.includes('ADMIN')
  //         ? '/admin-dashboard'
  //         : '/user/dashboard';

  //       console.log("Navigating to:", target);
  //       console.log("Success Login ..", res);

  //       this.router.navigate([target]).then(() => {
  //         this.refreshService.triggerRefresh();
  //       });
  //     },

  //     error: (err) => {
  //       console.error("Login error:", err);

  //       if (err.error?.message) {
  //         this.message = err.error.message;
  //       } else if (typeof err.error === 'string') {
  //         this.message = err.error;
  //       } else if (err.status === 0) {
  //         this.message = "Cannot connect to server";
  //       } else {
  //         this.message = "Invalid credentials";
  //       }
  //     }
  //   });
  // }

  // FORGOT PASSWORD TOGGLE
  toggleForgotPassword() {
    this.showForgot = !this.showForgot;

    // reset state when closing
    if (!this.showForgot) {
      this.step = 0;
      this.forgotEmail = '';
      this.otp = '';
      this.newPassword = '';
    }
  }

  // STEP 1: SEND OTP
  sendOtp() {

    if (!this.forgotEmail) {
      this.message = "Please enter email";

      return;
    }

    this.authService.forgotPassword(this.forgotEmail).subscribe({

      next: () => {
        this.step = 1; // move to OTP input
        this.message = "OTP sent to email";
      },

      error: (err) => {
        console.error(err);
        this.message = "Failed to send OTP";
      }
    });
  }

  // STEP 2: VERIFY OTP

  verifyOtp() {

    if (!this.otp) {
      this.message = "Enter OTP first";
      return;
    }

    const payload = {
      email: this.forgotEmail,
      otp: this.otp,
    };

    this.authService.verifyOtp(payload).subscribe({

      next: () => {
        this.step = 2; // show password field
        this.message = "OTP verified successfully";
      },

      error: () => {
        this.message = "Invalid or expired OTP";
      }
    });
  }

  // STEP 3: RESET PASSWORD
  resetPassword() {

    const payload = {
      email: this.forgotEmail,
      otp: this.otp,
      newPassword: this.newPassword
    };

    this.authService.resetPassword(payload).subscribe({

      next: () => {
        this.message = "Password reset successful";

        // reset everything
        this.step = 0;
        this.showForgot = false;
        this.forgotEmail = '';
        this.otp = '';
        this.newPassword = '';
      },

      error: () => {
        this.message = "Invalid OTP or expired";
      }
    });
  }

  // NAV TO SIGNUP
  goToSignup() {
    this.router.navigate(['/signup']);
  }

   goTolanding() {
     this.router.navigate(['/landing']);
  }
}