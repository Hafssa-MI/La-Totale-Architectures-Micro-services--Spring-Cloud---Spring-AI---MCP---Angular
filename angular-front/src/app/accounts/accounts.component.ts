import {Component, inject} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {AsyncPipe, DatePipe, DecimalPipe} from '@angular/common';
import {catchError, map, Observable, of} from 'rxjs';
import {Account, AccountListState, RequestStatus} from '../model/account.model';
import {LoadingService} from '../services/loading.service';

@Component({
  selector: 'app-accounts',
  imports: [AsyncPipe, DecimalPipe, DatePipe],
  templateUrl: './accounts.component.html',
  styleUrl: './accounts.component.css'
})
export class AccountsComponent {
  private http = inject(HttpClient);
  public loadService=inject(LoadingService);
  accounts$:Observable<AccountListState> = this.http.get<Account[]>
  ('http://localhost:9999/EBANK-SERVICE/accounts').pipe(
    map(resp=>{
      return {accounts: resp, status:RequestStatus.SUCCESS}
    }),
    catchError((err,caught) => {
      return of({status:RequestStatus.ERROR, errorMessage:err.statusText || 'Service indisponible'})
    })
  );

  protected readonly RequestStatus = RequestStatus;

  typeLabel(t?: string): string {
    return t === 'SAVING-ACCOUNT' ? 'Épargne' : t === 'CURRENT-ACCOUNT' ? 'Courant' : (t ?? '');
  }
}
