import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Book } from '../models/book';

@Injectable({
  providedIn: 'root'
})
export class BookService {

  private apiUrl = 'http://localhost:8080/api/books';
  private options = { withCredentials: true };

  constructor(private http: HttpClient) {}

  getBooks(): Observable<Book[]> {
    return this.http.get<Book[]>(this.apiUrl, this.options);
  }

  getBookById(id: number): Observable<Book> {
    return this.http.get<Book>(`${this.apiUrl}/${id}`, this.options);
  }

  addBook(payload: any): Observable<Book> {
    return this.http.post<Book>(this.apiUrl, payload, this.options);
  }

  updateBook(id: number, payload: any): Observable<Book> {
    return this.http.put<Book>(`${this.apiUrl}/${id}`, payload, this.options);
  }

  deleteBook(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`, this.options);
  }

  submitBook(book: Book): Observable<Book> {
    return this.http.post<Book>('/api/books', book);  // ✅ CORRECT
}
}
// @Injectable({
//   providedIn: 'root'
// })
// export class BookService {

//   // 🔥 IMPORTANT: CHANGE THIS IF YOUR BACKEND PATH IS DIFFERENT
//   private apiUrl = 'http://localhost:8080/api/books';

//   constructor(private http: HttpClient) {}

//   // GET ALL BOOKS
//   getBooks(): Observable<Book[]> {
//     return this.http.get<Book[]>(this.apiUrl);
//   }

//   // GET ONE BOOK
//   getBookById(id: number): Observable<Book> {
//     return this.http.get<Book>(`${this.apiUrl}/${id}`);
//   }

//   // ADD BOOK
//   addBook(book: Book): Observable<Book> {
//     return this.http.post<Book>(this.apiUrl, book);
//   }

//   // UPDATE BOOK
//   updateBook(id: number, book: Book): Observable<Book> {
//     return this.http.put<Book>(`${this.apiUrl}/${id}`, book);
//   }

//   // DELETE BOOK
//   deleteBook(id: number): Observable<void> {
//     return this.http.delete<void>(`${this.apiUrl}/${id}`);
//   }

// //   payAndBorrow(bookId: number) {
// //   return this.http.post(
// //     `${this.apiUrl}/pay-and-borrow/${bookId}`,
// //     {}
// //   );
// // }

// // requestBorrow(bookId: number, method: string): Observable<any> {
// //   return this.http.post(
// //     `${this.apiUrl}/request/${bookId}?method=${method}`,
// //     {}
// //   );
// }
