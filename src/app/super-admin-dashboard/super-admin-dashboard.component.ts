import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DashboardService } from '../services/dashboard.service';
import { UserService } from '../services/user.service';
import { BookService } from '../services/book.service';
import { BorrowService } from '../services/borrow.service';
import { finalize } from 'rxjs/operators';

@Component({
  selector: 'app-super-admin-dashboard',
  templateUrl: './super-admin-dashboard.component.html',
  styleUrls: ['./super-admin-dashboard.component.css'],
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe]
})
export class SuperAdminDashboardComponent implements OnInit {

  // Loading states
  loadingUsers: boolean = false;
  loadingBooks: boolean = false;
  loadingBorrows: boolean = false;
  loadingFinancial: boolean = false;
  loadingAudit: boolean = false;
  loadingSettings: boolean = false;
  loadingUpdate: boolean = false;  // ADD THIS
  loadingBranches: boolean = false;  // ADD THIS

  // Financial
  deposits: number = 0;
  withdrawals: number = 0;
  netBalance: number = 0;
  statements: any[] = [];

  // Users & Books
  totalUsers: number = 0;
  totalAdmins: number = 0;
  totalBooks: number = 0;
  totalBorrows: number = 0;
  totalBranches: number = 0;

  // System Settings
  libraryName: string = 'AIB Library';
  maxBorrowDays: number = 7;
  lateFee: number = 10;

  // Users for Authority Management
  users: any[] = [];

  // Audit Logs
  auditLogs: any[] = [];

  constructor(
    private dashboardService: DashboardService,
    private userService: UserService,
    private bookService: BookService,
    private borrowService: BorrowService
  ) {}

  ngOnInit(): void {
    this.loadAllData();
  }

  // ================= LOAD ALL DATA WITH LAZY LOADING =================
  loadAllData() {
    this.loadUsersLazy();
    this.loadBooksLazy();
    this.loadBorrowsLazy();
    this.loadFinancialLazy();
    this.loadAuditLogsLazy();
    this.loadBranchesLazy();
  }

  // ================= LAZY LOAD: USERS =================
  loadUsersLazy() {
    this.loadingUsers = true;
    this.userService.getAllUsers()
      .pipe(finalize(() => this.loadingUsers = false))
      .subscribe({
        next: (data) => {
          this.totalUsers = data.length;
          this.users = data.map(u => ({
            ...u,
            newAuthority: u.authority
          }));
          this.totalAdmins = data.filter(u => 
            u.authority === 'ADMIN' || u.authority === 'SUPER_ADMIN'
          ).length;
          console.log('✅ Users loaded:', this.totalUsers);
        },
        error: (err) => {
          console.error('❌ Error loading users:', err);
          this.totalUsers = 0;
        }
      });
  }

  // ================= LAZY LOAD: BOOKS =================
  loadBooksLazy() {
    this.loadingBooks = true;
    this.bookService.getBooks()
      .pipe(finalize(() => this.loadingBooks = false))
      .subscribe({
        next: (data) => {
          this.totalBooks = data.length;
          console.log('✅ Books loaded:', this.totalBooks);
        },
        error: (err) => {
          console.error('❌ Error loading books:', err);
          this.totalBooks = 0;
        }
      });
  }

  // ================= LAZY LOAD: BORROWS =================
  loadBorrowsLazy() {
    this.loadingBorrows = true;
    this.borrowService.getAllBorrows()
      .pipe(finalize(() => this.loadingBorrows = false))
      .subscribe({
        next: (data) => {
          this.totalBorrows = data.length;
          console.log('✅ Borrows loaded:', this.totalBorrows);
        },
        error: (err) => {
          console.error('❌ Error loading borrows:', err);
          this.totalBorrows = 0;
        }
      });
  }

  // ================= LAZY LOAD: BRANCHES =================
  loadBranchesLazy() {
    this.loadingBranches = true;
    this.dashboardService.getTotalBranches()
      .pipe(finalize(() => this.loadingBranches = false))
      .subscribe({
        next: (data) => {
          this.totalBranches = data;
          console.log('✅ Branches loaded:', this.totalBranches);
        },
        error: (err) => {
          console.error('❌ Error loading branches:', err);
          this.totalBranches = 0;
        }
      });
  }

  // ================= LAZY LOAD: FINANCIAL =================
  loadFinancialLazy() {
    this.loadingFinancial = true;
    
    this.dashboardService.getTotalDeposits().subscribe({
      next: (data) => {
        this.deposits = data;
        console.log('✅ Deposits loaded:', this.deposits);
      },
      error: (err) => console.error('❌ Error loading deposits:', err)
    });

    this.dashboardService.getTotalWithdrawals().subscribe({
      next: (data) => {
        this.withdrawals = data;
        console.log('✅ Withdrawals loaded:', this.withdrawals);
      },
      error: (err) => console.error('❌ Error loading withdrawals:', err)
    });

    this.dashboardService.getNetBalance().subscribe({
      next: (data) => {
        this.netBalance = data;
        console.log('✅ Net balance loaded:', this.netBalance);
      },
      error: (err) => console.error('❌ Error loading net balance:', err)
    });

    this.dashboardService.getStatements().subscribe({
      next: (data) => {
        this.statements = data;
        this.loadingFinancial = false;
        console.log('✅ Statements loaded:', this.statements.length);
      },
      error: (err) => {
        console.error('❌ Error loading statements:', err);
        this.loadingFinancial = false;
      }
    });
  }

  // ================= LAZY LOAD: AUDIT LOGS =================
  loadAuditLogsLazy() {
    this.loadingAudit = true;
    this.dashboardService.getAuditLogs()
      .pipe(finalize(() => this.loadingAudit = false))
      .subscribe({
        next: (data) => {
          this.auditLogs = data;
          console.log('✅ Audit logs loaded:', this.auditLogs.length);
        },
        error: (err) => {
          console.error('❌ Error loading audit logs:', err);
          this.auditLogs = [];
        }
      });
  }

  // ================= SAVE SETTINGS =================
  saveSettings() {
    this.loadingSettings = true;
    const settings = {
      libraryName: this.libraryName,
      maxBorrowDays: this.maxBorrowDays,
      lateFee: this.lateFee
    };
    this.dashboardService.saveSettings(settings)
      .pipe(finalize(() => this.loadingSettings = false))
      .subscribe({
        next: () => {
          alert('Settings saved successfully!');
        },
        error: (err) => {
          console.error('Error saving settings:', err);
          alert('Failed to save settings');
        }
      });
  }

  // ================= UPDATE AUTHORITY =================
  updateAuthority(user: any) {
    if (user.newAuthority === user.authority) {
      alert('No change in authority');
      return;
    }
    
    this.loadingUpdate = true;
    this.dashboardService.updateUserAuthority(user.id, user.newAuthority).subscribe({
      next: () => {
        user.authority = user.newAuthority;
        this.loadingUpdate = false;
        alert('Authority updated successfully!');
        this.loadUsersLazy(); // Reload users to update counts
      },
      error: (err) => {
        console.error('Error updating authority:', err);
        this.loadingUpdate = false;
        alert('Failed to update authority: ' + (err.error?.message || 'Unknown error'));
      }
    });
  }

  // ================= CHECK IF ANY LOADING =================
  loadingAny(): boolean {
    return this.loadingUsers || this.loadingBooks || this.loadingBorrows || 
           this.loadingFinancial || this.loadingAudit || this.loadingSettings ||
           this.loadingUpdate || this.loadingBranches;
  }

  // ================= RETRY LOADING =================
  retryLoading() {
    this.loadAllData();
  }
}