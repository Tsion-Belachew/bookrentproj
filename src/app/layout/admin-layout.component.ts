import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule, RouterLink, Router } from '@angular/router';
import { HeaderComponent } from '../layout/header/header.component';
import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';
import { AuthService } from '../services/auth.service'; // Import AuthService
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [CommonModule, RouterModule, RouterLink, HeaderComponent],
  templateUrl: './admin-layout.component.html',
  styleUrls: ['./admin-layout.component.css']
})
export class AdminLayoutComponent implements OnInit {

  // =========================
  // USER DATA
  // =========================
  username: string = '';
  userAuthority: string = '';
  userEmail: string = '';
  profileImage: string = 'assets/awash.jpg';
  walletBalance: number = 0;

  // =========================
  // SIDEBAR
  // =========================
  isSidebarOpen = true;

  // =========================
  // 🔔 NOTIFICATIONS
  // =========================
  notifications: any[] = [];

  constructor(
    private router: Router,
    private http: HttpClient,
    private userService: UserService,
    private adminService: AdminService,
    private authService: AuthService // ✅ ADD THIS
  ) {}

  ngOnInit(): void {
    this.checkScreenSize();
    this.loadUserFromSession(); // ✅ Load from session first
    this.loadNotifications();
    this.loadWalletBalance();
  }

  // =========================
  // CHECK SCREEN SIZE
  // =========================
  checkScreenSize() {
    if (window.innerWidth > 768) {
      this.isSidebarOpen = true;
    } else {
      this.isSidebarOpen = false;
    }
  }

  // =========================
  // TOGGLE SIDEBAR
  // =========================
  toggleSidebar() {
    this.isSidebarOpen = !this.isSidebarOpen;
  }

  // =========================
  // 👤 LOAD USER FROM SESSION (NEW)
  // =========================
  loadUserFromSession() {
    const userData = this.authService.getUserFromStorage();
    
    if (userData) {
      this.username = userData.username || 'User';
      this.userAuthority = userData.authority || 'USER';
      this.userEmail = userData.email || '';
      this.profileImage = userData.profileImage || 'assets/awash.jpg';
      
      console.log('✅ Username loaded from session:', this.username);
      console.log('✅ Authority loaded from session:', this.userAuthority);
    } else {
      // Fallback: Try API if no session data
      console.log('⚠️ No user session found, trying API...');
      this.loadUserFromApi();
    }
  }

  // =========================
  // 👤 LOAD USER FROM API (FALLBACK) - FIXED
  // =========================
  loadUserFromApi() {
    this.userService.getMe().subscribe({
      next: (user) => {
        console.log('Full user object from API:', user);
        
        this.username = user.username || user.name || 'User';
        this.userAuthority = user.authority || user.userAuthority || user.authority || user.type || '';
        this.userEmail = user.email || '';
        this.profileImage = user.profileImage
          ? `http://localhost:8080/${user.profileImage}`
          : 'assets/awash.jpg';
        
        // ✅ FIXED: Store in session with proper arguments (response and email)
        this.authService.setUserSession(user, this.userEmail);
        
        console.log('Set username from API:', this.username);
        console.log('Set userAuthority from API:', this.userAuthority);
      },
      error: (err) => {
        console.error('Error loading user from API:', err);
        // Set default values
        this.username = 'User';
        this.userAuthority = 'USER';
        this.profileImage = 'assets/awash.jpg';
      }
    });
  }

  // =========================
  // 👤 GET DISPLAY NAME (UPDATED)
  // =========================
  getDisplayName(): string {
    console.log('🔍 getDisplayName called - username:', this.username, 'authority:', this.userAuthority);
    
    if (!this.userAuthority) return this.username || 'User';
    
    const authority = this.userAuthority.toUpperCase();
    
    // Check for SUPER ADMIN first
    if (authority === 'SUPER ADMIN' ||
       authority === 'SUPERADMIN' ||
        authority === 'SUPER_ADMIN' ||
         authority === 'ROLE_SUPER_ADMIN') {
      return 'SUPERADMIN';
    } 
    // Then check for ADMIN
    else if (authority === 'ADMIN') {
      return 'ADMIN';
    } 
    // For regular users, show their actual username
    else {
      return this.username || 'USER';
    }
  }

  // =========================
  // 💰 WALLET
  // =========================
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
  // 🔔 NOTIFICATIONS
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
        this.loadUserFromApi(); // Reload user data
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
        // Clear session data
        this.authService.clearUserSession();
        this.router.navigate(['/login']);
      },
      error: () => {
        this.authService.clearUserSession();
        this.router.navigate(['/login']);
      }
    });
  }
}