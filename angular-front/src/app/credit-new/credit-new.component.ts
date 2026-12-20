import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DecimalPipe } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CreditService } from '../services/credit.service';
import { CreditRequest } from '../model/credit.model';

@Component({
  selector: 'app-credit-new',
  imports: [FormsModule, DecimalPipe, RouterLink],
  templateUrl: './credit-new.component.html'
})
export class CreditNewComponent {
  private creditService = inject(CreditService);

  amount: number | null = null;
  durationMonths: number | null = null;
  step: 'form' | 'confirm' | 'done' = 'form';
  touched = false;
  sending = false;
  created?: CreditRequest;
  error = '';

  get amountError(): string {
    if (this.amount === null) return 'Indiquez le montant souhaité.';
    if (this.amount < 1000) return 'Le montant minimum est de 1 000 MAD.';
    if (this.amount > 5000000) return 'Le montant maximum est de 5 000 000 MAD.';
    return '';
  }

  get durationError(): string {
    if (this.durationMonths === null) return 'Indiquez la durée souhaitée.';
    if (!Number.isInteger(this.durationMonths)) return 'La durée doit être un nombre entier de mois.';
    if (this.durationMonths < 6) return 'La durée minimum est de 6 mois.';
    if (this.durationMonths > 360) return 'La durée maximum est de 360 mois.';
    return '';
  }

  get valid(): boolean { return !this.amountError && !this.durationError; }

  /** Remboursement mensuel indicatif, hors intérêts et frais. */
  get monthly(): number { return this.valid ? this.amount! / this.durationMonths! : 0; }

  get stepIndex(): number { return this.step === 'form' ? 1 : this.step === 'confirm' ? 2 : 3; }

  review(): void {
    this.touched = true;
    if (this.valid) { this.error = ''; this.step = 'confirm'; }
  }

  back(): void { this.step = 'form'; }

  confirm(): void {
    this.sending = true;
    this.creditService.submit(this.amount!, this.durationMonths!).subscribe({
      next: r => { this.created = r; this.step = 'done'; this.sending = false; },
      error: e => {
        this.error = e.error?.error ?? 'Le dépôt a échoué. Réessayez dans un instant.';
        this.step = 'form';
        this.sending = false;
      }
    });
  }

  reset(): void {
    this.amount = null; this.durationMonths = null; this.touched = false; this.created = undefined;
    this.step = 'form';
  }
}
