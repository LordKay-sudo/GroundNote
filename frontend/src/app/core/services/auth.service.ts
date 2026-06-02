import { HttpClient } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { environment } from '../../../environments/environment';

export type AppRole = 'INSPECTOR' | 'SUPERVISOR' | 'ADMIN';

export interface AuthUser {
  id: string;
  email: string;
  name: string;
  role: AppRole;
  roleLabel: string;
  initials: string;
}

interface AuthSession {
  accessToken: string;
  user: AuthUser;
}

interface LoginResponse {
  accessToken: string;
  tokenType: string;
  userId: string;
  email: string;
  fullName: string;
  role: AppRole;
  initials: string;
}

const STORAGE_KEY = 'gn_auth_session';

const ROLE_LABELS: Record<AppRole, string> = {
  INSPECTOR: 'Inspector',
  SUPERVISOR: 'Supervisor',
  ADMIN: 'Administrator',
};

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);

  private readonly session = signal<AuthSession | null>(this.loadFromStorage());
  readonly user = computed(() => this.session()?.user ?? null);

  accessToken(): string | null {
    return this.session()?.accessToken ?? null;
  }

  isAuthenticated(): boolean {
    return this.session() !== null;
  }

  hasRole(...roles: AppRole[]): boolean {
    const role = this.session()?.user.role;
    return role != null && roles.includes(role);
  }

  async login(email: string, password: string): Promise<void> {
    const response = await firstValueFrom(
      this.http.post<LoginResponse>(`${environment.apiBaseUrl}/auth/login`, {
        email: email.trim(),
        password,
      })
    );
    const user: AuthUser = {
      id: response.userId,
      email: response.email,
      name: response.fullName,
      role: response.role,
      roleLabel: ROLE_LABELS[response.role] ?? response.role,
      initials: response.initials,
    };
    const next: AuthSession = { accessToken: response.accessToken, user };
    this.session.set(next);
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(next));
  }

  logout(): void {
    this.session.set(null);
    sessionStorage.removeItem(STORAGE_KEY);
    void this.router.navigate(['/login']);
  }

  private loadFromStorage(): AuthSession | null {
    try {
      const raw = sessionStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      const parsed = JSON.parse(raw) as AuthSession;
      if (!parsed.accessToken || !parsed.user?.email) return null;
      return parsed;
    } catch {
      return null;
    }
  }
}
