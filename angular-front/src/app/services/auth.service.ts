import { Injectable } from '@angular/core';
import Keycloak from 'keycloak-js';
import { KEYCLOAK_CONFIG } from '../config';

/** Connexion OpenID Connect (Authorization Code + PKCE) via Keycloak. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = new Keycloak(KEYCLOAK_CONFIG);

  async init(): Promise<void> {
    await this.keycloak.init({
      onLoad: 'login-required',
      pkceMethod: 'S256',
      checkLoginIframe: false
    });
  }

  /** Renouvelle le jeton s'il expire dans moins de 30 s, puis le retourne. */
  async getToken(): Promise<string | undefined> {
    try {
      await this.keycloak.updateToken(30);
    } catch {
      await this.keycloak.login();
    }
    return this.keycloak.token;
  }

  get username(): string {
    return (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? '';
  }

  get fullName(): string {
    return (this.keycloak.tokenParsed?.['name'] as string) ?? this.username;
  }

  get firstName(): string {
    return (this.keycloak.tokenParsed?.['given_name'] as string) ?? this.username;
  }

  get initials(): string {
    const parts = this.fullName.split(' ').filter(p => p);
    return ((parts[0]?.[0] ?? '') + (parts[1]?.[0] ?? '')).toUpperCase() || '?';
  }

  get roleLabel(): string {
    return this.hasRole('ADVISOR') ? 'Conseiller' : this.hasRole('CLIENT') ? 'Client' : '';
  }

  hasRole(role: 'CLIENT' | 'ADVISOR'): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  logout(): void {
    this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
