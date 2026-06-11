import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BookService } from '../services/book.service';
import { BorrowService } from '../services/borrow.service';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-user-books',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './user-books.component.html'
})
export class UserBooksComponent implements OnInit {

  books: any[] = [];
  userEmail: string = '';

  constructor(
    private bookService: BookService,
    private borrowService: BorrowService
  ) {}

  ngOnInit(): void {
    this.loadBooks();
  }

  loadBooks() {
    this.bookService.getBooks().subscribe({
      next: (data) => this.books = data,
      error: (err) => console.error(err)
    });
  }

//  borrowBook(book: any) {

// this.borrowService.requestBorrow(
//   book.id,
//   this.paymentMethod,
//   this.userEmail
// )    .subscribe({
//       next: () => {
//         alert('Borrow request sent (PENDING approval)');
//         this.loadBooks();

//       },
//       error: (err: any) => {
//         console.error(err);
//         alert('Failed to send request');
//       }
//     });
// }

selectedBook: any = null;
showPaymentModal = false;
paymentMethod = 'wallet';

openPaymentModal(book: any): void {
  this.selectedBook = book;
  this.showPaymentModal = true;
}

closePaymentModal(): void {
  this.showPaymentModal = false;
  this.selectedBook = null;
}

confirmPaymentAndBorrow(): void {
  if (!this.selectedBook) return;

  this.borrowService.requestBorrow(
    this.selectedBook.id,
    this.paymentMethod,
      this.userEmail
  ).subscribe({
    next: () => {
      alert('Borrow request sent (Pending Admin Approval)');
      this.closePaymentModal();
      this.loadBooks();
    },
    error: (err) => {
      console.error(err);
      alert('Failed to send request');
    }
  });
}
//   this.borrowService.payAndBorrow(this.selectedBook.id)
//     .subscribe({
//       next: () => {
//         alert('Payment successful. Borrow request submitted.');
//         this.closePaymentModal();
//         this.loadBooks();
//       },
//       error: (err) => {
//         console.error(err);
//         alert(err.error || 'Payment failed');
//       }
//     });
// }

//   // Call your existing borrow method

// }


}