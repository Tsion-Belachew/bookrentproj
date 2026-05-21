import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BorrowService {

  private baseUrl = 'http://localhost:8080/api/borrow';

  constructor(private http: HttpClient) {}

  getAllBorrows(): Observable<any> {
    return this.http.get(`${this.baseUrl}`);
  }

  requestBorrow(bookId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/request/${bookId}`, {});
  }

  getMyBorrows(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/my`);
  }

  returnBook(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/return/${id}`, {});
  }

  approveBorrow(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/approve/${id}`, {});
  }

  rejectBorrow(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/reject/${id}`, {});
  }

  deleteBorrow(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/delete/${id}`);
  }
}