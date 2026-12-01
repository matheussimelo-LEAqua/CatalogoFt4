import { Component, EventEmitter, HostListener, Input, Output } from '@angular/core';
import { ProdutoResponse } from '../../../core/models/catalogo.models';
import { formatarMoeda } from '../../../core/utils/formatters';

@Component({
  selector: 'ft4-especificacoes-modal',
  standalone: true,
  templateUrl: './especificacoes-modal.component.html',
  styleUrl: './especificacoes-modal.component.scss',
})
export class EspecificacoesModalComponent {
  @Input() produto: ProdutoResponse | null = null;

  @Output() readonly fechar = new EventEmitter<void>();
  @Output() readonly adicionar = new EventEmitter<ProdutoResponse>();

  readonly formatarMoeda = formatarMoeda;

  @HostListener('document:keydown.escape')
  aoPressionarEscape(): void {
    if (this.produto) {
      this.fechar.emit();
    }
  }
}
