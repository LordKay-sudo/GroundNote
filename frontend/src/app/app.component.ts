import { Component, inject, OnInit, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs/operators';
import { GnIconComponent } from './shared/icons/gn-icon.component';
import { ConnectivityService } from './core/services/connectivity.service';
import { SyncService } from './core/services/sync.service';
import { OfflineStoreService } from './core/services/offline-store.service';
import { GroundNoteApiService } from './core/services/groundnote-api.service';
import { AuthService } from './core/services/auth.service';
import { firstValueFrom } from 'rxjs';

@Component({
  selector: 'gn-root',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive, GnIconComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent implements OnInit {
  protected readonly connectivity = inject(ConnectivityService);
  protected readonly sync = inject(SyncService);
  protected readonly auth = inject(AuthService);
  private readonly store = inject(OfflineStoreService);
  private readonly api = inject(GroundNoteApiService);
  private readonly router = inject(Router);

  pendingCount = signal(0);
  sidebarOpen = signal(false);
  pageTitle = signal('Dashboard');
  aiProvider = signal('demo');

  async ngOnInit(): Promise<void> {
    await this.refreshPending();
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(() => this.updateTitle());

    this.updateTitle();

    try {
      const health = await firstValueFrom(this.api.health());
      this.aiProvider.set(health.aiProvider);
    } catch {
      /* API offline */
    }

    if (this.connectivity.isOnline()) {
      try {
        await this.sync.syncOutbox();
        await this.refreshPending();
      } catch {
        /* ignore */
      }
    }
    window.addEventListener('online', () => void this.onBackOnline());
  }

  async runSync(): Promise<void> {
    await this.sync.syncOutbox();
    await this.refreshPending();
  }

  toggleSidebar(): void {
    this.sidebarOpen.update((v) => !v);
  }

  closeSidebar(): void {
    this.sidebarOpen.set(false);
  }

  private async onBackOnline(): Promise<void> {
    try {
      await this.sync.syncOutbox();
    } finally {
      await this.refreshPending();
    }
  }

  private async refreshPending(): Promise<void> {
    this.pendingCount.set(await this.store.pendingCount());
  }

  logout(): void {
    this.auth.logout();
  }

  private updateTitle(): void {
    const url = this.router.url;
    if (url.startsWith('/capture')) {
      this.pageTitle.set('New capture');
    } else if (url.includes('/notes/')) {
      this.pageTitle.set('Note detail');
    } else if (url.startsWith('/login')) {
      this.pageTitle.set('Sign in');
    } else {
      this.pageTitle.set('Field notes');
    }
    this.sidebarOpen.set(false);
  }
}
