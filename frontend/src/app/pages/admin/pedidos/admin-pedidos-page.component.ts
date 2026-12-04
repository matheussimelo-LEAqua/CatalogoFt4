import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { ErroResponse, PedidoResponse } from '../../../core/models/catalogo.models';
import { AdminApiService } from '../../../core/services/admin-api.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  aplicarMascaraCnpj,
  aplicarMascaraWhatsapp,
  formatarDataHora,
  formatarMoeda,
  somenteDigitos,
} from '../../../core/utils/formatters';

type ModoBuscaPedido = 'protocolo' | 'cnpj';

@Component({
  selector: 'ft4-admin-pedidos-page',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './admin-pedidos-page.component.html',
  styleUrl: './admin-pedidos-page.component.scss',
})
export class AdminPedidosPageComponent implements OnInit {
  private readonly adminApi = inject(AdminApiService);
  private readonly toastService = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly formatarMoeda = formatarMoeda;
  readonly formatarDataHora = formatarDataHora;
  readonly aplicarMascaraCnpj = aplicarMascaraCnpj;
  readonly aplicarMascaraWhatsapp = aplicarMascaraWhatsapp;

  readonly modo = signal<ModoBuscaPedido>('protocolo');
  readonly protocoloInput = signal('');
  readonly cnpjInput = signal('');

  readonly buscando = signal(false);
  readonly erroBusca = signal<string | null>(null);
  readonly buscaRealizada = signal(false);

  readonly resultados = signal<PedidoResponse[]>([]);
  readonly pedidoSelecionado = signal<PedidoResponse | null>(null);
  readonly copiadoProtocolo = signal<string | null>(null);

  ngOnInit(): void {
    const protocoloQuery = this.route.snapshot.queryParamMap.get('protocolo');
    if (protocoloQuery) {
      this.modo.set('protocolo');
      this.protocoloInput.set(protocoloQuery.toUpperCase());
      this.buscarPorProtocolo();
    }
  }

  trocarModo(novoModo: ModoBuscaPedido): void {
    this.modo.set(novoModo);
    this.erroBusca.set(null);
    this.buscaRealizada.set(false);
  }

  aoDigitarCnpj(valor: string): void {
    this.cnpjInput.set(aplicarMascaraCnpj(valor));
  }

  buscarPorProtocolo(): void {
    const protocolo = this.protocoloInput().trim().toUpperCase();
    this.erroBusca.set(null);

    if (!protocolo) {
      this.erroBusca.set('Informe um protocolo válido (ex.: FT4-2026-A3F91C).');
      return;
    }

    this.buscando.set(true);
    this.buscaRealizada.set(true);
    this.resultados.set([]);
    this.pedidoSelecionado.set(null);

    this.adminApi
      .buscarPedidoPorProtocolo(protocolo)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (pedido) => {
          this.buscando.set(false);
          this.resultados.set([pedido]);
          this.pedidoSelecionado.set(pedido);
        },
        error: (err: HttpErrorResponse) => {
          this.buscando.set(false);
          if (err.status === 404) {
            this.erroBusca.set(`Nenhum pedido encontrado para o protocolo ${protocolo}.`);
          } else {
            this.erroBusca.set(this.extrairMensagemErro(err, 'Erro ao consultar protocolo.'));
          }
        },
      });
  }

  buscarPorCnpj(): void {
    const digitos = somenteDigitos(this.cnpjInput());
    this.erroBusca.set(null);

    if (digitos.length !== 14) {
      this.erroBusca.set('Informe um CNPJ completo com 14 dígitos numéricos.');
      return;
    }

    this.buscando.set(true);
    this.buscaRealizada.set(true);
    this.resultados.set([]);
    this.pedidoSelecionado.set(null);

    this.adminApi
      .listarPedidosPorCnpj(digitos)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => {
          this.buscando.set(false);
          this.resultados.set(lista);
          this.pedidoSelecionado.set(lista[0] ?? null);
        },
        error: (err: HttpErrorResponse) => {
          this.buscando.set(false);
          this.erroBusca.set(this.extrairMensagemErro(err, 'Erro ao consultar histórico por CNPJ.'));
        },
      });
  }

  selecionarPedido(pedido: PedidoResponse): void {
    this.pedidoSelecionado.set(pedido);
  }

  contarTotalPecas(pedido: PedidoResponse): number {
    return pedido.gruposPorFabrica.reduce(
      (acc, grupo) => acc + grupo.itens.reduce((sub, item) => sub + item.quantidade, 0),
      0
    );
  }

  calcularTotalEstimado(pedido: PedidoResponse): number | null {
    let soma = 0;
    let temAlgumPreco = false;
    for (const grupo of pedido.gruposPorFabrica) {
      for (const item of grupo.itens) {
        if (item.precoUnitario !== null) {
          temAlgumPreco = true;
          soma += item.precoUnitario * item.quantidade;
        }
      }
    }
    return temAlgumPreco ? soma : null;
  }

  linkWhatsappLojista(whatsapp: string): string {
    const digitos = somenteDigitos(whatsapp);
    const comDdi = digitos.startsWith('55') ? digitos : `55${digitos}`;
    return `https://wa.me/${comDdi}`;
  }

  async copiarResumo(pedido: PedidoResponse): Promise<void> {
    try {
      await navigator.clipboard.writeText(pedido.mensagemWhatsapp);
    } catch {
      const textarea = document.createElement('textarea');
      textarea.value = pedido.mensagemWhatsapp;
      textarea.style.position = 'fixed';
      textarea.style.opacity = '0';
      document.body.appendChild(textarea);
      textarea.select();
      document.execCommand('copy');
      document.body.removeChild(textarea);
    }

    this.copiadoProtocolo.set(pedido.protocolo);
    this.toastService.success('Resumo copiado', `Mensagem do pedido ${pedido.protocolo} copiada.`);
    setTimeout(() => {
      if (this.copiadoProtocolo() === pedido.protocolo) {
        this.copiadoProtocolo.set(null);
      }
    }, 2200);
  }

  private extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
    const body = err.error as Partial<ErroResponse> | null;
    if (body && typeof body === 'object' && typeof body.mensagem === 'string' && body.mensagem) {
      return body.mensagem;
    }
    return fallback;
  }
}
