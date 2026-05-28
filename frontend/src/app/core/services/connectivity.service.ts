import { Injectable, signal } from '@angular/core';
import { fromEvent, merge, of } from 'rxjs';
import { map, startWith } from 'rxjs/operators';
import { toSignal } from '@angular/core/rxjs-interop';

@Injectable({ providedIn: 'root' })
export class ConnectivityService {
  private readonly online$ = merge(
    of(navigator.onLine),
    fromEvent(window, 'online').pipe(map(() => true)),
    fromEvent(window, 'offline').pipe(map(() => false))
  ).pipe(startWith(navigator.onLine));

  readonly isOnline = toSignal(this.online$, { initialValue: navigator.onLine });
  readonly statusLabel = signal(navigator.onLine ? 'Online' : 'Offline');

  constructor() {
    this.online$.subscribe((online) => {
      this.statusLabel.set(online ? 'Online' : 'Offline');
    });
  }
}
