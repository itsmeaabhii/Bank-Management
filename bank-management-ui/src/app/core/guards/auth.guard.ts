import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

/**
 * Usage in routes:
 *   canActivate: [authGuard]               – any logged-in user
 *   canActivate: [roleGuard('employee')]   – only employee role
 */
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (auth.isLoggedIn()) return true;
  router.navigate(['/auth/login']);
  return false;
};

export const roleGuard = (requiredRole: string): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isLoggedIn()) { router.navigate(['/auth/login']); return false; }
  if (auth.getRole() === requiredRole) return true;
  // Redirect to appropriate dashboard if wrong role
  router.navigate(['/dashboard']);
  return false;
};
