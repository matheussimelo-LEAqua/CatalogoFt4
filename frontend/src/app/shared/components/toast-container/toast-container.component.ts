import { Component, inject } from '@angular/core';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'ft4-toast-container',
  standalone: true,
  template: `
    @if (toastService.toasts().length > 0) {
      <div class="toast-stack" aria-live="polite" aria-atomic="true">
        @for (toast of toastService.toasts(); track toast.id) {
          <div class="toast-item" [class]="'toast-item toast-' + toast.type" role="status">
            <span class="toast-indicator" aria-hidden="true"></span>
            <div class="toast-body">
              <strong class="toast-title">{{ toast.title }}</strong>
              @if (toast.description) {
                <p class="toast-desc">{{ toast.description }}</p>
              }
            </div>
            <button
              type="button"
              class="toast-close"
              (click)="toastService.dismiss(toast.id)"
              aria-label="Fechar notificação"
            >
              ×
            </button>
          </div>
        }
      </div>
    }
  `,
  styles: [
    `
      .toast-stack {
        position: fixed;
        right: 24px;
        bottom: 24px;
        z-index: 200;
        display: flex;
        flex-direction: column;
        gap: 10px;
        max-width: 380px;
        width: calc(100vw - 32px);
        pointer-events: none;
      }

      .toast-item {
        pointer-events: auto;
        display: flex;
        align-items: flex-start;
        gap: 12px;
        padding: 14px 16px;
        background-color: var(--ink-primary);
        color: #FFFFFF;
        border: 1px solid rgba(255, 255, 255, 0.14);
        border-radius: 12px;
        animation: toast-in 0.28s var(--ease-editorial);
      }

      .toast-indicator {
        width: 8px;
        height: 8px;
        border-radius: 50%;
        margin-top: 6px;
        flex-shrink: 0;
        background-color: var(--brand-orange);
      }

      .toast-success .toast-indicator {
        background-color: #22C55E;
      }

      .toast-error .toast-indicator {
        background-color: #EF4444;
      }

      .toast-body {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 2px;
        min-width: 0;
      }

      .toast-title {
        font-size: 0.85rem;
        font-weight: 700;
        letter-spacing: 0.02em;
      }

      .toast-desc {
        font-size: 0.8rem;
        color: #CBD0D6;
        line-height: 1.4;
      }

      .toast-close {
        background: transparent;
        border: none;
        color: #A1A7AF;
        font-size: 1.2rem;
        line-height: 1;
        cursor: pointer;
        padding: 2px 4px;

        &:hover {
          color: #FFFFFF;
        }
      }

      @keyframes toast-in {
        from {
          opacity: 0;
          transform: translateY(12px);
        }
        to {
          opacity: 1;
          transform: translateY(0);
        }
      }

      @media (prefers-reduced-motion: reduce) {
        .toast-item {
          animation: none;
        }
      }
    `,
  ],
})
export class ToastContainerComponent {
  readonly toastService = inject(ToastService);
}
