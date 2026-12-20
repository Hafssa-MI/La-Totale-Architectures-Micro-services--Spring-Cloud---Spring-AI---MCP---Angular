import { Component, OnInit, inject } from '@angular/core';
import { DatePipe, DecimalPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit.service';
import { CreditRequest } from '../model/credit.model';

@Component({
  selector: 'app-advisor-requests',
  imports: [DatePipe, DecimalPipe, FormsModule],
  templateUrl: './advisor-requests.component.html'
})
export class AdvisorRequestsComponent implements OnInit {
  private creditService = inject(CreditService);

  requests: CreditRequest[] = [];
  statusFilter = '';
  from = '';
  to = '';
  error = '';
  message = '';
  /** Demande en cours de traitement + motif saisi */
  selected?: CreditRequest;
  reason = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.creditService.all(this.statusFilter, this.from, this.to).subscribe({
      next: r => { this.requests = r; this.error = ''; },
      error: () => (this.error = 'Chargement impossible (droits conseiller requis).')
    });
  }

  open(r: CreditRequest): void { this.selected = r; this.reason = ''; this.message = ''; }

  decide(decision: 'ACCEPTED' | 'REFUSED'): void {
    if (!this.selected || !this.reason.trim()) return;
    this.creditService.decide(this.selected.reference, decision, this.reason.trim()).subscribe({
      next: () => { this.message = `Demande ${this.selected!.reference} traitée.`; this.selected = undefined; this.load(); },
      error: e => (this.error = e.error?.error ?? 'La décision a échoué.')
    });
  }

  replay(r: CreditRequest): void {
    this.creditService.replayDecision(r.reference).subscribe({
      next: () => (this.message = `Événement de décision de ${r.reference} rejoué (même identifiant).`),
      error: () => (this.error = 'Rejeu impossible.')
    });
  }

  statusLabel(s: string): string {
    return s === 'PENDING' ? 'En attente' : s === 'ACCEPTED' ? 'Acceptée' : 'Refusée';
  }

  pill(s: string): string {
    return s === 'PENDING' ? 'pill-pending' : s === 'ACCEPTED' ? 'pill-accepted' : 'pill-refused';
  }
}
