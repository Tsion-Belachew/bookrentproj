import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BorrowService } from '../services/borrow.service';
import { Router } from '@angular/router';
import { AuthService } from '../services/auth.service';
@Component({
  selector: 'app-user-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './user-dashboard.component.html',
  styleUrls: ['./user-dashboard.component.css']
})
export class UserDashboardComponent implements OnInit {

  borrows: any[] = [];

  // ================= STATS =================
  totalBorrows = 0;
  pendingBorrows = 0;
  returnedBorrows = 0;

  constructor(
    private borrowService: BorrowService,
    private router: Router,
    private authService: AuthService,
  ) {}

  ngOnInit(): void {
    this.loadBorrows();
  }

  // ================= LOAD FROM JWT (/my) =================
  loadBorrows() {

    this.borrowService.getMyBorrows().subscribe({
      next: (data: any[]) => {

        console.log("BORROWS FROM API:", data);

        this.borrows = data;

        // ================= STATS FIXED =================
        this.totalBorrows = data.length;

        this.pendingBorrows = data.filter(
          (b: any) => b.requestStatus === 'PENDING'
        ).length;

        this.returnedBorrows = data.filter(
          (b: any) => b.borrowStatus === 'RETURNED'
        ).length;

      },

      error: (err) => {
        console.error('BORROW LOAD ERROR:', err);

        this.borrows = [];
        this.totalBorrows = 0;
        this.pendingBorrows = 0;
        this.returnedBorrows = 0;
      }
    });
  }

  // ================= LOGOUT =================
 logout() {
  this.authService.logout()
      this.router.navigate(['/login']);
    
}
}