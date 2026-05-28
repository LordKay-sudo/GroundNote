import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { GnIconComponent } from '../../shared/icons/gn-icon.component';

@Component({
  selector: 'gn-login',
  standalone: true,
  imports: [FormsModule, GnIconComponent],
  templateUrl: './login.component.html',
  styleUrl: './login.component.scss',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  email = '';
  password = '';
  error = signal<string | null>(null);
  busy = signal(false);
  showPassword = signal(false);

  async submit(): Promise<void> {
    this.error.set(null);
    if (!this.email || !this.password) {
      this.error.set('Please enter your email and password.');
      return;
    }
    this.busy.set(true);
    // Simulate network delay for realism
    await new Promise((r) => setTimeout(r, 600));
    const ok = this.auth.login(this.email, this.password);
    this.busy.set(false);
    if (ok) {
      void this.router.navigate(['/notes']);
    } else {
      this.error.set('Invalid email or password.');
    }
  }

  togglePassword(): void {
    this.showPassword.update((v) => !v);
  }
}
