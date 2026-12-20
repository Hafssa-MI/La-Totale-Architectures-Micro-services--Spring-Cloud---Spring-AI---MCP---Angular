import { Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CreditService } from '../services/credit.service';
import { AppNotification, CreditRequest, LinkCode } from '../model/credit.model';

@Component({
  selector: 'app-credit-mine',
  imports: [DatePipe, DecimalPipe, RouterLink],
  templateUrl: './credit-mine.component.html'
})
export class CreditMineComponent implements OnInit {
  private creditService = inject(CreditService);

  requests: CreditRequest[] = [];
  notifications: AppNotification[] = [];
  linkCode?: LinkCode;
  copied = false;
  error = '';

  ngOnInit(): void { this.refresh(); }

  get unread(): number { return this.notifications.filter(n => !n.read).length; }

  refresh(): void {
    this.creditService.mine().subscribe({
      next: r => { this.requests = r; this.error = ''; },
      error: () => (this.error = 'Impossible de charger vos demandes. Vérifiez que credit-service est démarré.')
    });
    this.creditService.myNotifications().subscribe({
      next: n => (this.notifications = n),
      error: () => (this.notifications = [])
    });
  }

  markRead(n: AppNotification): void {
    this.creditService.markRead(n.id).subscribe(() => (n.read = true));
  }

  generateCode(): void {
    this.copied = false;
    this.creditService.newLinkCode().subscribe(c => (this.linkCode = c));
  }

  copy(): void {
    if (!this.linkCode) return;
    navigator.clipboard?.writeText('/link ' + this.linkCode.code).then(() => (this.copied = true));
  }

  statusLabel(s: string): string {
    return s === 'PENDING' ? 'En attente' : s === 'ACCEPTED' ? 'Acceptée' : 'Refusée';
  }

  pill(s: string): string {
    return s === 'PENDING' ? 'pill-pending' : s === 'ACCEPTED' ? 'pill-accepted' : 'pill-refused';
  }
}
