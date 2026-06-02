export type NoteCategory =
  | 'GENERAL'
  | 'INSPECTION'
  | 'INCIDENT'
  | 'MAINTENANCE'
  | 'OBSERVATION';

export type NotePriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'URGENT';

export type SyncState = 'PENDING' | 'SYNCED' | 'FAILED';

export type ProcessingStatus = 'QUEUED' | 'PROCESSING' | 'COMPLETED' | 'FAILED';

export interface NoteResponse {
  id: string;
  clientId: string;
  title: string;
  rawText: string;
  summary: string;
  category: NoteCategory;
  priority: NotePriority;
  actionItems: string[];
  locationLabel?: string;
  latitude?: number;
  longitude?: number;
  mediaUrl?: string;
  mediaType?: string;
  syncState: SyncState;
  processingStatus?: ProcessingStatus;
  processingError?: string;
  aiStructured: boolean;
  capturedAt: string;
  createdAt: string;
  updatedAt: string;
}

export interface StructuredPreview {
  title: string;
  summary: string;
  category: NoteCategory;
  priority: NotePriority;
  actionItems: string[];
  locationLabel?: string;
}

export interface OutboxEntry {
  clientId: string;
  rawText: string;
  locationLabel?: string;
  latitude?: number;
  longitude?: number;
  mediaType?: string;
  capturedAt: string;
  syncState: SyncState;
  lastError?: string;
  attempts: number;
}

export interface SystemHealth {
  status: string;
  version: string;
  aiProvider: string;
  transcriptionAvailable: boolean;
}
