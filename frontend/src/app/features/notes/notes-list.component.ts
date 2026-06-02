import { DatePipe } from '@angular/common';
import { Component, computed, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { GnIconComponent } from '../../shared/icons/gn-icon.component';
import { StatCardComponent } from '../../shared/stat-card/stat-card.component';
import { EmptyStateComponent } from '../../shared/empty-state/empty-state.component';
import { ConnectivityService } from '../../core/services/connectivity.service';
import { OfflineStoreService } from '../../core/services/offline-store.service';
import { SyncService } from '../../core/services/sync.service';
import type { NoteResponse, OutboxEntry, ProcessingStatus } from '../../core/models/note.models';

@Component({
  selector: 'gn-notes-list',
  standalone: true,
  imports: [RouterLink, DatePipe, GnIconComponent, StatCardComponent, EmptyStateComponent],
  templateUrl: './notes-list.component.html',
  styleUrl: './notes-list.component.scss',
})
export class NotesListComponent implements OnInit, OnDestroy {
  private readonly sync = inject(SyncService);
  private readonly store = inject(OfflineStoreService);
  protected readonly connectivity = inject(ConnectivityService);

  notes = signal<NoteResponse[]>([]);
  outbox = signal<OutboxEntry[]>([]);
  loading = signal(true);
  error = signal<string | null>(null);
  filter = signal<'all' | 'urgent' | 'pending'>('all');

  totalCount = computed(() => this.notes().length);
  urgentCount = computed(
    () => this.notes().filter((n) => n.priority === 'URGENT' || n.priority === 'HIGH').length
  );
  pendingCount = computed(() => this.outbox().length);
  processingCount = computed(
    () => this.notes().filter((n) => this.isProcessing(n)).length
  );

  private pollTimer?: ReturnType<typeof setInterval>;

  filteredNotes = computed(() => {
    const list = this.notes();
    const f = this.filter();
    if (f === 'urgent') {
      return list.filter((n) => n.priority === 'URGENT' || n.priority === 'HIGH');
    }
    if (f === 'pending') {
      return list.filter((n) => n.syncState === 'PENDING' || n.syncState === 'FAILED');
    }
    return list;
  });

  async ngOnInit(): Promise<void> {
    await this.reload();
    this.pollTimer = setInterval(() => {
      if (this.processingCount() > 0 && !this.loading()) {
        void this.reload();
      }
    }, 4000);
  }

  ngOnDestroy(): void {
    if (this.pollTimer) clearInterval(this.pollTimer);
  }

  async reload(): Promise<void> {
    this.loading.set(true);
    this.error.set(null);
    try {
      const outbox = await this.store.listOutbox();
      this.outbox.set(outbox.filter((o) => o.syncState !== 'SYNCED'));
      const notes = await this.sync.refreshFromServer();
      this.notes.set(notes);
    } catch {
      const cached = await this.store.cachedNotes();
      this.notes.set(cached);
      this.error.set('Unable to reach server — showing cached records');
    } finally {
      this.loading.set(false);
    }
  }

  setFilter(value: 'all' | 'urgent' | 'pending'): void {
    this.filter.set(value);
  }

  priorityClass(priority: string): string {
    return `priority-${priority.toLowerCase()}`;
  }

  categoryLabel(cat: string): string {
    return cat.charAt(0) + cat.slice(1).toLowerCase();
  }

  isProcessing(note: NoteResponse): boolean {
    return note.processingStatus === 'QUEUED' || note.processingStatus === 'PROCESSING';
  }

  processingBadgeClass(status?: ProcessingStatus): string {
    if (!status || status === 'COMPLETED') return 'gn-badge-neutral';
    return `gn-badge-${status.toLowerCase()}`;
  }
}
