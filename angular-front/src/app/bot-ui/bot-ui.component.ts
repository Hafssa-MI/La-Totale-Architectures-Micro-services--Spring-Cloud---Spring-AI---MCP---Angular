import {Component, inject} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpDownloadProgressEvent, HttpEventType} from '@angular/common/http';
import {catchError, map, Observable, of} from 'rxjs';
import {AsyncPipe} from '@angular/common';
import { MarkdownComponent } from 'ngx-markdown';
import {LoadingService} from '../services/loading.service';


@Component({
  selector: 'app-bot-ui',
  imports: [
    FormsModule,
    AsyncPipe,
    MarkdownComponent
  ],
  templateUrl: './bot-ui.component.html',
  styleUrl: './bot-ui.component.css'
})
export class BotUiComponent {
  query = '';
  lastQuery = '';
  http= inject(HttpClient);
  response$! : Observable<any>
  public loadingService= inject(LoadingService);

  suggestions = [
    'Liste tous les clients',
    'Quels sont les comptes bancaires ?',
    'Donne-moi le compte du client 1'
  ];

  ask(q: string) {
    this.query = q;
    this.askAgentStream();
  }

  askAgent() {
    this.response$=this.http
      .get("http://localhost:9999/EBANK-BOT/chat?query="+this.query,{responseType:'text'})
  }

  askAgentStream() {
    const q = this.query.trim();
    if (!q) return;
    this.lastQuery = q;
    this.query = '';
    this.response$ = this.http
      .get(
        'http://localhost:9999/EBANK-BOT/chatStream?query='
        + encodeURIComponent(q),
        {
          responseType: 'text',
          observe: 'events',
          reportProgress: true
        }
      )
      .pipe(
        map(event => {
          switch (event.type) {
            case HttpEventType.Sent:
              return { type: 'sent', content: '' };

            case HttpEventType.DownloadProgress:
              return {
                type: 'Response',
                content: (event as HttpDownloadProgressEvent).partialText ?? ''
              };

            case HttpEventType.Response:
              return {
                type: 'Response',
                content: event.body ?? ''
              };

            default:
              return { type: 'other', content: '' };
          }
        }),
        catchError(() => of({ type: 'error', content: '' }))
      );
  }

}
