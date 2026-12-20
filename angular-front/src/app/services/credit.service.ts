import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_BASE } from '../config';
import { AppNotification, CreditRequest, LinkCode, Stats } from '../model/credit.model';

@Injectable({ providedIn: 'root' })
export class CreditService {
  private http = inject(HttpClient);
  private credits = `${API_BASE}/CREDIT-SERVICE/credits`;
  private notifs = `${API_BASE}/NOTIFICATION-SERVICE/notifications`;

  // --- client ---
  submit(amount: number, durationMonths: number): Observable<CreditRequest> {
    return this.http.post<CreditRequest>(this.credits, { amount, durationMonths });
  }
  mine(): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(`${this.credits}/mine`);
  }
  newLinkCode(): Observable<LinkCode> {
    return this.http.post<LinkCode>(`${this.credits}/telegram/link-code`, {});
  }
  myNotifications(): Observable<AppNotification[]> {
    return this.http.get<AppNotification[]>(`${this.notifs}/mine`);
  }
  markRead(id: number): Observable<AppNotification> {
    return this.http.put<AppNotification>(`${this.notifs}/${id}/read`, {});
  }

  // --- conseiller ---
  all(status?: string, from?: string, to?: string): Observable<CreditRequest[]> {
    return this.http.get<CreditRequest[]>(this.credits, { params: this.params(from, to, status) });
  }
  stats(from?: string, to?: string): Observable<Stats> {
    return this.http.get<Stats>(`${this.credits}/stats`, { params: this.params(from, to) });
  }
  decide(reference: string, decision: 'ACCEPTED' | 'REFUSED', reason: string): Observable<CreditRequest> {
    return this.http.put<CreditRequest>(`${this.credits}/${reference}/decision`, { decision, reason });
  }
  replayDecision(reference: string): Observable<void> {
    return this.http.post<void>(`${this.credits}/${reference}/events/decision/replay`, {});
  }

  private params(from?: string, to?: string, status?: string): HttpParams {
    let p = new HttpParams();
    if (from) p = p.set('from', new Date(from + 'T00:00:00').toISOString());
    if (to) p = p.set('to', new Date(to + 'T23:59:59').toISOString());
    if (status) p = p.set('status', status);
    return p;
  }
}
