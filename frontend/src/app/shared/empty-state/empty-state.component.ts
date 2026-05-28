import { Component, input } from '@angular/core';
import { GnIconComponent, type GnIconName } from '../icons/gn-icon.component';

@Component({
  selector: 'gn-empty-state',
  standalone: true,
  imports: [GnIconComponent],
  template: `
    <div class="empty gn-card gn-animate-in">
      <div class="illus">
        <gn-icon [name]="icon()" [size]="32" />
      </div>
      <h2>{{ title() }}</h2>
      <p>{{ description() }}</p>
      <div class="actions">
        <ng-content />
      </div>
    </div>
  `,
  styleUrl: './empty-state.component.scss',
})
export class EmptyStateComponent {
  title = input.required<string>();
  description = input.required<string>();
  icon = input<GnIconName>('notes');
}
