import {
  Component,
  DestroyRef,
  HostListener,
  OnInit,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { Subject, catchError, debounceTime, distinctUntilChanged, of, switchMap } from 'rxjs';
import { FabricaResponse, ProdutoResponse } from '../../core/models/catalogo.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { CestaService } from '../../core/services/cesta.service';
import { EspecificacoesModalComponent } from '../../shared/components/especificacoes-modal/especificacoes-modal.component';
import { ProdutoCardComponent } from '../../shared/components/produto-card/produto-card.component';

interface FiltroBusca {
  fabricaId: number | null;
  q: string;
  forcar?: boolean;
}

@Component({
  selector: 'ft4-catalogo-page',
  standalone: true,
  imports: [ProdutoCardComponent, EspecificacoesModalComponent],
  templateUrl: './catalogo-page.component.html',
  styleUrl: './catalogo-page.component.scss',
})
export class CatalogoPageComponent implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly cestaService = inject(CestaService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  private readonly buscaInput$ = new Subject<string>();
  private readonly dispararConsulta$ = new Subject<FiltroBusca>();
  private ultimoFiltroExecutado: { fabricaId: number | null; q: string } | null = null;

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly produtos = signal<ProdutoResponse[]>([]);
  readonly fabricaSelecionadaId = signal<number | null>(null);
  readonly termoBusca = signal<string>('');

  readonly carregandoFabricas = signal(true);
  readonly carregandoProdutos = signal(true);
  readonly erroFabricas = signal<string | null>(null);
  readonly erroProdutos = signal<string | null>(null);

  readonly filtrosMobileAberto = signal(false);
  readonly produtoEspecificacoes = signal<ProdutoResponse | null>(null);

  readonly skeletonCards = [1, 2, 3, 4, 5, 6];

  readonly fabricaSelecionada = computed<FabricaResponse | null>(() => {
    const id = this.fabricaSelecionadaId();
    if (id === null) {
      return null;
    }
    return this.fabricas().find((fabrica) => fabrica.id === id) ?? null;
  });

  readonly temFiltrosAtivos = computed(
    () => this.fabricaSelecionadaId() !== null || this.termoBusca().trim().length > 0
  );

  @HostListener('document:keydown.escape')
  aoPressionarEscape(): void {
    if (this.filtrosMobileAberto()) {
      this.filtrosMobileAberto.set(false);
    }
  }

  ngOnInit(): void {
    this.carregarFabricas();
    this.configurarPipelineDeBusca();
    this.observarQueryParams();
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

  selecionarFabrica(fabricaId: number | null): void {
    this.fabricaSelecionadaId.set(fabricaId);
    this.filtrosMobileAberto.set(false);
    this.atualizarUrl(fabricaId, this.termoBusca());
    this.solicitarProdutos();
  }

  aoDigitarBusca(event: Event): void {
    const valor = (event.target as HTMLInputElement).value;
    this.termoBusca.set(valor);
    this.buscaInput$.next(valor);
  }

  limparFiltros(): void {
    this.fabricaSelecionadaId.set(null);
    this.termoBusca.set('');
    this.filtrosMobileAberto.set(false);
    this.atualizarUrl(null, '');
    this.solicitarProdutos();
  }

  tentarNovamente(): void {
    if (this.erroFabricas()) {
      this.carregarFabricas();
    }
    this.solicitarProdutos(true);
  }

  adicionarNaCesta(evento: { produto: ProdutoResponse; quantidade: number }): void {
    this.cestaService.adicionar(evento.produto, evento.quantidade);
  }

  adicionarUmPeloModal(produto: ProdutoResponse): void {
    this.cestaService.adicionar(produto, 1);
  }

  abrirEspecificacoes(produto: ProdutoResponse): void {
    this.produtoEspecificacoes.set(produto);
  }

  fecharEspecificacoes(): void {
    this.produtoEspecificacoes.set(null);
  }

  abrirFiltrosMobile(): void {
    this.filtrosMobileAberto.set(true);
  }

  fecharFiltrosMobile(): void {
    this.filtrosMobileAberto.set(false);
  }

  private configurarPipelineDeBusca(): void {
    this.buscaInput$
      .pipe(debounceTime(300), distinctUntilChanged(), takeUntilDestroyed(this.destroyRef))
      .subscribe((termo) => {
        this.atualizarUrl(this.fabricaSelecionadaId(), termo);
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
                'Não foi possível consultar o catálogo agora. Verifique se a API está disponível e tente novamente.'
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

  private observarQueryParams(): void {
    this.route.queryParamMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const fabricaIdParam = params.get('fabricaId');
        const parsedId =
          fabricaIdParam !== null && /^\d+$/.test(fabricaIdParam)
            ? Number.parseInt(fabricaIdParam, 10)
            : null;
        const qParam = params.get('q') ?? '';

        const mudouFabrica = this.fabricaSelecionadaId() !== parsedId;
        const mudouTermo = this.termoBusca() !== qParam;

        if (mudouFabrica) {
          this.fabricaSelecionadaId.set(parsedId);
        }
        if (mudouTermo) {
          this.termoBusca.set(qParam);
        }

        this.solicitarProdutos();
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

  private atualizarUrl(fabricaId: number | null, q: string): void {
    const termo = q.trim();
    void this.router.navigate([], {
      relativeTo: this.route,
      queryParams: {
        fabricaId: fabricaId ?? null,
        q: termo.length > 0 ? termo : null,
      },
      replaceUrl: true,
    });
  }
}
