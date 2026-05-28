import Dexie, { type Table } from 'dexie';
import type { NoteResponse, OutboxEntry } from '../models/note.models';

export class OfflineDb extends Dexie {
  outbox!: Table<OutboxEntry, string>;
  notesCache!: Table<NoteResponse, string>;

  constructor() {
    super('groundnote');
    this.version(1).stores({
      outbox: 'clientId, syncState, capturedAt',
      notesCache: 'id, clientId, capturedAt',
    });
  }
}

export const offlineDb = new OfflineDb();
