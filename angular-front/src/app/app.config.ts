import { ApplicationConfig, inject, provideAppInitializer, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';

import { routes } from './app.routes';
import {provideHttpClient, withInterceptors} from '@angular/common/http';
import { provideMarkdown } from 'ngx-markdown';
import {loadingInterceptorInterceptor} from './interceptors/loading-interceptor.interceptor';
import {authInterceptor} from './interceptors/auth.interceptor';
import {AuthService} from './services/auth.service';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    // Connexion Keycloak (OIDC) avant le démarrage de l'application
    provideAppInitializer(() => inject(AuthService).init()),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authInterceptor, loadingInterceptorInterceptor])),
    provideMarkdown()
  ]
};
