import { Injectable, Signal, inject, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, map, tap } from 'rxjs';
import { DashboardSummary, DocumentSummary, Page } from './models';

const API_BASE = (window as any).__DOCFLOW_API__ ?? 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly latestDocumentsSignal = signal<DocumentSummary[]>([]);

  latestDocuments(): Signal<DocumentSummary[]> {
    return this.latestDocumentsSignal.asReadonly();
  }

  fetchSummary(): Observable<DashboardSummary> {
    return this.http.get<DashboardSummary>(`${API_BASE}/dashboard/summary`);
  }

  fetchDocuments(): Observable<DocumentSummary[]> {
    return this.http.get<Page<DocumentSummary>>(`${API_BASE}/documents?size=5&page=0`).pipe(
      map(page => page.content ?? []),
      tap(docs => this.latestDocumentsSignal.set(docs))
    );
  }

  uploadDocument(payload: FormData): Observable<void> {
    const headers = new HttpHeaders({});
    return this.http.post<void>(`${API_BASE}/documents`, payload, { headers });
  }
}
