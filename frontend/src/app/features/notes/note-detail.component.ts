import { DatePipe } from '@angular/common';
import { Component, inject, OnInit, signal } from '@angular/core';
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
export class NoteDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(GroundNoteApiService);
  private readonly store = inject(OfflineStoreService);

  note = signal<NoteResponse | null>(null);
  loading = signal(true);

  async ngOnInit(): Promise<void> {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) return;

    try {
      const note = await firstValueFrom(this.api.getNote(id));
      this.note.set(note);
    } catch {
      const cached = await this.store.getCached(id);
      this.note.set(cached ?? null);
    } finally {
      this.loading.set(false);
    }
  }

  categoryLabel(cat: string): string {
    return cat.charAt(0) + cat.slice(1).toLowerCase();
  }
}
