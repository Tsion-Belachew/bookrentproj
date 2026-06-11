import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, RouterLink, Router } from '@angular/router';
import { HeaderComponent } from '../layout/header/header.component';
import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, HeaderComponent],
  templateUrl: './admin-layout.component.html',
  styleUrls: ['./admin-layout.component.css']
})
export class AdminLayoutComponent implements OnInit {

    walletBalance: number = 0;

  // =========================
  // SIDEBAR
  // =========================
  isSidebarOpen = true;

  toggleSidebar() {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  // =========================
  // USER DATA
  // =========================
  username: string = '';
  profileImage: string = 'assets/awash.jpg';

  // =========================
  // 🔔 NOTIFICATIONS (REAL DATA)
  // =========================
  notifications: any[] = [];

  constructor(
    private router: Router,
    private http: HttpClient,
    private userService: UserService,
    private adminService: AdminService   //  ADDED
  ) {}

  ngOnInit(): void {
    this.loadUser();
    this.loadNotifications();   //  ADDED
    this.loadWalletBalance();   //  ADDED
  }


   // Add this method to load wallet balance
  loadWalletBalance() {
    this.userService.getWalletBalance().subscribe({
      next: (res: any) => {
        this.walletBalance = res.balance || 0;
      },
      error: (err) => {
        console.error('Error loading wallet balance:', err);
        this.walletBalance = 0;
      }
    });
  }
 // Add this for the plus icon
  addMoney() {
    const amount = prompt('Enter amount to add:', '100');
    if (amount && !isNaN(Number(amount))) {
      this.userService.rechargeWallet(Number(amount)).subscribe({
        next: (res) => {
          this.walletBalance = res.balance;
          alert('Wallet recharged successfully!');
        },
        error: (err) => {
          alert('Failed to recharge wallet');
        }
      });
    }
  }

  // =========================
  // 👤 LOAD USER FROM BACKEND
  // =========================
  loadUser() {
    this.userService.getMe().subscribe({
      next: (user) => {
        this.username = user.username;

        this.profileImage = user.profileImage
          ? `http://localhost:8080/${user.profileImage}`
          : 'assets/default-profile.png';
      },
      error: (err) => {
        console.error('Error loading user', err);
        this.username = 'Admin';
      }
    });
  }

  // =========================
  // 🔔 LOAD NOTIFICATIONS
  // =========================
  loadNotifications() {
    this.adminService.getRecentActivities().subscribe({
      next: (data) => {
        this.notifications = data ?? [];
      },
      error: (err) => {
        console.error('Notification error', err);
        this.notifications = [];
      }
    });
  }

  // =========================
  // 📷 UPLOAD PROFILE IMAGE
  // =========================
  onImageChange(event: any) {
    const file = event.target.files[0];
    if (!file) return;

    this.userService.uploadProfileImage(file).subscribe({
      next: () => {
        this.loadUser();
      },
      error: (err) => {
        console.error('Image upload failed', err);
      }
    });
  }

  // =========================
  // 🚪 LOGOUT
  // =========================
 logout() {
  this.http.post(
    'http://localhost:8080/api/auth/logout',
    {},
    { withCredentials: true }
  ).subscribe({
    next: () => {
      this.router.navigate(['/login']);
    },
    error: () => {
      this.router.navigate(['/login']);
    }
  });
}
}