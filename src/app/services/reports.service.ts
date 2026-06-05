import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface BorrowReport {
  user: string;
  book: string;
  date: string;
  status: string;
}

@Injectable({
  providedIn: 'root'
})
export class ReportService {

  private baseUrl = 'http://localhost:8080/api/reports';

  constructor(private http: HttpClient) {}

  // =========================
  // 📡 GET ALL OR FILTERED
  // =========================
  getBorrowReports(from?: string, to?: string, status?: string): Observable<BorrowReport[]> {

    let params = new HttpParams();

    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    if (status) params = params.set('status', status);

    return this.http.get<BorrowReport[]>(`${this.baseUrl}/borrows`, { params });
  }
}