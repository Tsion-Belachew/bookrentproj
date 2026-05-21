import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { BookService } from '../services/book.service';
import { BorrowService } from '../services/borrow.service';

@Component({
  selector: 'app-user-books',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './user-books.component.html'
})
export class UserBooksComponent implements OnInit {

  books: any[] = [];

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

 borrowBook(book: any) {

  // const email = localStorage.getItem('email');

  // if (!email) {
  //   alert('User not logged in');
  //   return;
  // }

  this.borrowService.requestBorrow(book.id)
    .subscribe({
      next: () => {
        alert('Borrow request sent (PENDING approval)');
      },
      error: (err: any) => {
        console.error(err);
        alert('Failed to send request');
      }
    });
}
}