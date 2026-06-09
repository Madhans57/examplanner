import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.getToken()) return true;
  router.navigate(['/login']);
  return false;
};

export const roleGuard = (allowedRole: string): CanActivateFn => {
  return () => {
    const auth = inject(AuthService);
    const role = auth.getRole();
    if (role === allowedRole) return true;
    auth.navigateToDashboard();
    return false;
  };
};
