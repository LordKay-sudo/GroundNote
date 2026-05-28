import { Component, input } from '@angular/core';
import { GnIconComponent, type GnIconName } from '../icons/gn-icon.component';

@Component({
  selector: 'gn-stat-card',
  standalone: true,
  imports: [GnIconComponent],
  template: `
    <article class="stat gn-card gn-animate-in" [style.animation-delay]="delay()">
      <div class="icon-wrap" [class]="tone()">
        <gn-icon [name]="icon()" [size]="20" />
      </div>
      <div class="body">
        <span class="label">{{ label() }}</span>
        <strong class="value">{{ value() }}</strong>
        @if (hint()) {
          <span class="hint">{{ hint() }}</span>
        }
      </div>
    </article>
  `,
  styleUrl: './stat-card.component.scss',
})
export class StatCardComponent {
  label = input.required<string>();
  value = input.required<string | number>();
  hint = input<string>();
  icon = input.required<GnIconName>();
  tone = input<'blue' | 'amber' | 'green' | 'slate'>('slate');
  delay = input('0ms');
}
