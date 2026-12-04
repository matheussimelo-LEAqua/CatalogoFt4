import {
  Component,
  DestroyRef,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { Subject, catchError, combineLatest, debounceTime, distinctUntilChanged, of, switchMap } from 'rxjs';
import { FabricaResponse, ProdutoResponse } from '../../core/models/catalogo.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { CestaService } from '../../core/services/cesta.service';
import { ToastService } from '../../core/services/toast.service';
import { EspecificacoesModalComponent } from '../../shared/components/especificacoes-modal/especificacoes-modal.component';
import { ProdutoCardComponent } from '../../shared/components/produto-card/produto-card.component';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

type OrdenacaoCatalogo = 'padrao' | 'nome-asc' | 'preco-asc' | 'preco-desc';

interface FiltroBusca {
  fabricaId: number | null;
  q: string;
  forcar?: boolean;
}

@Component({
  selector: 'ft4-catalogo-page',
  standalone: true,
  imports: [RouterLink, ProdutoCardComponent, EspecificacoesModalComponent, ScrollRevealDirective],
  templateUrl: './catalogo-page.component.html',
  styleUrl: './catalogo-page.component.scss',
})
export class CatalogoPageComponent implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly cestaService = inject(CestaService);
  private readonly toastService = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  private readonly buscaInput$ = new Subject<string>();
  private readonly dispararConsulta$ = new Subject<FiltroBusca>();
  private ultimoFiltroExecutado: { fabricaId: number | null; q: string } | null = null;

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly produtos = signal<ProdutoResponse[]>([]);
  readonly fabricaSelecionadaId = signal<number | null>(null);
  readonly fabricaRotaSlug = signal<FabricaResponse | null>(null);
  readonly slugNaoEncontrado = signal<string | null>(null);
  readonly termoBusca = signal<string>('');
  readonly ordenacao = signal<OrdenacaoCatalogo>('padrao');

  readonly carregandoFabricas = signal(true);
  readonly carregandoProdutos = signal(true);
  readonly erroFabricas = signal<string | null>(null);
  readonly erroProdutos = signal<string | null>(null);

  readonly produtoEspecificacoes = signal<ProdutoResponse | null>(null);
  readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  readonly fabricaSelecionada = computed<FabricaResponse | null>(() => {
    const porSlug = this.fabricaRotaSlug();
    if (porSlug) {
      return porSlug;
    }
    const id = this.fabricaSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fabricas().find((fabrica) => fabrica.id === id) ?? null;
  });

  readonly produtosOrdenados = computed<ProdutoResponse[]>(() => {
    const lista = [...this.produtos()];
    const ordem = this.ordenacao();

    if (ordem === 'nome-asc') {
      return lista.sort((a, b) => a.nome.localeCompare(b.nome, 'pt-BR', { sensitivity: 'base' }));
    }

    if (ordem === 'preco-asc') {
      return lista.sort((a, b) => {
        if (a.preco === null && b.preco === null) return 0;
        if (a.preco === null) return 1;
        if (b.preco === null) return -1;
        return a.preco - b.preco;
      });
    }

    if (ordem === 'preco-desc') {
      return lista.sort((a, b) => {
        if (a.preco === null && b.preco === null) return 0;
        if (a.preco === null) return 1;
        if (b.preco === null) return -1;
        return b.preco - a.preco;
      });
    }

    return lista;
  });

  readonly temFiltrosAtivos = computed(
    () =>
      this.fabricaSelecionadaId() !== null ||
      this.termoBusca().trim().length > 0 ||
      this.ordenacao() !== 'padrao'
  );

  ngOnInit(): void {
    this.carregarFabricas();
    this.configurarPipelineDeBusca();
    this.observarRota();
  }

  carregarFabricas(): void {
    this.carregandoFabricas.set(true);
    this.erroFabricas.set(null);

    this.catalogoService
      .listarFabricas()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => {
          this.fabricas.set(lista);
          this.carregandoFabricas.set(false);
        },
        error: () => {
          this.erroFabricas.set('Não foi possível carregar as fábricas.');
          this.carregandoFabricas.set(false);
        },
      });
  }

  selecionarFabrica(fabrica: FabricaResponse | null): void {
    this.slugNaoEncontrado.set(null);
    const q = this.termoBusca().trim();

    if (!fabrica) {
      this.fabricaRotaSlug.set(null);
      this.fabricaSelecionadaId.set(null);
      void this.router.navigate(['/catalogo'], {
        queryParams: { q: q.length > 0 ? q : null },
      });
      return;
    }

    void this.router.navigate(['/fabricas', fabrica.slug], {
      queryParams: { q: q.length > 0 ? q : null },
    });
  }

  aoDigitarBusca(event: Event): void {
    const valor = (event.target as HTMLInputElement).value;
    this.termoBusca.set(valor);
    this.buscaInput$.next(valor);
  }

  aoMudarOrdenacao(event: Event): void {
    const valor = (event.target as HTMLSelectElement).value as OrdenacaoCatalogo;
    this.ordenacao.set(valor);
  }

  limparFiltros(): void {
    this.termoBusca.set('');
    this.ordenacao.set('padrao');
    this.slugNaoEncontrado.set(null);
    this.fabricaRotaSlug.set(null);
    this.fabricaSelecionadaId.set(null);
    void this.router.navigate(['/catalogo']);
  }

  tentarNovamente(): void {
    if (this.erroFabricas()) {
      this.carregarFabricas();
    }
    this.solicitarProdutos(true);
  }

  adicionarNaCesta(evento: { produto: ProdutoResponse; quantidade: number }): void {
    this.cestaService.adicionar(evento.produto, evento.quantidade);
    this.toastService.success(
      'Item adicionado ao pedido',
      `${evento.quantidade}x ${evento.produto.nome}`
    );
  }

  adicionarUmPeloModal(produto: ProdutoResponse): void {
    this.cestaService.adicionar(produto, 1);
    this.toastService.success('Item adicionado ao pedido', `1x ${produto.nome}`);
  }

  abrirEspecificacoes(produto: ProdutoResponse): void {
    this.produtoEspecificacoes.set(produto);
  }

  fecharEspecificacoes(): void {
    this.produtoEspecificacoes.set(null);
  }

  private configurarPipelineDeBusca(): void {
    this.buscaInput$
      .pipe(debounceTime(280), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((termo) => {
        this.atualizarQueryBusca(termo);
        this.solicitarProdutos();
      });

    this.dispararConsulta$
      .pipe(
        switchMap((filtro) => {
          this.carregandoProdutos.set(true);
          this.erroProdutos.set(null);

          return this.catalogoService.buscarProdutos(filtro.fabricaId, filtro.q).pipe(
            catchError(() => {
              this.erroProdutos.set(
                'Não foi possível consultar o catálogo agora. Verifique se a API está disponível.'
              );
              return of<ProdutoResponse[] | null>(null);
            })
          );
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((resultado) => {
        if (resultado !== null) {
          this.produtos.set(resultado);
        }
        this.carregandoProdutos.set(false);
      });
  }

  private observarRota(): void {
    combineLatest([this.route.paramMap, this.route.queryParamMap])
      .pipe(
        switchMap(([params, queryParams]) => {
          const slug = params.get('slug');
          const qParam = queryParams.get('q') ?? '';
          const fabricaIdParam = queryParams.get('fabricaId');

          if (this.termoBusca() !== qParam) {
            this.termoBusca.set(qParam);
          }

          if (slug) {
            this.carregandoProdutos.set(true);
            return this.catalogoService.buscarFabricaPorSlug(slug).pipe(
              catchError(() => {
                this.slugNaoEncontrado.set(slug);
                this.fabricaRotaSlug.set(null);
                this.fabricaSelecionadaId.set(null);
                this.produtos.set([]);
                this.carregandoProdutos.set(false);
                return of<FabricaResponse | null>(null);
              })
            );
          }

          this.slugNaoEncontrado.set(null);
          this.fabricaRotaSlug.set(null);
          const parsedId =
            fabricaIdParam !== null && /^\d+$/.test(fabricaIdParam)
              ? Number.parseInt(fabricaIdParam, 10)
              : null;
          this.fabricaSelecionadaId.set(parsedId);
          this.solicitarProdutos();
          return of<FabricaResponse | null>(null);
        }),
        takeUntilDestroyed(this.destroyRef)
      )
      .subscribe((fabricaPorSlug) => {
        if (fabricaPorSlug) {
          this.slugNaoEncontrado.set(null);
          this.fabricaRotaSlug.set(fabricaPorSlug);
          this.fabricaSelecionadaId.set(fabricaPorSlug.id);
          this.solicitarProdutos();
        }
      });
  }

  private solicitarProdutos(forcar = false): void {
    const filtroAtual = {
      fabricaId: this.fabricaSelecionadaId(),
      q: this.termoBusca().trim(),
    };

    if (
      !forcar &&
      this.ultimoFiltroExecutado &&
      this.ultimoFiltroExecutado.fabricaId === filtroAtual.fabricaId &&
      this.ultimoFiltroExecutado.q === filtroAtual.q
    ) {
      return;
    }

    this.ultimoFiltroExecutado = filtroAtual;
    this.dispararConsulta$.next({ ...filtroAtual, forcar });
  }

  private atualizarQueryBusca(q: string): void {
    const termo = q.trim();
    const isRotaSlug = Boolean(this.route.snapshot.paramMap.get('slug'));
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        ...(isRotaSlug ? {} : { fabricaId: this.fabricaSelecionadaId() ?? null }),
        q: termo.length > 0 ? termo : null,
      },
      replaceUrl: true,
    });
  }
}
