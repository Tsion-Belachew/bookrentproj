import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { BorrowService } from '../services/borrow.service';
import { BookService } from '../services/book.service';

@Component({
  selector: 'app-books',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './books.html',
  styleUrls: ['./books.css']
})
export class BooksComponent implements OnInit {

  books: any[] = [];
  message: string = '';
  book = {
    id: null,
    title: '',
    author: '',
    quantity: 0,
    isbn: '',
    category: '',
    edition: '',
    yearPublished: 0,
  status: 'AVAILABLE',
  price: 0
  };

private api = 'http://localhost:8080/api/books';

  constructor(
    private http: HttpClient,
    private borrowService: BorrowService,
    private bookService: BookService
  ) {}

  ngOnInit() {
    this.loadBooks();
  }

 loadBooks() {
  this.http.get<any[]>(this.api).subscribe({
    next: (data) => {
      console.log("BOOKS FROM BACKEND:", data);
      this.books = data;
    },
    error: (err) => {
      console.error("LOAD BOOKS ERROR:", err);
    }
  });
}

  // saveBook() {
  //   if (this.book.id) {
  //     this.http.put(this.api + '/' + this.book.id, this.book)
  //       .subscribe(() => {
  //         this.loadBooks();
  //         this.resetForm();
  //       });
  //   } else {
  //     this.http.post(this.api, this.book)
  //       .subscribe(() => {
  //         this.loadBooks();
  //         this.resetForm();
  //       });
  //   }
  // }

  saveBook() {
  if (this.book.id) {
    // ✅ UPDATE
    this.bookService.updateBook(this.book.id, this.book).subscribe({
      next: () => {
        this.message = "✅ Book updated successfully!";
        this.loadBooks();     // refresh table
        this.resetForm();     // clear form
      },
      error: (err) => {
        console.error(err);
        this.message = "❌ Failed to update book!";
      }
    });
  } else {
    // ✅ ADD
    this.bookService.addBook(this.book).subscribe({
      next: () => {
        this.message = "✅ Book added successfully!";
        this.loadBooks();     // refresh table
        this.resetForm();     // clear form
      },
      error: (err) => {
        console.error(err);
        this.message = "❌ Failed to add book!";
      }
    });
  }
}

  editBook(b: any) {
    this.book = { ...b };
  }

  
  deleteBook(id: number) {
    this.http.delete(this.api + '/' + id)
      .subscribe(() => this.loadBooks());
  }

  
  resetForm() {
    this.book = {
      id: null,
      title: '',
      author: '',
      quantity: 0,
      isbn: '',
      category: '',
      edition: '',
      yearPublished: 0,
      status: 'AVAILABLE',
      price: 0
    };
  }

  // 📚 NEW: BORROW BOOK FUNCTION
  
 borrowBook(book: any) {

  const email = localStorage.getItem('email');

  if (!email) {
    alert('User not logged in');
    return;
  }

  this.borrowService.requestBorrow(book.id)
    .subscribe({
      next: () => {
        alert('Borrow request sent (PENDING approval)');
        this.loadBooks();
      },
      error: (err: any) => {
        console.error(err);
        alert('Failed to send borrow request');
      }
    });
}
}