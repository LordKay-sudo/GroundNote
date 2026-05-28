import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import type {
  NoteResponse,
  StructuredPreview,
  SystemHealth,
} from '../models/note.models';

export interface CreateNotePayload {
  clientId: string;
  rawText: string;
  locationLabel?: string;
  latitude?: number;
  longitude?: number;
  mediaType?: string;
  capturedAt?: string;
}

export interface SyncBatchPayload {
  notes: CreateNotePayload[];
}

export interface SyncBatchResult {
  synced: NoteResponse[];
  failedClientIds: string[];
}

@Injectable({ providedIn: 'root' })
export class GroundNoteApiService {
  private readonly http = inject(HttpClient);
  private readonly base = environment.apiBaseUrl;

  health(): Observable<SystemHealth> {
    return this.http.get<SystemHealth>(`${this.base}/system/health`);
  }

  listNotes(): Observable<NoteResponse[]> {
    return this.http.get<NoteResponse[]>(`${this.base}/notes`);
  }

  getNote(id: string): Observable<NoteResponse> {
    return this.http.get<NoteResponse>(`${this.base}/notes/${id}`);
  }

  createNote(payload: CreateNotePayload): Observable<NoteResponse> {
    return this.http.post<NoteResponse>(`${this.base}/notes`, payload);
  }

  previewStructure(rawText: string, locationLabel?: string): Observable<StructuredPreview> {
    return this.http.post<StructuredPreview>(`${this.base}/ai/structure`, {
      rawText,
      locationLabel,
    });
  }

  syncBatch(payload: SyncBatchPayload): Observable<SyncBatchResult> {
    return this.http.post<SyncBatchResult>(`${this.base}/sync/batch`, payload);
  }

  captureImage(form: FormData): Observable<NoteResponse> {
    return this.http.post<NoteResponse>(`${this.base}/ai/capture/image`, form);
  }

  captureAudio(form: FormData): Observable<NoteResponse> {
    return this.http.post<NoteResponse>(`${this.base}/ai/capture/audio`, form);
  }
}
