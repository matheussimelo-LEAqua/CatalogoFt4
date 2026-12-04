import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import {
  CriarPedidoRequest,
  ErroResponse,
  PedidoResponse,
} from '../../core/models/catalogo.models';
import { CestaService } from '../../core/services/cesta.service';
import { PedidoService } from '../../core/services/pedido.service';
import { ToastService } from '../../core/services/toast.service';
import {
  aplicarMascaraCnpj,
  aplicarMascaraWhatsapp,
  cnpjValidator,
  formatarMoeda,
  naoEmBrancoValidator,
  whatsappValidator,
} from '../../core/utils/formatters';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

interface AlertaErroPedido {
  tipo: 'danger' | 'warning';
  titulo: string;
  mensagem: string;
}

@Component({
  selector: 'ft4-finalizar-pedido-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink, ScrollRevealDirective],
  templateUrl: './finalizar-pedido-page.component.html',
  styleUrl: './finalizar-pedido-page.component.scss',
})
export class FinalizarPedidoPageComponent {
  readonly cestaService = inject(CestaService);
  private readonly pedidoService = inject(PedidoService);
  private readonly toastService = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly enviando = signal(false);
  readonly erroApi = signal<AlertaErroPedido | null>(null);
  readonly produtoConflitoId = signal<number | null>(null);
  readonly pedidoConfirmado = signal<PedidoResponse | null>(null);
  readonly resumoCopiado = signal(false);

  readonly formatarMoeda = formatarMoeda;
  readonly aplicarMascaraCnpj = aplicarMascaraCnpj;

  private copiaTimer: ReturnType<typeof setTimeout> | null = null;

  readonly pedidoForm = this.fb.nonNullable.group({
    nomeLoja: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(150)]],
    cnpj: ['', [Validators.required, cnpjValidator()]],
    nomeComprador: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(120)]],
    whatsapp: ['', [Validators.required, Validators.maxLength(20), whatsappValidator()]],
    observacoes: ['', [Validators.maxLength(500)]],
  });

  constructor() {
    this.destroyRef.onDestroy(() => {
      if (this.copiaTimer) {
        clearTimeout(this.copiaTimer);
      }
    });
  }

  aoDigitarCnpj(event: Event): void {
    const input = event.target as HTMLInputElement;
    const mascarado = aplicarMascaraCnpj(input.value);
    this.pedidoForm.controls.cnpj.setValue(mascarado, { emitEvent: false });
    input.value = mascarado;
  }

  aoDigitarWhatsapp(event: Event): void {
    const input = event.target as HTMLInputElement;
    const mascarado = aplicarMascaraWhatsapp(input.value);
    this.pedidoForm.controls.whatsapp.setValue(mascarado, { emitEvent: false });
    input.value = mascarado;
  }

  enviarPedido(): void {
    this.erroApi.set(null);
    this.produtoConflitoId.set(null);

    if (this.cestaService.estaVazia()) {
      this.erroApi.set({
        tipo: 'warning',
        titulo: 'Cesta vazia',
        mensagem: 'Adicione ao menos um produto do catálogo antes de gerar o pedido.',
      });
      return;
    }

    if (this.pedidoForm.invalid) {
      this.pedidoForm.markAllAsTouched();
      return;
    }

    const valores = this.pedidoForm.getRawValue();
    const observacoesLimpa = valores.observacoes.trim();

    const payload: CriarPedidoRequest = {
      nomeLoja: valores.nomeLoja.trim(),
      cnpj: valores.cnpj.trim(),
      nomeComprador: valores.nomeComprador.trim(),
      whatsapp: valores.whatsapp.trim(),
      observacoes: observacoesLimpa.length > 0 ? observacoesLimpa : null,
      itens: this.cestaService.paraItensPedidoRequest(),
    };

    this.enviando.set(true);

    this.pedidoService
      .criar(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (resposta) => {
          this.enviando.set(false);
          this.pedidoConfirmado.set(resposta);
          this.cestaService.limpar();
          this.toastService.success(
            'Pedido registrado',
            `Protocolo ${resposta.protocolo} gerado com sucesso.`
          );
          window.scrollTo({ top: 0, behavior: 'smooth' });
        },
        error: (err: HttpErrorResponse) => {
          this.enviando.set(false);
          this.tratarErroApi(err);
        },
      });
  }

  abrirWhatsappComPedido(): void {
    const pedido = this.pedidoConfirmado();
    if (!pedido) {
      return;
    }
    const url = `https://wa.me/${environment.whatsappFt4}?text=${encodeURIComponent(
      pedido.mensagemWhatsapp
    )}`;
    window.open(url, '_blank', 'noopener,noreferrer');
  }

  async copiarResumo(): Promise<void> {
    const pedido = this.pedidoConfirmado();
    if (!pedido) {
      return;
    }

    try {
      await navigator.clipboard.writeText(pedido.mensagemWhatsapp);
      this.marcarComoCopiado();
    } catch {
      const textarea = document.createElement('textarea');
      textarea.value = pedido.mensagemWhatsapp;
      textarea.style.position = 'fixed';
      textarea.style.opacity = '0';
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand('copy');
      document.body.removeChild(textarea);
      this.marcarComoCopiado();
    }
  }

  removerItemDaCesta(produtoId: number): void {
    this.cestaService.remover(produtoId);
    if (this.produtoConflitoId() === produtoId) {
      this.produtoConflitoId.set(null);
      this.erroApi.set(null);
    }
  }

  campoInvalido(nomeCampo: keyof typeof this.pedidoForm.controls): boolean {
    const control = this.pedidoForm.controls[nomeCampo];
    return control.touched && control.invalid;
  }

  private marcarComoCopiado(): void {
    this.resumoCopiado.set(true);
    this.toastService.info('Resumo copiado', 'Texto pronto para colar no WhatsApp ou e-mail.');
    if (this.copiaTimer) {
      clearTimeout(this.copiaTimer);
    }
    this.copiaTimer = setTimeout(() => {
      this.resumoCopiado.set(false);
    }, 2400);
  }

  private tratarErroApi(err: HttpErrorResponse): void {
    const erroBody = this.extrairErroResponse(err);
    const mensagemServidor = erroBody?.mensagem;

    if (err.status === 400) {
      this.erroApi.set({
        tipo: 'danger',
        titulo: 'Revise os dados informados',
        mensagem:
          mensagemServidor ||
          'Alguns dados do formulário estão inválidos. Verifique o CNPJ e os campos obrigatórios.',
      });
      return;
    }

    if (err.status === 409) {
      this.produtoConflitoId.set(this.extrairProdutoId(mensagemServidor));
      this.erroApi.set({
        tipo: 'warning',
        titulo: 'Item ou fábrica indisponível no momento',
        mensagem:
          mensagemServidor
            ? `${mensagemServidor}. Remova o item sinalizado ao lado para concluir o pedido.`
            : 'Um produto ou fábrica da sua cesta foi desativado recentemente. Ajuste sua cesta e tente novamente.',
      });
      return;
    }

    if (err.status === 404) {
      this.produtoConflitoId.set(this.extrairProdutoId(mensagemServidor));
      this.erroApi.set({
        tipo: 'warning',
        titulo: 'Item não encontrado no catálogo atual',
        mensagem:
          mensagemServidor
            ? `${mensagemServidor}. Remova o item ao lado para prosseguir.`
            : 'Algum produto da sua cesta não existe mais no catálogo atual.',
      });
      return;
    }

    this.erroApi.set({
      tipo: 'danger',
      titulo: 'Não foi possível enviar o pedido',
      mensagem:
        'Não conseguimos conectar ao servidor no momento. Verifique sua conexão e tente novamente.',
    });
  }

  private extrairErroResponse(err: HttpErrorResponse): ErroResponse | null {
    if (err.error && typeof err.error === 'object' && 'mensagem' in err.error) {
      return err.error as ErroResponse;
    }
    return null;
  }

  private extrairProdutoId(mensagem?: string): number | null {
    if (!mensagem) {
      return null;
    }
    const match = mensagem.match(/(\d+)\s*$/);
    return match ? Number.parseInt(match[1], 10) : null;
  }
}
