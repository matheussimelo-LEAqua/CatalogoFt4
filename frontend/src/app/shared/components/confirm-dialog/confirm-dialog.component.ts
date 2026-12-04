import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';

@Component({
  selector: 'ft4-confirm-dialog',
  standalone: true,
  template: `
    @if (aberto) {
      <div class="confirm-backdrop" (click)="cancelar.emit()"></div>
      <div
        class="confirm-modal"
        role="dialog"
        aria-modal="true"
        [attr.aria-label]="titulo"
      >
        <div class="confirm-header">
          <span class="eyebrow"><span class="eyebrow-dot"></span> Confirmação</span>
          <h3>{{ titulo }}</h3>
        </div>
        <p class="confirm-message">{{ mensagem }}</p>
        <div class="confirm-actions">
          <button type="button" class="btn btn-ghost btn-sm" [disabled]="carregando" (click)="cancelar.emit()">
            Cancelar
          </button>
          <button
            type="button"
            class="btn btn-sm"
            [class.btn-danger-solid]="perigoso"
            [class.btn-primary]="!perigoso"
            [disabled]="carregando"
            (click)="confirmar.emit()"
          >
            {{ carregando ? 'Processando...' : textoConfirmar }}
          </button>
        </div>
      </div>
    }
  `,
  styles: [
    `
      .confirm-backdrop {
        position: fixed;
        inset: 0;
        background-color: rgba(18, 18, 18, 0.56);
        backdrop-filter: blur(4px);
        z-index: 160;
      }

      .confirm-modal {
        position: fixed;
        top: 50%;
        left: 50%;
        transform: translate(-50%, -50%);
        width: min(460px, calc(100vw - 32px));
        background-color: var(--bg-surface);
        border: 1px solid var(--border-hairline);
        border-radius: 16px;
        padding: 28px;
        z-index: 161;
        display: flex;
        flex-direction: column;
        gap: 18px;
      }

      .confirm-header {
        display: flex;
        flex-direction: column;
        gap: 8px;

        h3 {
          font-size: 1.65rem;
        }
      }

      .confirm-message {
        color: var(--ink-secondary);
        font-size: 0.94rem;
        line-height: 1.55;
      }

      .confirm-actions {
        display: flex;
        justify-content: flex-end;
        gap: 10px;
        padding-top: 8px;
        border-top: 1px solid var(--border-hairline);
      }

      .btn-danger-solid {
        background-color: var(--status-error);
        color: #FFFFFF;
        border-color: var(--status-error);

        &:hover:not(:disabled) {
          background-color: #B91C1C;
          border-color: #B91C1C;
        }
      }
    `,
  ],
})
export class ConfirmDialogComponent {
  @Input() aberto = false;
  @Input() titulo = 'Confirmar ação';
  @Input() mensagem = '';
  @Input() textoConfirmar = 'Confirmar';
  @Input() perigoso = false;
  @Input() carregando = false;

  @Output() readonly confirmar = new EventEmitter<void>();
  @Output() readonly cancelar = new EventEmitter<void>();

  @HostListener('document:keydown.escape')
  aoPressionarEscape(): void {
    if (this.aberto && !this.carregando) {
      this.cancelar.emit();
    }
  }
}
