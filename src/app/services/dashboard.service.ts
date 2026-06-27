import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class DashboardService {

  private baseUrl = 'http://localhost:8080/api/dashboard/superadmin';

  constructor(private http: HttpClient) {}

  getTotalDeposits(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/total-deposits`);
  }

  getTotalWithdrawals(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/total-withdrawals`);
  }

  getNetBalance(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/net-balance`);
  }

  getStatements(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/statements`);
  }

  getTotalUsers(): Observable<number> {
    return this.http.get<number>(`${this.baseUrl}/users/total`, {
      withCredentials: true
    });
  }
// Get total branches
getTotalBranches(): Observable<number> {
  return this.http.get<number>(`${this.baseUrl}/branches/total`, {
    withCredentials: true
  });
}

// Get audit logs
getAuditLogs(): Observable<any[]> {
  return this.http.get<any[]>(`${this.baseUrl}/audit-logs`, {
    withCredentials: true
  });
}

// Save system settings
saveSettings(settings: any): Observable<any> {
  return this.http.post(`${this.baseUrl}/settings`, settings, {
    withCredentials: true
  });
}

// Update user authority (authority)
updateUserAuthority(userId: number, newAuthority: string): Observable<any> {
  return this.http.put(`${this.baseUrl}/users/${userId}/authority`, { authority: newAuthority }, {
    withCredentials: true
  });
}



}


