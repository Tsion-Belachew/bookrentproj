import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AdminService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // USERS
 getUsers() {
  return this.http.get('/api/users');
}

  // BORROWS
  getBorrows(): Observable<any> {
    return this.http.get(`${this.baseUrl}/borrow`);
  }

  // BORROW STATS (NEW)
  getBorrowStats(): Observable<any> {
    return this.http.get(`${this.baseUrl}/borrow/stats`);
  }

  getRecentActivities(): Observable<any[]> {
  return this.http.get<any[]>(
    `${this.baseUrl}/admin/activities/recent`
  );
}
// ================= NEW SUPER ADMIN METHODS =================
  
  // Get system admins count
  getSystemAdmins(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/users/admins`);
  }

  // Get total revenue
  getTotalRevenue(): Observable<any> {
    return this.http.get<any>(`${this.baseUrl}/revenue/total`);
  }

  // Get branches
  getBranches(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/branches`);
  }
}