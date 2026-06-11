import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';
import { trigger, transition, style, animate } from '@angular/animations';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';
import { DashboardRefreshService } from '../services/dashboard-refresh.service';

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

  // ================= DATA =================
  recentActivities: any[] = [];

  totalUsers = 0;
  totalBooks = 0;
  totalBorrows = 0;
  activeBorrows = 0;

  // ================= FILTERS =================
  filterType: string = '';
  filterDate: string = '';
  searchText: string = '';


  constructor(
    private userService: UserService,
    private adminService: AdminService,
    private refreshService: DashboardRefreshService

  ) {}

ngOnInit(): void {

  this.refreshDashboard();

  this.refreshService.refresh$.subscribe(() => {
    this.refreshDashboard();
  });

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
        this.recentActivities = data;
      },
      error: (err) => {
        console.error("ACTIVITIES ERROR:", err);
      }
    });
  }

  // ================= FILTERED ACTIVITIES =================
  get filteredActivities() {
    return this.recentActivities.filter(a => {

      const matchesType = this.filterType
        ? a.type === this.filterType
        : true;

      const matchesSearch = this.searchText
        ? (a.user + a.action + a.details)
            .toLowerCase()
            .includes(this.searchText.toLowerCase())
        : true;

      const matchesDate = this.filterDate
        ? new Date(a.createdAt).toDateString() === new Date(this.filterDate).toDateString()
        : true;

      return matchesType && matchesSearch && matchesDate;
    });
  }

  // ================= ICONS =================
  getActivityIcon(type: string = ''): string {

    switch (type) {
      case 'BORROW':
        return 'bi-book';

      case 'RETURN':
        return 'bi-arrow-return-left';

      case 'USER':
        return 'bi-person-plus';

      default:
        return 'bi-info-circle';
    }
  }

refreshDashboard() {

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

  // ACTIVITIES
  this.adminService.getRecentActivities().subscribe({
    next: (data) => {
      this.recentActivities = data ?? [];
    },
    error: (err) => {
      console.error("ACTIVITIES ERROR:", err);
      this.recentActivities = [];
    }
  });
}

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

}