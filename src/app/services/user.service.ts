import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ApiResponse } from '../models/api-response';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  // ✅ AUTH API
  private authUrl = 'http://localhost:8080/api/auth';

  // ✅ USERS API
  private usersUrl = 'http://localhost:8080/api/users';

  constructor(private http: HttpClient) {}

   // 👤 get logged-in user
  getMe(): Observable<any> {
    return this.http.get(`${this.usersUrl}/me`);
  }

  // 📷 upload profile image
  uploadProfileImage(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);

    return this.http.post(`${this.usersUrl}/profile-image`, formData);
  }

  // ================= AUTH =================

  signup(user: any) {
    return this.http.post(`${this.authUrl}/signup`, user);
  }

  login(user: any) {
    return this.http.post(`${this.authUrl}/login`, user);
  }

  // ================= USERS =================

  // GET ALL USERS
  getAllUsers(): Observable<any[]> {
    return this.http.get<any[]>(this.usersUrl);
  }

  // APPROVE USER
  // approveUser(id: number): Observable<any> {
  //   return this.http.put(`${this.usersUrl}/approve/${id}`, {});
  // }
logout() {
  return this.http.post(
    'http://localhost:8080/api/auth/logout',
    {},
    { withCredentials: true }
  );
}

getWalletBalance(): Observable<any> {
  return this.http.get(`${this.usersUrl}/wallet/balance`, {
    withCredentials: true
  });
}

rechargeWallet(amount: number): Observable<any> {
  return this.http.post(`${this.usersUrl}/wallet/recharge?amount=${amount}`, {}, {
    withCredentials: true
  });
}

}




