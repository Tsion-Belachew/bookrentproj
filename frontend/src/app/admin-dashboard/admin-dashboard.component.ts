import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { UserService } from '../services/user.service';
import { AdminService } from '../services/admin.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrl: './admin-dashboard.css'
})
export class AdminDashboardComponent implements OnInit {
  
  // USERS
  totalUsers = 0;
  approved = 0;
  pending = 0;
  blocked = 0;

   // BORROWS
  totalBorrows = 0;
  pendingBorrows = 0;
  approvedBorrows = 0;
  rejectedBorrows = 0;
  returnedBorrows = 0;


  constructor(private userService: UserService,
              private adminService: AdminService ) {}

  ngOnInit(): void {
    this.loadStats();
     this.loadBorrowStats();
  }

  loadStats() {
    this.userService.getAllUsers().subscribe({
      next: (data) => {
        this.totalUsers = data.length;
        this.approved = data.filter(u => u.status === 'APPROVED').length;
        this.pending = data.filter(u => u.status === 'PENDING').length;
        this.blocked = data.filter(u => u.status === 'BLOCKED').length;

        console.log("DASHBOARD STATS LOADED:", {
          total: this.totalUsers,
          approved: this.approved,
          pending: this.pending,
          blocked: this.blocked
        });

      },
      error: (err) => {
        console.error("DASHBOARD LOAD ERROR:", err);
      }
    });
  }


loadBorrowStats() {
  this.adminService.getBorrowStats().subscribe({
    next: (data) => {

      console.log("RAW BORROW STATS:", data);

      this.totalBorrows = data?.totalBorrows ?? 0;
      this.pendingBorrows = data?.pending ?? 0;
      this.approvedBorrows = data?.approved ?? 0;
      this.rejectedBorrows = data?.rejected ?? 0;
      this.returnedBorrows = data?.returned ?? 0;

    },
    error: (err) => {
      console.error("BORROW STATS ERROR:", err);
    }
  });
}

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
  }
}