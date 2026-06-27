// import { Component, OnInit } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { FormsModule } from '@angular/forms';
// import { BorrowService } from '../services/borrow.service';

// @Component({
//   selector: 'app-borrow-list',
//   standalone: true,
//   imports: [CommonModule, FormsModule],
//   templateUrl: './borrow-list.component.html'
// })
// export class BorrowListComponent implements OnInit {

//   borrows: any[] = [];
//   searchText: string = '';
//   authority: string | null = null;
//   overdueExists: boolean = false;

//   constructor(private borrowService: BorrowService) {}

//   ngOnInit(): void {

//     this.loadBorrows();
//   }

//   // ================= LOAD ALL (FIXED ONLY ONE) =================
//   loadBorrows() {
//     this.borrowService.getAllBorrows().subscribe({
//       next: (data) => {
//         this.borrows = data;
//         this.checkOverdue(); // ✅ keep overdue logic
//       },
//       error: (err) => console.error(err)
//     });
//   }

//   // ================= OVERDUE CHECK =================
//   isOverdue(b: any): boolean {
//     if (!b?.dueDate || b?.returnDate) return false;
//     return new Date(b.dueDate).getTime() < new Date().getTime();
//   }

//   isNotOverdue(b: any): boolean {
//     return !this.isOverdue(b);
//   }

//   checkOverdue() {
//     this.overdueExists = this.borrows.some(b => this.isOverdue(b));
//   }

//   // ================= APPROVE =================
// // ================= APPROVE =================
// approve(id: number) {
//   this.borrowService.approveBorrow(id).subscribe({
//     next: () => {
//       this.loadBorrows();
//       alert('Borrow approved successfully ✅');
//     },
//     error: err => console.error(err)
//   });
// }

//   // ================= REJECT =================
//   reject(id: number) {
//     this.borrowService.rejectBorrow(id).subscribe({
//       next: () => this.loadBorrows(),
//       error: err => console.error(err)
//     });
//   }

//   // ================= RETURN =================
//   returnBook(id: number) {
//     this.borrowService.returnBook(id).subscribe({
//       next: () => this.loadBorrows(),
//       error: err => console.error(err)
//     });
//   }

//   // ================= DELETE =================
//   deleteBorrow(id: number) {
//     this.borrowService.deleteBorrow(id).subscribe({
//       next: () => this.loadBorrows(),
//       error: err => console.error(err)
//     });
//   }

//   // ================= SEARCH =================
//   filteredBorrows() {
//     if (!this.searchText) return this.borrows;

//     const text = this.searchText.toLowerCase();

//     return this.borrows.filter(b =>
//       b.user?.userName?.toLowerCase().includes(text) ||
//       b.book?.title?.toLowerCase().includes(text) ||
//       b.requestStatus?.toLowerCase().includes(text) ||
//       b.borrowStatus?.toLowerCase().includes(text)
//     );
//   }
// }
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
  authority: string | null = null;
  overdueExists: boolean = false;

  constructor(private borrowService: BorrowService) {}

ngOnInit(): void {
    // Get authority from where you stored it during login
    this.authority = localStorage.getItem('authority') || sessionStorage.getItem('authority');
    console.log('Current authority:', this.authority);
  
    // Option 2: From sessionStorage
    // this.authority = sessionStorage.getItem('authority');
    
    // Option 3: If you have a User object in localStorage
    // const user = JSON.parse(localStorage.getItem('user') || '{}');
    // this.authority = user.authority;
    
    
    this.loadBorrows();
  }

  // ================= LOAD ALL =================
  loadBorrows() {
    this.borrowService.getAllBorrows().subscribe({
      next: (data) => {
        this.borrows = data;
        this.checkOverdue();
        console.log('Loaded borrows:', this.borrows); // Debug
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
approve(id: number) {
  console.log('Approving borrow ID:', id);
  if (confirm('Are you sure you want to approve this borrow request?')) {
    this.borrowService.approveBorrow(id).subscribe({
      next: (updatedBorrow) => {
        // Update locally instead of reloading
        const index = this.borrows.findIndex(b => b.id === id);
        if (index !== -1) {
          this.borrows[index] = updatedBorrow;
          this.checkOverdue(); // Re-check overdue status
        }
        alert('Borrow approved successfully ✅');
      },
      error: (err) => {
        console.error('Error approving:', err);
        alert('Failed to approve. Please check console for details.');
      }
    });
  }
}
  // ================= APPROVE =================
  // approve(id: number) {
  //   console.log('Approving borrow ID:', id); // Debug
  //   if (confirm('Are you sure you want to approve this borrow request?')) {
  //     this.borrowService.approveBorrow(id).subscribe({
  //       next: () => {
  //         this.loadBorrows();
  //         alert('Borrow approved successfully ✅');
  //       },
  //       error: (err) => {
  //         console.error('Error approving:', err);
  //         alert('Failed to approve. Please check console for details.');
  //       }
  //     });
  //   }
  // }

  // ================= REJECT =================
  reject(id: number) {
    console.log('Rejecting borrow ID:', id); // Debug
    if (confirm('Are you sure you want to reject this borrow request?')) {
      this.borrowService.rejectBorrow(id).subscribe({
        next: () => {
          this.loadBorrows();
          alert('Borrow rejected ❌');
        },
        error: (err) => {
          console.error('Error rejecting:', err);
          alert('Failed to reject. Please check console for details.');
        }
      });
    }
  }

  // ================= RETURN =================
  returnBook(id: number) {
    const borrow = this.borrows.find(b => b.id === id);
    console.log('Returning book:', borrow?.book?.title); // Debug
    if (confirm(`Are you sure you want to return "${borrow?.book?.title}"?`)) {
      this.borrowService.returnBook(id).subscribe({
        next: () => {
          this.loadBorrows();
          alert('Book returned successfully ✅');
        },
        error: (err) => {
          console.error('Error returning:', err);
          alert('Failed to return book. Please check console for details.');
        }
      });
    }
  }

  // ================= DELETE =================
  deleteBorrow(id: number) {
    const borrow = this.borrows.find(b => b.id === id);
    console.log('Deleting borrow record:', borrow?.book?.title); // Debug
    if (confirm(`Are you sure you want to delete borrow record for "${borrow?.book?.title}"? This action cannot be undone.`)) {
      this.borrowService.deleteBorrow(id).subscribe({
        next: () => {
          this.loadBorrows();
          alert('Borrow record deleted 🗑️');
        },
        error: (err) => {
          console.error('Error deleting:', err);
          alert('Failed to delete. Please check console for details.');
        }
      });
    }
  }

  // ================= SEARCH =================
  filteredBorrows() {
    if (!this.searchText) return this.borrows;

    const text = this.searchText.toLowerCase();

    return this.borrows.filter(b =>
      b.user?.userName?.toLowerCase().includes(text) ||
      b.user?.email?.toLowerCase().includes(text) ||
      b.book?.title?.toLowerCase().includes(text) ||
      b.requestStatus?.toLowerCase().includes(text) ||
      b.borrowStatus?.toLowerCase().includes(text)
    );
  }
}