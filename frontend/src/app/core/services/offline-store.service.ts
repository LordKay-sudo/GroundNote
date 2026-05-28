import { Injectable } from '@angular/core';
import { offlineDb } from '../db/offline-db';
import type { NoteResponse, OutboxEntry } from '../models/note.models';

@Injectable({ providedIn: 'root' })
export class OfflineStoreService {
  async enqueue(entry: OutboxEntry): Promise<void> {
    await offlineDb.outbox.put(entry);
  }

  async listOutbox(): Promise<OutboxEntry[]> {
    return offlineDb.outbox.orderBy('capturedAt').reverse().toArray();
  }

  async pendingCount(): Promise<number> {
    return offlineDb.outbox.where('syncState').equals('PENDING').count();
  }

  async markSynced(clientId: string): Promise<void> {
    await offlineDb.outbox.update(clientId, { syncState: 'SYNCED', lastError: undefined });
  }

  async markFailed(clientId: string, error: string): Promise<void> {
    const existing = await offlineDb.outbox.get(clientId);
    await offlineDb.outbox.put({
      ...existing!,
      syncState: 'FAILED',
      lastError: error,
      attempts: (existing?.attempts ?? 0) + 1,
    });
  }

  async cacheNotes(notes: NoteResponse[]): Promise<void> {
    await offlineDb.notesCache.clear();
    await offlineDb.notesCache.bulkPut(notes);
  }

  async cachedNotes(): Promise<NoteResponse[]> {
    return offlineDb.notesCache.orderBy('capturedAt').reverse().toArray();
  }

  async getCached(id: string): Promise<NoteResponse | undefined> {
    return offlineDb.notesCache.get(id);
  }
}
