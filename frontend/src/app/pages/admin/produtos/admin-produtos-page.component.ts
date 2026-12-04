import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { forkJoin } from 'rxjs';
import {
  CriarProdutoRequest,
  ErroResponse,
  FabricaResponse,
  ProdutoResponse,
} from '../../../core/models/catalogo.models';
import { AdminApiService } from '../../../core/services/admin-api.service';
import { ToastService } from '../../../core/services/toast.service';
import { formatarMoeda, naoEmBrancoValidator } from '../../../core/utils/formatters';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

type FiltroStatusProduto = 'todos' | 'ativos' | 'inativos';

@Component({
  selector: 'ft4-admin-produtos-page',
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, ConfirmDialogComponent],
  templateUrl: './admin-produtos-page.component.html',
  styleUrl: './admin-produtos-page.component.scss',
})
export class AdminProdutosPageComponent implements OnInit {
  private readonly adminApi = inject(AdminApiService);
  private readonly toastService = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly formatarMoeda = formatarMoeda;

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly produtos = signal<ProdutoResponse[]>([]);
  readonly carregando = signal(true);
  readonly erroLista = signal<string | null>(null);

  readonly busca = signal('');
  readonly filtroFabricaId = signal<string>('todas');
  readonly filtroStatus = signal<FiltroStatusProduto>('todos');

  readonly drawerAberto = signal(false);
  readonly salvando = signal(false);
  readonly erroForm = signal<string | null>(null);

  readonly produtoParaDesativar = signal<ProdutoResponse | null>(null);
  readonly processandoStatusId = signal<number | null>(null);

  readonly produtoForm = this.fb.nonNullable.group({
    fabricaId: ['', [Validators.required]],
    codigoSku: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(60)]],
    nome: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(180)]],
    preco: [''],
    imagemUrl: ['', [Validators.maxLength(500)]],
    especificacoes: [''],
  });

  readonly fabricasAtivas = computed(() => this.fabricas().filter((f) => f.ativa));

  readonly produtosFiltrados = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const fabricaFiltro = this.filtroFabricaId();
    const status = this.filtroStatus();

    return this.produtos().filter((p) => {
      if (status === 'ativos' && !p.ativo) return false;
      if (status === 'inativos' && p.ativo) return false;
      if (fabricaFiltro !== 'todas' && String(p.fabricaId) !== fabricaFiltro) return false;
      if (!termo) return true;
      return (
        p.nome.toLowerCase().includes(termo) ||
        p.codigoSku.toLowerCase().includes(termo) ||
        p.fabricaNome.toLowerCase().includes(termo) ||
        (p.especificacoes?.toLowerCase().includes(termo) ?? false) ||
        String(p.id) === termo
      );
    });
  });

  ngOnInit(): void {
    this.carregarDados();
    if (this.route.snapshot.queryParamMap.get('novo') === '1') {
      this.abrirDrawer();
    }
  }

  carregarDados(): void {
    this.carregando.set(true);
    this.erroLista.set(null);

    forkJoin({
      fabricas: this.adminApi.listarFabricas(),
      produtos: this.adminApi.listarProdutos(),
    })
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: ({ fabricas, produtos }) => {
          this.fabricas.set(fabricas);
          this.produtos.set(produtos);
          this.carregando.set(false);
        },
        error: () => {
          this.erroLista.set('Não foi possível carregar os produtos do catálogo.');
          this.carregando.set(false);
        },
      });
  }

  abrirDrawer(): void {
    this.erroForm.set(null);
    this.produtoForm.reset({
      fabricaId: '',
      codigoSku: '',
      nome: '',
      preco: '',
      imagemUrl: '',
      especificacoes: '',
    });
    this.drawerAberto.set(true);
  }

  fecharDrawer(): void {
    if (!this.salvando()) {
      this.drawerAberto.set(false);
    }
  }

  criarProduto(): void {
    this.erroForm.set(null);

    if (this.produtoForm.invalid) {
      this.produtoForm.markAllAsTouched();
      return;
    }

    const raw = this.produtoForm.getRawValue();
    const fabricaId = Number.parseInt(raw.fabricaId, 10);
    if (Number.isNaN(fabricaId) || fabricaId <= 0) {
      this.erroForm.set('Selecione uma fábrica válida.');
      return;
    }

    const precoStr = raw.preco.trim().replace(',', '.');
    let preco: number | null = null;
    if (precoStr.length > 0) {
      const parsed = Number.parseFloat(precoStr);
      if (Number.isNaN(parsed) || parsed <= 0) {
        this.erroForm.set('Informe um preço positivo válido (ex.: 189.90) ou deixe em branco.');
        return;
      }
      preco = Math.round(parsed * 100) / 100;
    }

    const imagemUrlLimpa = raw.imagemUrl.trim();
    const especificacoesLimpa = raw.especificacoes.trim();

    const payload: CriarProdutoRequest = {
      fabricaId,
      codigoSku: raw.codigoSku.trim(),
      nome: raw.nome.trim(),
      preco,
      imagemUrl: imagemUrlLimpa.length > 0 ? imagemUrlLimpa : null,
      especificacoes: especificacoesLimpa.length > 0 ? especificacoesLimpa : null,
    };

    this.salvando.set(true);

    this.adminApi
      .criarProduto(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (criado) => {
          this.salvando.set(false);
          this.drawerAberto.set(false);
          this.toastService.success('Produto cadastrado', `${criado.nome} (${criado.codigoSku})`);
          this.carregarDados();
        },
        error: (err: HttpErrorResponse) => {
          this.salvando.set(false);
          this.erroForm.set(this.extrairMensagemErro(err, 'Erro ao cadastrar produto.'));
        },
      });
  }

  solicitarDesativacao(produto: ProdutoResponse): void {
    this.produtoParaDesativar.set(produto);
  }

  cancelarDesativacao(): void {
    if (this.processandoStatusId() === null) {
      this.produtoParaDesativar.set(null);
    }
  }

  confirmarDesativacao(): void {
    const alvo = this.produtoParaDesativar();
    if (!alvo) {
      return;
    }

    this.processandoStatusId.set(alvo.id);

    this.adminApi
      .desativarProduto(alvo.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.processandoStatusId.set(null);
          this.produtoParaDesativar.set(null);
          this.toastService.info('Produto desativado', `${alvo.nome} foi removido da vitrine pública.`);
          this.carregarDados();
        },
        error: (err: HttpErrorResponse) => {
          this.processandoStatusId.set(null);
          this.produtoParaDesativar.set(null);
          this.toastService.error(
            'Erro ao desativar',
            this.extrairMensagemErro(err, 'Não foi possível desativar o produto.')
          );
        },
      });
  }

  ativarProduto(produto: ProdutoResponse): void {
    this.processandoStatusId.set(produto.id);

    this.adminApi
      .ativarProduto(produto.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.processandoStatusId.set(null);
          this.toastService.success('Produto ativado', `${produto.nome} voltou ao catálogo público.`);
          this.carregarDados();
        },
        error: (err: HttpErrorResponse) => {
          this.processandoStatusId.set(null);
          this.toastService.error(
            'Erro ao ativar',
            this.extrairMensagemErro(err, 'Não foi possível ativar o produto.')
          );
        },
      });
  }

  private extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
    const body = err.error as Partial<ErroResponse> | null;
    if (body && typeof body === 'object' && typeof body.mensagem === 'string' && body.mensagem) {
      return body.mensagem;
    }
    return fallback;
  }
}
