import { inject, Injectable, signal } from '@angular/core';
import { Router } from '@angular/router';

export interface AuthUser {
  name: string;
  role: string;
  initials: string;
}

const STORAGE_KEY = 'gn_auth';

const DEMO_USERS: Record<string, { password: string; user: AuthUser }> = {
  'admin@groundnote.dev': {
    password: 'demo1234',
    user: { name: 'Alex Morgan', role: 'Field Engineer', initials: 'AM' },
  },
  'inspector@groundnote.dev': {
    password: 'demo1234',
    user: { name: 'Jordan Lee', role: 'Site Inspector', initials: 'JL' },
  },
};

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly router = inject(Router);

  private readonly _user = signal<AuthUser | null>(this.loadFromStorage());
  readonly user = this._user.asReadonly();

  isAuthenticated(): boolean {
    return this._user() !== null;
  }

  login(email: string, password: string): boolean {
    const entry = DEMO_USERS[email.toLowerCase().trim()];
    if (!entry || entry.password !== password) return false;
    this._user.set(entry.user);
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(entry.user));
    return true;
  }

  logout(): void {
    this._user.set(null);
    sessionStorage.removeItem(STORAGE_KEY);
    void this.router.navigate(['/login']);
  }

  private loadFromStorage(): AuthUser | null {
    try {
      const raw = sessionStorage.getItem(STORAGE_KEY);
      return raw ? (JSON.parse(raw) as AuthUser) : null;
    } catch {
      return null;
    }
  }
}
