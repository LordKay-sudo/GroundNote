import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'notes' },
  {
    path: 'login',
    loadComponent: () =>
      import('./features/login/login.component').then((m) => m.LoginComponent),
  },
  {
    path: 'capture',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/capture/capture.component').then((m) => m.CaptureComponent),
  },
  {
    path: 'notes',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/notes/notes-list.component').then((m) => m.NotesListComponent),
  },
  {
    path: 'notes/:id',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/notes/note-detail.component').then((m) => m.NoteDetailComponent),
  },
  { path: '**', redirectTo: 'notes' },
];
