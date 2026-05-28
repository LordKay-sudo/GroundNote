import { DecimalPipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { GnIconComponent } from '../../shared/icons/gn-icon.component';
import { ConnectivityService } from '../../core/services/connectivity.service';
import { GroundNoteApiService } from '../../core/services/groundnote-api.service';
import { OfflineStoreService } from '../../core/services/offline-store.service';
import type { StructuredPreview } from '../../core/models/note.models';

type CaptureMode = 'text' | 'image' | 'voice';

@Component({
  selector: 'gn-capture',
  standalone: true,
  imports: [FormsModule, DecimalPipe, GnIconComponent],
  templateUrl: './capture.component.html',
  styleUrl: './capture.component.scss',
})
export class CaptureComponent {
  private readonly api = inject(GroundNoteApiService);
  private readonly store = inject(OfflineStoreService);
  protected readonly connectivity = inject(ConnectivityService);
  private readonly router = inject(Router);

  mode = signal<CaptureMode>('text');
  rawText = '';
  locationLabel = '';
  latitude?: number;
  longitude?: number;
  imageFile?: File;
  imagePreviewUrl = signal<string | null>(null);
  dragOver = signal(false);
  audioBlob?: Blob;
  structuredPreview = signal<StructuredPreview | null>(null);
  busy = signal(false);
  message = signal<string | null>(null);
  recording = signal(false);

  private mediaRecorder?: MediaRecorder;
  private audioChunks: BlobPart[] = [];

  setMode(mode: CaptureMode): void {
    this.mode.set(mode);
    this.message.set(null);
  }

  async useLocation(): Promise<void> {
    if (!navigator.geolocation) {
      this.message.set('Geolocation not supported');
      return;
    }
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        this.latitude = pos.coords.latitude;
        this.longitude = pos.coords.longitude;
        if (!this.locationLabel) {
          this.locationLabel = `${pos.coords.latitude.toFixed(5)}, ${pos.coords.longitude.toFixed(5)}`;
        }
      },
      () => this.message.set('Could not read GPS')
    );
  }

  onImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];
    if (file) {
      this.setImageFile(file);
    }
  }

  onDragOver(event: DragEvent): void {
    event.preventDefault();
    this.dragOver.set(true);
  }

  onDragLeave(): void {
    this.dragOver.set(false);
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    this.dragOver.set(false);
    const file = event.dataTransfer?.files?.[0];
    if (file?.type.startsWith('image/')) {
      this.setImageFile(file);
      this.mode.set('image');
    }
  }

  private setImageFile(file: File): void {
    if (this.imagePreviewUrl()) {
      URL.revokeObjectURL(this.imagePreviewUrl()!);
    }
    this.imageFile = file;
    this.imagePreviewUrl.set(URL.createObjectURL(file));
  }

  async toggleRecording(): Promise<void> {
    if (this.recording()) {
      this.stopRecording();
      return;
    }
    if (!navigator.mediaDevices?.getUserMedia) {
      this.message.set('Microphone not available');
      return;
    }
    const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
    this.mediaRecorder = new MediaRecorder(stream);
    this.audioChunks = [];
    this.mediaRecorder.ondataavailable = (e) => this.audioChunks.push(e.data);
    this.mediaRecorder.onstop = () => {
      this.audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });
      stream.getTracks().forEach((t) => t.stop());
    };
    this.mediaRecorder.start();
    this.recording.set(true);
  }

  private stopRecording(): void {
    this.mediaRecorder?.stop();
    this.recording.set(false);
  }

  async runPreview(): Promise<void> {
    if (!this.rawText.trim()) {
      this.message.set('Enter note text to preview');
      return;
    }
    if (!this.connectivity.isOnline()) {
      this.message.set('Preview requires connection (or save offline)');
      return;
    }
    this.busy.set(true);
    try {
      const result = await firstValueFrom(
        this.api.previewStructure(this.rawText, this.locationLabel || undefined)
      );
      this.structuredPreview.set(result);
    } catch {
      this.message.set('Preview failed — is the API running?');
    } finally {
      this.busy.set(false);
    }
  }

  async save(): Promise<void> {
    const clientId = crypto.randomUUID();
    const capturedAt = new Date().toISOString();
    this.busy.set(true);
    this.message.set(null);

    try {
      if (this.connectivity.isOnline()) {
        await this.saveOnline(clientId, capturedAt);
        this.message.set('Saved and structured on server');
        await this.router.navigate(['/notes']);
        return;
      }
      await this.saveOffline(clientId, capturedAt);
      this.message.set('Saved locally — will sync when online');
      await this.router.navigate(['/notes']);
    } catch (err) {
      this.message.set(err instanceof Error ? err.message : 'Save failed');
    } finally {
      this.busy.set(false);
    }
  }

  private async saveOffline(clientId: string, capturedAt: string): Promise<void> {
    const text =
      this.rawText.trim() ||
      (this.mode() === 'voice' ? '[Voice note — pending transcription on sync]' : '[Image note]');

    await this.store.enqueue({
      clientId,
      rawText: text,
      locationLabel: this.locationLabel || undefined,
      latitude: this.latitude,
      longitude: this.longitude,
      mediaType: this.imageFile?.type ?? (this.audioBlob ? 'audio/webm' : undefined),
      capturedAt,
      syncState: 'PENDING',
      attempts: 0,
    });
  }

  private async saveOnline(clientId: string, capturedAt: string): Promise<void> {
    if (this.mode() === 'image' && this.imageFile) {
      const form = new FormData();
      form.append('clientId', clientId);
      form.append('image', this.imageFile);
      if (this.rawText) form.append('supplementalText', this.rawText);
      if (this.locationLabel) form.append('locationLabel', this.locationLabel);
      if (this.latitude != null) form.append('latitude', String(this.latitude));
      if (this.longitude != null) form.append('longitude', String(this.longitude));
      form.append('capturedAt', capturedAt);
      await firstValueFrom(this.api.captureImage(form));
      return;
    }

    if (this.mode() === 'voice' && this.audioBlob) {
      const form = new FormData();
      form.append('clientId', clientId);
      form.append('audio', this.audioBlob, 'note.webm');
      if (this.locationLabel) form.append('locationLabel', this.locationLabel);
      if (this.latitude != null) form.append('latitude', String(this.latitude));
      if (this.longitude != null) form.append('longitude', String(this.longitude));
      form.append('capturedAt', capturedAt);
      await firstValueFrom(this.api.captureAudio(form));
      return;
    }

    await firstValueFrom(
      this.api.createNote({
        clientId,
        rawText: this.rawText,
        locationLabel: this.locationLabel || undefined,
        latitude: this.latitude,
        longitude: this.longitude,
        capturedAt,
      })
    );
  }
}
