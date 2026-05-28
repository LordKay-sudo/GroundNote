import { Injectable, inject, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { ConnectivityService } from './connectivity.service';
import { GroundNoteApiService } from './groundnote-api.service';
import { OfflineStoreService } from './offline-store.service';
import type { NoteResponse } from '../models/note.models';

@Injectable({ providedIn: 'root' })
export class SyncService {
  private readonly api = inject(GroundNoteApiService);
  private readonly store = inject(OfflineStoreService);
  private readonly connectivity = inject(ConnectivityService);

  readonly syncing = signal(false);
  readonly lastSyncAt = signal<string | null>(null);
  readonly lastError = signal<string | null>(null);

  async syncOutbox(): Promise<NoteResponse[]> {
    if (!this.connectivity.isOnline()) {
      throw new Error('Device is offline');
    }

    const pending = (await this.store.listOutbox()).filter(
      (e) => e.syncState === 'PENDING' || e.syncState === 'FAILED'
    );
    if (pending.length === 0) {
      return [];
    }

    this.syncing.set(true);
    this.lastError.set(null);

    try {
      const result = await firstValueFrom(
        this.api.syncBatch({
          notes: pending.map((p) => ({
            clientId: p.clientId,
            rawText: p.rawText,
            locationLabel: p.locationLabel,
            latitude: p.latitude,
            longitude: p.longitude,
            mediaType: p.mediaType,
            capturedAt: p.capturedAt,
          })),
        })
      );

      for (const note of result.synced) {
        await this.store.markSynced(note.clientId);
      }
      for (const clientId of result.failedClientIds) {
        await this.store.markFailed(clientId, 'Server rejected batch item');
      }

      const allNotes = await firstValueFrom(this.api.listNotes());
      await this.store.cacheNotes(allNotes);
      this.lastSyncAt.set(new Date().toISOString());
      return allNotes;
    } catch (err) {
      const message = err instanceof Error ? err.message : 'Sync failed';
      this.lastError.set(message);
      throw err;
    } finally {
      this.syncing.set(false);
    }
  }

  async refreshFromServer(): Promise<NoteResponse[]> {
    if (!this.connectivity.isOnline()) {
      return this.store.cachedNotes();
    }
    const notes = await firstValueFrom(this.api.listNotes());
    await this.store.cacheNotes(notes);
    return notes;
  }
}
