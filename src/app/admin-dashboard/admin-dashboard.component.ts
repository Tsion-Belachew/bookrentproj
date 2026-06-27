import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';
import { trigger, transition, style, animate } from '@angular/animations';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { DashboardRefreshService } from '../services/dashboard-refresh.service';
import { timeout, catchError } from 'rxjs/operators';
import { of } from 'rxjs';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.css'],
  animations: [
    trigger('fadeInUp', [
      transition(':enter', [
        style({ opacity: 0, transform: 'translateY(10px)' }),
        animate('250ms ease-out', style({ opacity: 1, transform: 'translateY(0)' }))
      ])
    ])
  ]
})
export class AdminDashboardComponent implements OnInit {

  isLoading: boolean = false;

  // ================= DATA =================
  recentActivities: any[] = [];
  totalUsers = 0;
  totalBooks = 0;
  totalBorrows = 0;
  activeBorrows = 0;

  // ================= SUPER ADMIN DATA =================
  systemAdmins: number = 0;
  totalRevenue: number = 0;
  branches: number = 0;

  // ================= FILTERS =================
  filterType: string = '';
  filterDate: string = '';
  searchText: string = '';

  // ================= authority =================
  userAuthority: string = 'ADMIN';
  isSuperAdmin: boolean = false;

  constructor(
    private userService: UserService,
    private adminService: AdminService,
    private refreshService: DashboardRefreshService
  ) {}

  ngOnInit(): void {
    // Get user authority from localStorage
    this.userAuthority = localStorage.getItem('authority') || 'ADMIN';
    this.isSuperAdmin = this.userAuthority === 'SUPER_ADMIN';

    console.log('👤 User Authority:', this.userAuthority);
    console.log('👑 Is SuperAdmin:', this.isSuperAdmin);

    // Load dashboard data
    this.refreshDashboard();

    // Load Super Admin data if applicable
    this.loadSuperAdminData();

    // Subscribe to refresh events
    this.refreshService.refresh$.subscribe(() => {
      this.refreshDashboard();
      this.loadSuperAdminData();
    });
  }

  // ================= GET USER DISPLAY NAME =================
  getUserDisplay(activity: any): string {
    if (!activity) return 'System';
    
    // Try different property names for user
    if (activity.user) {
      if (typeof activity.user === 'string') return activity.user;
      if (activity.user.name) return activity.user.name;
      if (activity.user.username) return activity.user.username;
      if (activity.user.email) return activity.user.email;
    }
    if (activity.username) return activity.username;
    if (activity.userName) return activity.userName;
    if (activity.email) return activity.email;
    if (activity.userEmail) return activity.userEmail;
    
    return 'System';
  }

  // ================= LOAD STATS =================
  loadStats() {
    // USERS
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.totalUsers = users.length;
      },
      error: (err) => {
        console.error("USER STATS ERROR:", err);
      }
    });

    // BORROWS + BOOKS
    this.adminService.getBorrowStats().subscribe({
      next: (res) => {
        console.log("RAW DASHBOARD STATS:", res);
        this.totalBorrows = res?.totalBorrows ?? 0;
        this.activeBorrows = res?.activeBorrows ?? res?.pending ?? 0;
        this.totalBooks = res?.totalBooks ?? 0;
      },
      error: (err) => {
        console.error("BORROW STATS ERROR:", err);
      }
    });
  }

  // ================= LOAD ACTIVITIES =================
loadActivities() {
  this.adminService.getRecentActivities().subscribe({
    next: (data) => {
      this.isLoading = false;
      console.log('📋 RAW ACTIVITIES:', data);
      if (data && data.length > 0) {
        data.forEach((activity, index) => {
          console.log(`📋 Activity ${index + 1}:`, {
            message: activity.message,
            type: activity.type,
            createdAt: activity.createdAt,
            status: activity.status
          });
        });
      }
      this.recentActivities = data;
    },
    error: (err) => {
      console.error("ACTIVITIES ERROR:", err);
      this.isLoading = false;
    }
  });
}

  // ================= FILTERED ACTIVITIES =================
  get filteredActivities() {
    return this.recentActivities.filter(a => {
      const matchesType = this.filterType ? a.type === this.filterType : true;
      
      // FIX: Handle null/undefined values
      const searchText = this.searchText?.toLowerCase() || '';
      const userText = (a.user || a.username || '').toLowerCase();
      const actionText = (a.action || '').toLowerCase();
      const detailsText = (a.details || '').toLowerCase();
      const messageText = (a.message || '').toLowerCase();
      
      const matchesSearch = searchText
        ? (userText + actionText + detailsText + messageText).includes(searchText)
        : true;
        
      const matchesDate = this.filterDate
        ? new Date(a.createdAt).toDateString() === new Date(this.filterDate).toDateString()
        : true;
        
      return matchesType && matchesSearch && matchesDate;
    });
  }

  // ================= ICONS =================
  // getActivityIcon(type: string = ''): string {
  //   switch (type) {
  //     case 'BORROW': return 'bi-book';
  //     case 'RETURN': return 'bi-arrow-return-left';
  //     case 'USER': return 'bi-person-plus';
  //     default: return 'bi-info-circle';
  //   }
  // }

  // ================= REFRESH DASHBOARD WITH TIMEOUT =================
  refreshDashboard() {
    this.isLoading = true;

    // USERS
    this.userService.getAllUsers().subscribe({
      next: (users) => {
        this.totalUsers = users?.length ?? 0;
      },
      error: (err) => {
        console.error("USER ERROR:", err);
        this.totalUsers = 0;
      }
    });

    // STATS
    this.adminService.getBorrowStats().subscribe({
      next: (res) => {
        this.totalBorrows = res?.totalBorrows ?? 0;
        this.activeBorrows = res?.activeBorrows ?? res?.pending ?? 0;
        this.totalBooks = res?.totalBooks ?? 0;
      },
      error: (err) => {
        console.error("STATS ERROR:", err);
        this.totalBorrows = 0;
        this.activeBorrows = 0;
        this.totalBooks = 0;
      }
    });

    // ACTIVITIES with timeout
    this.adminService.getRecentActivities()
      .pipe(
        timeout(15000), // 15 second timeout
        catchError((err) => {
          console.error("ACTIVITIES TIMEOUT/ERROR:", err);
          this.recentActivities = [];
          this.isLoading = false;
          return of([]);  // Return empty array on error
        })
      )
      .subscribe({
        next: (data) => {
          this.recentActivities = data ?? [];
          this.isLoading = false;
          console.log('📋 Activities loaded:', this.recentActivities.length);
        },
        error: (err) => {
          console.error("ACTIVITIES ERROR:", err);
          this.recentActivities = [];
          this.isLoading = false;
        }
      });
  }

  // ================= UPLOAD =================
  uploadFile() {
    console.log("Upload clicked");
  }

  // ================= LOGOUT =================
  logout(): void {
    this.userService.logout().subscribe({
      next: () => {
        console.log("Logged out successfully");
      },
      error: () => {
        console.log("Logout failed but forcing UI logout");
      }
    });
  }

  // ================= LOAD SUPER ADMIN DATA =================
  loadSuperAdminData() {
    // Only load if user is SuperAdmin
    if (this.isSuperAdmin) {
      // Get system admins count
      this.adminService.getSystemAdmins().subscribe({
        next: (data) => {
          this.systemAdmins = data?.length || 0;
        },
        error: (err) => {
          console.error('Error loading system admins:', err);
          this.systemAdmins = 0;
        }
      });

      // Get total revenue
      this.adminService.getTotalRevenue().subscribe({
        next: (data) => {
          this.totalRevenue = data?.total || 0;
        },
        error: (err) => {
          console.error('Error loading revenue:', err);
          this.totalRevenue = 0;
        }
      });

      // Get branches count
      this.adminService.getBranches().subscribe({
        next: (data) => {
          this.branches = data?.length || 0;
        },
        error: (err) => {
          console.error('Error loading branches:', err);
          this.branches = 0;
        }
      });
    }
  }

  // ================= FORMAT DATE =================
  formatDate(dateString: string): string {
    if (!dateString) return '-';
    try {
      const date = new Date(dateString);
      return date.toLocaleString('en-US', {
        year: 'numeric',
        month: 'short',
        day: 'numeric',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit'
      });
    } catch (e) {
      return dateString;
    }
  }

// ================= GET USER NAME FROM MESSAGE =================
getUserName(activity: any): string {
  if (!activity || !activity.message) return 'User';
  
  const message = activity.message;
  
  // Check if it's a book-related action
  if (message.includes('book') || message.includes('Book')) {
    // Extract admin name from "Admin (email) added..."
    const adminMatch = message.match(/Admin\s*\(([^)]+)\)/i);
    if (adminMatch) {
      return adminMatch[1]; // Returns the email
    }
  }
  
  // Regular user registration
  let name = message.replace('?? ', '');
  name = name.replace(/\s+(registered|borrowed|returned|logged in|updated|deleted|created|added|removed|modified).*$/, '');
  return name.charAt(0).toUpperCase() + name.slice(1) || 'User';
}

// ================= GET ACTION FROM MESSAGE =================
getActionText(activity: any): string {
  if (!activity || !activity.message) return '';
  
  const message = activity.message;
  
  // Book-related actions
  if (message.includes('added a new book')) {
    const bookMatch = message.match(/book:\s*["']?([^"']+)["']?/i);
    return bookMatch ? `added a new book: "${bookMatch[1]}"` : 'added a new book';
  }
  if (message.includes('updated book')) {
    const bookMatch = message.match(/book:\s*["']?([^"']+)["']?/i);
    return bookMatch ? `updated book: "${bookMatch[1]}"` : 'updated a book';
  }
  if (message.includes('deleted book')) {
    const bookMatch = message.match(/book:\s*["']?([^"']+)["']?/i);
    return bookMatch ? `deleted book: "${bookMatch[1]}"` : 'deleted a book';
  }
  if (message.includes('borrowed')) return 'borrowed a book';
  if (message.includes('returned')) return 'returned a book';
  
  // User-related actions
  if (message.includes('registered')) return 'registered';
  if (message.includes('logged in')) return 'logged in';
  if (message.includes('updated')) return 'updated';
  if (message.includes('deleted')) return 'deleted';
  if (message.includes('created')) return 'created';
  
  // Extract action after the name
  const match = message.match(/[^\s]+\s+([a-zA-Z\s]+)$/);
  if (match) {
    return match[1].trim();
  }
  
  return '';
}

// ================= GET ICON BASED ON ACTIVITY TYPE =================
getActivityIcon(type: string = '', message: string = ''): string {
  // Check message for book-related actions first
  if (message && (message.includes('book') || message.includes('Book'))) {
    return 'bi-book';
  }
  
  switch (type) {
    case 'BORROW': return 'bi-book';
    case 'RETURN': return 'bi-arrow-return-left';
    case 'USER': return 'bi-person-plus';
    case 'BOOK': return 'bi-book';
    case 'ADMIN': return 'bi-shield-lock';
    default: return 'bi-info-circle';
  }
}


}


// check with this

// import { Component, OnInit } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { UserService } from '../services/user.service';
// import { AdminService } from '../services/admin.service';
// import { trigger, transition, style, animate } from '@angular/animations';
// import { FormsModule } from '@angular/forms';
// import { DashboardRefreshService } from '../services/dashboard-refresh.service';
// import { timeout, catchError } from 'rxjs/operators';
// import { of } from 'rxjs';

// @Component({
//   selector: 'app-admin-dashboard',
//   standalone: true,
//   imports: [CommonModule, FormsModule],
//   templateUrl: './admin-dashboard.component.html',
//   styleUrls: ['./admin-dashboard.css'],
//   animations: [
//     trigger('fadeInUp', [
//       transition(':enter', [
//         style({ opacity: 0, transform: 'translateY(10px)' }),
//         animate('250ms ease-out', style({ opacity: 1, transform: 'translateY(0)' }))
//       ])
//     ])
//   ]
// })
// export class AdminDashboardComponent implements OnInit {

//   isLoading: boolean = false; // Changed to false initially

//   // ================= DATA =================
//   recentActivities: any[] = [];
//   totalUsers = 0;
//   totalBooks = 0;
//   totalBorrows = 0;
//   activeBorrows = 0;

//   // ================= SUPER ADMIN DATA =================
//   systemAdmins: number = 0;
//   totalRevenue: number = 0;
//   branches: number = 0;

//   // ================= FILTERS =================
//   filterType: string = '';
//   filterDate: string = '';
//   searchText: string = '';

//   // ================= authority =================
//   userAuthority: string = 'ADMIN';
//   isSuperAdmin: boolean = false;

//   constructor(
//     private userService: UserService,
//     private adminService: AdminService,
//     private refreshService: DashboardRefreshService
//   ) {}

//   ngOnInit(): void {
//     // Get user authority from localStorage
//     this.userAuthority = localStorage.getItem('authority') || 'ADMIN';
//     this.isSuperAdmin = this.userAuthority === 'SUPER_ADMIN';

//     console.log('👤 User Authority:', this.userAuthority);
//     console.log('👑 Is SuperAdmin:', this.isSuperAdmin);

//     // Load dashboard data
//     this.refreshDashboard();

//     // Load Super Admin data if applicable
//     this.loadSuperAdminData();

//     // Subscribe to refresh events
//     this.refreshService.refresh$.subscribe(() => {
//       this.refreshDashboard();
//       this.loadSuperAdminData();
//     });
//   }

//   // ================= GET USER DISPLAY NAME =================
//   getUserDisplay(activity: any): string {
//     if (!activity) return 'System';
    
//     // If there's a message, extract user name from it
//     if (activity.message) {
//       // Message format: "?? azarya dawit registered"
//       const match = activity.message.match(/\?\?\s*([^\s]+(?:\s+[^\s]+)*)\s+(registered|borrowed|returned)/);
//       if (match) {
//         return match[1];
//       }
//       return activity.message;
//     }
    
//     if (activity.user) {
//       if (typeof activity.user === 'string') return activity.user;
//       if (activity.user.name) return activity.user.name;
//       if (activity.user.username) return activity.user.username;
//     }
//     if (activity.username) return activity.username;
//     if (activity.userName) return activity.userName;
    
//     return 'User';
//   }

//   // ================= GET ACTION =================
//   getActivityAction(activity: any): string {
//     if (!activity) return '';
    
//     if (activity.action) return activity.action;
    
//     if (activity.message) {
//       if (activity.message.includes('registered')) return 'registered';
//       if (activity.message.includes('borrowed')) return 'borrowed a book';
//       if (activity.message.includes('returned')) return 'returned a book';
      
//       const match = activity.message.match(/[^\s]+\s+([a-zA-Z\s]+)$/);
//       if (match) {
//         return match[1].trim();
//       }
//     }
    
//     return '';
//   }

//   // ================= LOAD STATS =================
//   loadStats() {
//     this.userService.getAllUsers().subscribe({
//       next: (users) => {
//         this.totalUsers = users.length;
//       },
//       error: (err) => {
//         console.error("USER STATS ERROR:", err);
//       }
//     });

//     this.adminService.getBorrowStats().subscribe({
//       next: (res) => {
//         console.log("RAW DASHBOARD STATS:", res);
//         this.totalBorrows = res?.totalBorrows ?? 0;
//         this.activeBorrows = res?.activeBorrows ?? res?.pending ?? 0;
//         this.totalBooks = res?.totalBooks ?? 0;
//       },
//       error: (err) => {
//         console.error("BORROW STATS ERROR:", err);
//       }
//     });
//   }

//   // ================= LOAD ACTIVITIES =================
//   loadActivities() {
//     this.adminService.getRecentActivities().subscribe({
//       next: (data) => {
//         console.log('📋 RAW ACTIVITIES:', data);
//         if (data && data.length > 0) {
//           console.log('📋 First activity:', data[0]);
//         }
//         this.recentActivities = data;
//       },
//       error: (err) => {
//         console.error("ACTIVITIES ERROR:", err);
//         this.recentActivities = [];
//       }
//     });
//   }

//   // ================= FILTERED ACTIVITIES =================
//   get filteredActivities() {
//     return this.recentActivities.filter(a => {
//       const matchesType = this.filterType ? a.type === this.filterType : true;
      
//       const searchText = this.searchText?.toLowerCase() || '';
//       const messageText = (a.message || '').toLowerCase();
//       const userText = (a.user || '').toLowerCase();
//       const actionText = (a.action || '').toLowerCase();
//       const detailsText = (a.details || '').toLowerCase();
      
//       const matchesSearch = searchText
//         ? (messageText + userText + actionText + detailsText).includes(searchText)
//         : true;
        
//       const matchesDate = this.filterDate
//         ? new Date(a.createdAt).toDateString() === new Date(this.filterDate).toDateString()
//         : true;
        
//       return matchesType && matchesSearch && matchesDate;
//     });
//   }

//   // ================= ICONS =================
//   getActivityIcon(type: string = ''): string {
//     switch (type) {
//       case 'BORROW': return 'bi-book';
//       case 'RETURN': return 'bi-arrow-return-left';
//       case 'USER': return 'bi-person-plus';
//       default: return 'bi-info-circle';
//     }
//   }

//   // ================= REFRESH DASHBOARD =================
//   refreshDashboard() {
//     // USERS
//     this.userService.getAllUsers().subscribe({
//       next: (users) => {
//         this.totalUsers = users?.length ?? 0;
//       },
//       error: (err) => {
//         console.error("USER ERROR:", err);
//         this.totalUsers = 0;
//       }
//     });

//     // STATS
//     this.adminService.getBorrowStats().subscribe({
//       next: (res) => {
//         this.totalBorrows = res?.totalBorrows ?? 0;
//         this.activeBorrows = res?.activeBorrows ?? res?.pending ?? 0;
//         this.totalBooks = res?.totalBooks ?? 0;
//       },
//       error: (err) => {
//         console.error("STATS ERROR:", err);
//         this.totalBorrows = 0;
//         this.activeBorrows = 0;
//         this.totalBooks = 0;
//       }
//     });

//     // ACTIVITIES - Load immediately
//     this.adminService.getRecentActivities()
//       .pipe(
//         catchError((err) => {
//           console.error("ACTIVITIES ERROR:", err);
//           return of([]);
//         })
//       )
//       .subscribe({
//         next: (data) => {
//           this.recentActivities = data ?? [];
//           console.log('📋 Activities loaded:', this.recentActivities.length);
//         },
//         error: (err) => {
//           console.error("ACTIVITIES ERROR:", err);
//           this.recentActivities = [];
//         }
//       });
//   }

//   // ================= UPLOAD =================
//   uploadFile() {
//     console.log("Upload clicked");
//   }

//   // ================= LOGOUT =================
//   logout(): void {
//     this.userService.logout().subscribe({
//       next: () => {
//         console.log("Logged out successfully");
//       },
//       error: () => {
//         console.log("Logout failed but forcing UI logout");
//       }
//     });
//   }

//   // ================= LOAD SUPER ADMIN DATA =================
//   loadSuperAdminData() {
//     if (this.isSuperAdmin) {
//       this.adminService.getSystemAdmins().subscribe({
//         next: (data) => {
//           this.systemAdmins = data?.length || 0;
//         },
//         error: (err) => {
//           console.error('Error loading system admins:', err);
//           this.systemAdmins = 0;
//         }
//       });

//       this.adminService.getTotalRevenue().subscribe({
//         next: (data) => {
//           this.totalRevenue = data?.total || 0;
//         },
//         error: (err) => {
//           console.error('Error loading revenue:', err);
//           this.totalRevenue = 0;
//         }
//       });

//       this.adminService.getBranches().subscribe({
//         next: (data) => {
//           this.branches = data?.length || 0;
//         },
//         error: (err) => {
//           console.error('Error loading branches:', err);
//           this.branches = 0;
//         }
//       });
//     }
//   }

//   // ================= FORMAT DATE =================
//   formatDate(dateString: string): string {
//     if (!dateString) return '-';
//     try {
//       const date = new Date(dateString);
//       return date.toLocaleString('en-US', {
//         year: 'numeric',
//         month: 'short',
//         day: 'numeric',
//         hour: '2-digit',
//         minute: '2-digit',
//         second: '2-digit'
//       });
//     } catch (e) {
//       return dateString;
//     }
//   }
// }