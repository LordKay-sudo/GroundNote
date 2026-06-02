import { DatePipe } from '@angular/common';
import { Component, inject, OnDestroy, OnInit, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { GnIconComponent } from '../../shared/icons/gn-icon.component';
import { EmptyStateComponent } from '../../shared/empty-state/empty-state.component';
import { GroundNoteApiService } from '../../core/services/groundnote-api.service';
import { OfflineStoreService } from '../../core/services/offline-store.service';
import type { NoteResponse } from '../../core/models/note.models';

@Component({
  selector: 'gn-note-detail',
  standalone: true,
  imports: [RouterLink, DatePipe, GnIconComponent, EmptyStateComponent],
  templateUrl: './note-detail.component.html',
  styleUrl: './note-detail.component.scss',
})
export class NoteDetailComponent implements OnInit, OnDestroy {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(GroundNoteApiService);
  private readonly store = inject(OfflineStoreService);

  note = signal<NoteResponse | null>(null);
  loading = signal(true);

  private pollTimer?: ReturnType<typeof setInterval>;
  private noteId: string | null = null;

  async ngOnInit(): Promise<void> {
    this.noteId = this.route.snapshot.paramMap.get('id');
    if (!this.noteId) return;
    await this.loadNote();
    this.pollTimer = setInterval(() => {
      const n = this.note();
      if (n && (n.processingStatus === 'QUEUED' || n.processingStatus === 'PROCESSING')) {
        void this.loadNote(false);
      }
    }, 4000);
  }

  ngOnDestroy(): void {
    if (this.pollTimer) clearInterval(this.pollTimer);
  }

  private async loadNote(showLoading = true): Promise<void> {
    if (!this.noteId) return;
    if (showLoading) this.loading.set(true);
    try {
      const note = await firstValueFrom(this.api.getNote(this.noteId));
      this.note.set(note);
    } catch {
      const cached = await this.store.getCached(this.noteId);
      this.note.set(cached ?? null);
    } finally {
      if (showLoading) this.loading.set(false);
    }
  }

  isProcessing(): boolean {
    const status = this.note()?.processingStatus;
    return status === 'QUEUED' || status === 'PROCESSING';
  }

  categoryLabel(cat: string): string {
    return cat.charAt(0) + cat.slice(1).toLowerCase();
  }
}
