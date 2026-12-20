import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CreditService } from '../services/credit.service';
import { Stats } from '../model/credit.model';

@Component({
  selector: 'app-advisor-dashboard',
  imports: [FormsModule],
  templateUrl: './advisor-dashboard.component.html'
})
export class AdvisorDashboardComponent implements OnInit {
  private creditService = inject(CreditService);

  stats?: Stats;
  from = '';
  to = '';
  error = '';

  ngOnInit(): void { this.load(); }

  load(): void {
    this.creditService.stats(this.from, this.to).subscribe({
      next: s => { this.stats = s; this.error = ''; },
      error: () => (this.error = 'Accès refusé ou service indisponible.')
    });
  }

  get total(): number {
    return this.stats ? this.stats.pending + this.stats.accepted + this.stats.refused : 0;
  }

  pct(n: number): number { return this.total ? (n * 100) / this.total : 0; }

  reset(): void { this.from = ''; this.to = ''; this.load(); }

  /** Délai moyen lisible (s, min, h, j). */
  delay(seconds: number | null | undefined): string {
    if (seconds === null || seconds === undefined) return '—';
    if (seconds < 60) return `${Math.round(seconds)} s`;
    if (seconds < 3600) return `${(seconds / 60).toFixed(1)} min`;
    if (seconds < 86400) return `${(seconds / 3600).toFixed(1)} h`;
    return `${(seconds / 86400).toFixed(1)} j`;
  }
}
