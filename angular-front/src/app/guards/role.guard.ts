import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/** Garde de navigation (confort UX) : les droits réels sont appliqués côté serveur. */
export const roleGuard = (role: 'CLIENT' | 'ADVISOR'): CanActivateFn => () => {
  const auth = inject(AuthService);
  return auth.hasRole(role) ? true : inject(Router).parseUrl('/');
};
