import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { BorrowService } from '../services/borrow.service';

@Component({
  selector: 'app-my-borrows',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './my-borrows.component.html'
})
export class MyBorrowsComponent implements OnInit {

  borrows: any[] = [];
  searchText: string = '';

  constructor(private borrowService: BorrowService) {}

  ngOnInit(): void {
    this.loadMyBorrows();
  }

  // ================= LOAD USER BORROWS =================
loadMyBorrows() {
  this.borrowService.getMyBorrows().subscribe({
    next: (data) => {
      console.log("📦 BORROWS FROM BACKEND:", data);
      this.borrows = data;
    },
    error: (err) => {
      console.error(err);
      this.borrows = [];
    }
  });
}


  // ================= RETURN BOOK =================
  returnBook(id: number) {
    this.borrowService.returnBook(id).subscribe({
      next: () => this.loadMyBorrows(),
      error: (err) => console.error(err)
    });
  }


  // ================= CANCEL REQUEST =================
  cancelRequest(id: number) {
    this.borrowService.deleteBorrow(id).subscribe({
      next: () => {
        alert('Request cancelled');
        this.loadMyBorrows();
      },
      error: (err) => console.error(err)
    });
  }

  // ================= SEARCH =================
  filteredBorrows() {
    if (!this.searchText) return this.borrows;

    const text = this.searchText.toLowerCase();

    return this.borrows.filter(b =>
      b.book?.title?.toLowerCase().includes(text) ||
      b.requestStatus?.toLowerCase().includes(text) ||
      b.borrowStatus?.toLowerCase().includes(text)
    );
  }
}