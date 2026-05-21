import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BorrowService } from '../services/borrow.service';

@Component({
  selector: 'app-borrow-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './borrow-list.component.html'
})
export class BorrowListComponent implements OnInit {

  borrows: any[] = [];
  searchText: string = '';
  role: string | null = null;
  overdueExists: boolean = false;

  constructor(private borrowService: BorrowService) {}

  ngOnInit(): void {
    this.role = localStorage.getItem('role')
      ?.replace('ROLE_', '')
      .trim()
      .toUpperCase() || '';

    this.loadBorrows();
  }

  // ================= LOAD ALL (FIXED ONLY ONE) =================
  loadBorrows() {
    this.borrowService.getAllBorrows().subscribe({
      next: (data) => {
        this.borrows = data;
        this.checkOverdue(); // ✅ keep overdue logic
      },
      error: (err) => console.error(err)
    });
  }

  // ================= OVERDUE CHECK =================
  isOverdue(b: any): boolean {
    if (!b?.dueDate || b?.returnDate) return false;
    return new Date(b.dueDate).getTime() < new Date().getTime();
  }

  isNotOverdue(b: any): boolean {
    return !this.isOverdue(b);
  }

  checkOverdue() {
    this.overdueExists = this.borrows.some(b => this.isOverdue(b));
  }

  // ================= APPROVE =================
// ================= APPROVE =================
approve(id: number) {
  this.borrowService.approveBorrow(id).subscribe({
    next: () => {
      this.loadBorrows();
      alert('Borrow approved successfully ✅');
    },
    error: err => console.error(err)
  });
}

  // ================= REJECT =================
  reject(id: number) {
    this.borrowService.rejectBorrow(id).subscribe({
      next: () => this.loadBorrows(),
      error: err => console.error(err)
    });
  }

  // ================= RETURN =================
  returnBook(id: number) {
    this.borrowService.returnBook(id).subscribe({
      next: () => this.loadBorrows(),
      error: err => console.error(err)
    });
  }

  // ================= DELETE =================
  deleteBorrow(id: number) {
    this.borrowService.deleteBorrow(id).subscribe({
      next: () => this.loadBorrows(),
      error: err => console.error(err)
    });
  }

  // ================= SEARCH =================
  filteredBorrows() {
    if (!this.searchText) return this.borrows;

    const text = this.searchText.toLowerCase();

    return this.borrows.filter(b =>
      b.user?.userName?.toLowerCase().includes(text) ||
      b.book?.title?.toLowerCase().includes(text) ||
      b.requestStatus?.toLowerCase().includes(text) ||
      b.borrowStatus?.toLowerCase().includes(text)
    );
  }
}