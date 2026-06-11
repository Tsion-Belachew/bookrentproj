import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class BorrowService {

  private baseUrl = 'http://localhost:8080/api/borrow';
  
  // Standard options for all requests
  private options = { withCredentials: true };

  constructor(private http: HttpClient) {}

  getAllBorrows(): Observable<any> {
    return this.http.get(`${this.baseUrl}`, this.options);
  }

  requestBorrow(bookId: number, method: string, email: string): Observable<any> {
    return this.http.post(
      `${this.baseUrl}/request/${bookId}?method=${method}&email=${email}`,
      {},
      this.options  // Add options here
    );
  }

  getMyBorrows(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/my`, this.options);
  }

  returnBook(id: number): Observable<any> {
    return this.http.put(`${this.baseUrl}/return/${id}`, {}, this.options);
  }

  approveBorrow(id: number, method: string = 'cash'): Observable<any> {
    console.log('the borrrw approalllllllllllllllllllll');
    return this.http.put(`${this.baseUrl}/approve/${id}?method=${method}`, {});
  }


  rejectBorrow(id: number): Observable<any> {
    console.log("the borrrw rejectttttttttttttttttttttt")
    return this.http.put(`${this.baseUrl}/reject/${id}`, {}, this.options);
  }

  deleteBorrow(id: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/delete/${id}`, this.options);
  }
}

// @Injectable({
//   providedIn: 'root'
// })
// export class BorrowService {

//   private baseUrl = 'http://localhost:8080/api/borrow';

//   constructor(private http: HttpClient) {}

//   getAllBorrows(): Observable<any> {
//     return this.http.get(`${this.baseUrl}`);
//   }

//  requestBorrow(bookId: number, method: string, email: string): Observable<any> {
//   return this.http.post(
//     `${this.baseUrl}/request/${bookId}?method=${method}&email=${email}`,
//     {}
//   );
// }

//   getMyBorrows(): Observable<any[]> {
//     return this.http.get<any[]>(`${this.baseUrl}/my`);
//   }

//   returnBook(id: number): Observable<any> {
//     return this.http.put(`${this.baseUrl}/return/${id}`, {});
//   }

//   approveBorrow(id: number): Observable<any> {
//     return this.http.put(`${this.baseUrl}/approve/${id}`, {});
//   }

//   rejectBorrow(id: number): Observable<any> {
//     return this.http.put(`${this.baseUrl}/reject/${id}`, {});
//   }

//   deleteBorrow(id: number): Observable<any> {
//     return this.http.delete(`${this.baseUrl}/delete/${id}`);
//   }
//   // payAndBorrow(bookId: number): Observable<any> {
//   //   return this.http.post(`${this.baseUrl}/pay-and-borrow/${bookId}`, {});
//   // }


  
// }