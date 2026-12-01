import { Component, DestroyRef, EventEmitter, Input, Output, inject, signal } from '@angular/core';
import { ProdutoResponse } from '../../../core/models/catalogo.models';
import { formatarMoeda } from '../../../core/utils/formatters';

@Component({
  selector: 'ft4-produto-card',
  standalone: true,
  templateUrl: './produto-card.component.html',
  styleUrl: './produto-card.component.scss',
})
export class ProdutoCardComponent {
  private readonly destroyRef = inject(DestroyRef);

  @Input({ required: true }) produto!: ProdutoResponse;

  @Output() readonly adicionar = new EventEmitter<{
    produto: ProdutoResponse;
    quantidade: number;
  }>();
  @Output() readonly verEspecificacoes = new EventEmitter<ProdutoResponse>();

  readonly quantidade = signal(1);
  readonly imagemFalhou = signal(false);
  readonly adicionadoRecentemente = signal(false);

  readonly formatarMoeda = formatarMoeda;

  private feedbackTimer: ReturnType<typeof setTimeout> | null = null;

  constructor() {
    this.destroyRef.onDestroy(() => {
      if (this.feedbackTimer) {
        clearTimeout(this.feedbackTimer);
      }
    });
  }

  diminuir(): void {
    this.quantidade.update((atual) => Math.max(1, atual - 1));
  }

  aumentar(): void {
    this.quantidade.update((atual) => atual + 1);
  }

  aoDigitarQuantidade(event: Event): void {
    const input = event.target as HTMLInputElement;
    const valor = Number.parseInt(input.value, 10);
    if (!Number.isNaN(valor) && valor >= 1) {
      this.quantidade.set(valor);
    }
  }

  aoNormalizarQuantidade(event: Event): void {
    const input = event.target as HTMLInputElement;
    const valor = Number.parseInt(input.value, 10);
    if (Number.isNaN(valor) || valor < 1) {
      this.quantidade.set(1);
      input.value = '1';
      return;
    }
    this.quantidade.set(valor);
    input.value = String(valor);
  }

  aoFalharImagem(): void {
    this.imagemFalhou.set(true);
  }

  aoAdicionar(): void {
    this.adicionar.emit({
      produto: this.produto,
      quantidade: this.quantidade(),
    });

    this.adicionadoRecentemente.set(true);
    if (this.feedbackTimer) {
      clearTimeout(this.feedbackTimer);
    }
    this.feedbackTimer = setTimeout(() => {
      this.adicionadoRecentemente.set(false);
    }, 1200);
  }

  abrirEspecificacoes(): void {
    this.verEspecificacoes.emit(this.produto);
  }
}
