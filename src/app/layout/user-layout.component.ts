import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink } from '@angular/router';
import { HeaderComponent } from '../layout/header/header.component';

 
import { RouterModule, Router } from '@angular/router';
 import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';
import { HttpClient } from '@angular/common/http';
import { AuthService } from '../services/auth.service';


 @Component({
  selector: 'app-user-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterLink, HeaderComponent],
  templateUrl: './user-layout.component.html',
  styleUrls: ['./user-layout.component.css']
})
export class UserLayoutComponent implements OnInit {
  
  walletBalance: number = 0;
  notifications: any[] = [];
  username: string = '';
  profileImage: string = 'assets/awash.jpg';
  userEmail: string = '';

  constructor(
    private router: Router,
    private http: HttpClient,
    private userService: UserService,
    private adminService: AdminService, 
    private authService: AuthService
  ) {}


  ngOnInit(): void {
    this.loadUsernameFromStorage();

    this.loadUser();
    this.loadNotifications();   //  ADDED
    this.loadWalletBalance();

  }

    // =========================
  // 👤 LOAD USERNAME FROM STORAGE
  // =========================
  loadUsernameFromStorage() {
    // Try to get from auth service
    const userData = this.authService.getUserFromStorage();
    
    if (userData) {
      // Use username from stored session
      this.username = userData.username || 'User';
      this.userEmail = userData.email || '';
      console.log('Username loaded from storage:', this.username);
      console.log('User email from storage:', this.userEmail);
    } else {
      // Fallback: try to get from localStorage directly
      const storedUser = localStorage.getItem('user');
      if (storedUser) {
        try {
          const user = JSON.parse(storedUser);
          this.username = user.username || 'User';
          this.userEmail = user.email || '';
          console.log('Username loaded from localStorage:', this.username);
        } catch (e) {
          console.error('Error parsing user data:', e);
          this.username = 'User';
        }
      }
    }
  }

loadUser() {
  this.userService.getMe().subscribe({
    next: (user) => {
      // Use username from API if available, otherwise keep the one from storage
      if (user.username) {
        this.username = user.username;
      }
      
      // Update email if available
      if (user.email) {
        this.userEmail = user.email;
      }

      // Update profile image
      this.profileImage = user.profileImage
        ? `http://localhost:8080/${user.profileImage}`
        : 'assets/default-profile.png';

      // Store updated user data
      this.updateUserInStorage(user);
      
      console.log('User loaded from API:', this.username);
    },
    error: (err) => {
      console.error('Error loading user from API:', err);
      // Keep the username from storage as fallback, or use 'Admin' if not available
      if (!this.username) {
        this.username = 'Admin';  // Using 'Admin' from second version
      }
    }
  });
}

   // =========================
  // 💾 UPDATE USER IN STORAGE
  // =========================
  updateUserInStorage(user: any) {
    const storedUser = localStorage.getItem('user');
    if (storedUser) {
      try {
        const existingUser = JSON.parse(storedUser);
        // Merge with new data but keep username from email if not provided
        const updatedUser = {
          ...existingUser,
          ...user,
          // Keep the email-based username if API doesn't provide one
          username: user.username || existingUser.username || this.username
        };
        localStorage.setItem('user', JSON.stringify(updatedUser));
        console.log('User data updated in storage:', updatedUser);
      } catch (e) {
        console.error('Error updating user in storage:', e);
      }
    }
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

  isSidebarOpen = true;

  toggleSidebar() {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  getDisplayName(): string {
    return this.username || 'User';
  }

  getUserInitial(): string {
    return this.getDisplayName().charAt(0).toUpperCase();
  }



}