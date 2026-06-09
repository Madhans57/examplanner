import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs/operators';
import { ApiResponse, LoginRequest, LoginResponse, Role } from './models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  private readonly TOKEN_KEY = 'ep_token';
  private readonly ROLE_KEY  = 'ep_role';
  private readonly USER_KEY  = 'ep_user';

  currentRole = signal<Role | null>(this.getRole());
  isLoggedIn  = signal<boolean>(!!this.getToken());

  login(req: LoginRequest) {
    return this.http.post<ApiResponse<LoginResponse>>('/api/auth/login', req).pipe(
      tap(res => {
        if (res.success && res.data) {
          const { token, user } = res.data;
          localStorage.setItem(this.TOKEN_KEY, token);
          localStorage.setItem(this.ROLE_KEY,  user.role);
          localStorage.setItem(this.USER_KEY,  user.username);
          this.currentRole.set(user.role as Role);
          this.isLoggedIn.set(true);
        }
      })
    );
  }

  logout() {
    localStorage.removeItem(this.TOKEN_KEY);
    localStorage.removeItem(this.ROLE_KEY);
    localStorage.removeItem(this.USER_KEY);
    this.currentRole.set(null);
    this.isLoggedIn.set(false);
    this.router.navigate(['/login']);
  }

  getToken(): string | null { return localStorage.getItem(this.TOKEN_KEY); }
  getRole():  Role   | null { return localStorage.getItem(this.ROLE_KEY) as Role | null; }
  getUsername(): string     { return localStorage.getItem(this.USER_KEY) ?? 'User'; }

  navigateToDashboard() {
    const role = this.getRole();
    if (role === 'ROLE_ADMIN')       this.router.navigate(['/admin']);
    else if (role === 'ROLE_STUDENT') this.router.navigate(['/student']);
    else if (role === 'ROLE_INVIGILATOR') this.router.navigate(['/invigilator']);
    else this.router.navigate(['/login']);
  }
}
