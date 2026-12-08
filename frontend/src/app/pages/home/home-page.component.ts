import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  NgZone,
  OnInit,
  ViewChild,
  computed,
  inject,
  signal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Params, RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import { EDITORIAL_MEDIA, VITRINE_PECAS_EDITORIAL } from '../../core/config/editorial-media';
import { FabricaResponse, ProdutoResponse } from '../../core/models/catalogo.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { ToastService } from '../../core/services/toast.service';
import { naoEmBrancoValidator } from '../../core/utils/formatters';
import { KineticMarqueeComponent } from '../../shared/components/kinetic-marquee/kinetic-marquee.component';
import { ParallaxDirective } from '../../shared/directives/parallax.directive';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

interface ItemCarrosselPeca {
  readonly chave: string;
  readonly nome: string;
  readonly imagemUrl: string;
  readonly fallbackImagemUrl: string;
  readonly rota: string[];
  readonly queryParams: Params | null;
}

const TOTAL_PECAS_CARROSSEL = 7;

type IconeFabrica =
  | 'belumi'
  | 'cairu'
  | 'carrera'
  | 'cinborg-pneus'
  | 'ecos'
  | 'emtecorp'
  | 'hs'
  | 'jks'
  | 'monaco'
  | 'nathor'
  | 'ocidente'
  | 'rad7'
  | 'samy'
  | 'vulcaflex'
  | 'wester'
  | 'fallback';

const ICONES_FABRICAS_CONHECIDAS = new Set<IconeFabrica>([
  'belumi',
  'cairu',
  'carrera',
  'cinborg-pneus',
  'ecos',
  'emtecorp',
  'hs',
  'jks',
  'monaco',
  'nathor',
  'ocidente',
  'rad7',
  'samy',
  'vulcaflex',
  'wester',
]);

@Component({
  selector: 'ft4-home-page',
  standalone: true,
  imports: [
    RouterLink,
    ReactiveFormsModule,
    KineticMarqueeComponent,
    ScrollRevealDirective,
    ParallaxDirective,
  ],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent implements OnInit, AfterViewInit {
  @ViewChild('carrosselTrack') carrosselTrack?: ElementRef<HTMLDivElement>;

  private readonly catalogoService = inject(CatalogoService);
  private readonly toastService = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly ngZone = inject(NgZone);

  readonly media = EDITORIAL_MEDIA;

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly carregandoFabricas = signal(true);
  readonly erroFabricas = signal<string | null>(null);

  readonly produtosReais = signal<ProdutoResponse[]>([]);
  readonly carregandoPecas = signal(true);
  readonly imagensPecasComErro = signal<Record<string, boolean>>({});
  readonly bannerBgComErro = signal(false);
  readonly carrosselPausado = signal(false);

  readonly contatoEnviado = signal(false);

  readonly emailComercial = environment.emailComercial;
  readonly whatsappBaseUrl = `https://wa.me/${environment.whatsappFt4}`;
  readonly skeletonItens = [1, 2, 3, 4];

  readonly fabricasGaleria = computed(() => this.fabricas().slice(0, 8));

  readonly pecasEmEvidencia = computed<ItemCarrosselPeca[]>(() => {
    const reais = this.produtosReais().slice(0, TOTAL_PECAS_CARROSSEL);
    const itensReais: ItemCarrosselPeca[] = reais.map((produto, indice) => {
      const editorialFallback =
        VITRINE_PECAS_EDITORIAL[indice % VITRINE_PECAS_EDITORIAL.length].imagemUrl;

      return {
        chave: `produto-${produto.id}`,
        nome: produto.nome,
        imagemUrl: produto.imagemUrl?.trim() || editorialFallback,
        fallbackImagemUrl: editorialFallback,
        rota: ['/catalogo'],
        queryParams: { q: produto.codigoSku },
      };
    });

    const faltantes = TOTAL_PECAS_CARROSSEL - itensReais.length;
    if (faltantes <= 0) {
      return itensReais;
    }

    const itensComplementares: ItemCarrosselPeca[] = VITRINE_PECAS_EDITORIAL.slice(
      itensReais.length,
      TOTAL_PECAS_CARROSSEL
    ).map((peca) => ({
      chave: peca.id,
      nome: peca.nome,
      imagemUrl: peca.imagemUrl,
      fallbackImagemUrl: EDITORIAL_MEDIA.bannerWorkshop.src,
      rota: ['/catalogo'],
      queryParams: null,
    }));

    return [...itensReais, ...itensComplementares];
  });

  readonly contatoForm = this.fb.nonNullable.group({
    nomeLoja: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(120)]],
    nomeContato: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(100)]],
    mensagem: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(400)]],
  });

  ngOnInit(): void {
    this.carregarFabricas();
    this.carregarPecasEmEvidencia();
  }

  ngAfterViewInit(): void {
    this.iniciarAutoScrollCarrossel();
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
          this.erroFabricas.set(
            'Não foi possível carregar as fábricas representadas no momento. Verifique se a API está ativa.'
          );
          this.carregandoFabricas.set(false);
        },
      });
  }

  carregarPecasEmEvidencia(): void {
    this.carregandoPecas.set(true);
    this.imagensPecasComErro.set({});

    this.catalogoService
      .buscarProdutos()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (produtos) => {
          const ordenados = [...produtos].sort(
            (a, b) => Number(Boolean(b.imagemUrl)) - Number(Boolean(a.imagemUrl))
          );
          this.produtosReais.set(ordenados.slice(0, TOTAL_PECAS_CARROSSEL));
          this.carregandoPecas.set(false);
        },
        error: () => {
          this.produtosReais.set([]);
          this.carregandoPecas.set(false);
        },
      });
  }

  obterImagemPeca(item: ItemCarrosselPeca): string {
    return this.imagensPecasComErro()[item.chave] ? item.fallbackImagemUrl : item.imagemUrl;
  }

  marcarErroImagemPeca(chave: string): void {
    if (this.imagensPecasComErro()[chave]) {
      return;
    }
    this.imagensPecasComErro.update((atual) => ({ ...atual, [chave]: true }));
  }

  marcarErroBannerBg(): void {
    this.bannerBgComErro.set(true);
  }

  pausarCarrossel(): void {
    this.carrosselPausado.set(true);
  }

  retomarCarrossel(): void {
    this.carrosselPausado.set(false);
  }

  deslizarCarrossel(direcao: -1 | 1): void {
    const track = this.carrosselTrack?.nativeElement;
    if (!track) {
      return;
    }

    const passo = this.calcularPassoCarrossel(track);
    const maxScroll = track.scrollWidth - track.clientWidth;

    if (maxScroll <= 4) {
      return;
    }

    if (direcao === 1 && track.scrollLeft >= maxScroll - 12) {
      track.scrollTo({ left: 0, behavior: 'smooth' });
      return;
    }

    if (direcao === -1 && track.scrollLeft <= 12) {
      track.scrollTo({ left: maxScroll, behavior: 'smooth' });
      return;
    }

    track.scrollBy({ left: direcao * passo, behavior: 'smooth' });
  }

  formatarIndice(indice: number): string {
    return String(indice + 1).padStart(2, '0');
  }

  obterIconeFabrica(slug: string): IconeFabrica {
    const normalizado = slug.trim().toLowerCase() as IconeFabrica;
    return ICONES_FABRICAS_CONHECIDAS.has(normalizado) ? normalizado : 'fallback';
  }

  enviarContatoWhatsapp(): void {
    if (this.contatoForm.invalid) {
      this.contatoForm.markAllAsTouched();
      return;
    }

    const { nomeLoja, nomeContato, mensagem } = this.contatoForm.getRawValue();
    const texto = [
      'Olá, equipe FT4 Representações!',
      `Loja: ${nomeLoja.trim()}`,
      `Contato: ${nomeContato.trim()}`,
      `Dúvida: ${mensagem.trim()}`,
    ].join('\n');

    const url = `${this.whatsappBaseUrl}?text=${encodeURIComponent(texto)}`;
    window.open(url, '_blank', 'noopener,noreferrer');
    this.contatoEnviado.set(true);
    this.toastService.info('WhatsApp pronto', 'Abrimos a conversa com a equipe comercial FT4.');
    this.contatoForm.reset();
  }

  private iniciarAutoScrollCarrossel(): void {
    if (typeof window === 'undefined') {
      return;
    }

    const reduzido = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    if (reduzido) {
      return;
    }

    this.ngZone.runOutsideAngular(() => {
      const intervalId = window.setInterval(() => {
        if (this.carrosselPausado() || document.hidden) {
          return;
        }
        const track = this.carrosselTrack?.nativeElement;
        if (!track) {
          return;
        }
        const maxScroll = track.scrollWidth - track.clientWidth;
        if (maxScroll <= 4) {
          return;
        }
        const passo = this.calcularPassoCarrossel(track);
        if (track.scrollLeft >= maxScroll - 16) {
          track.scrollTo({ left: 0, behavior: 'smooth' });
        } else {
          track.scrollBy({ left: passo, behavior: 'smooth' });
        }
      }, 4200);

      this.destroyRef.onDestroy(() => {
        window.clearInterval(intervalId);
      });
    });
  }

  private calcularPassoCarrossel(track: HTMLDivElement): number {
    const primeiroCard = track.querySelector<HTMLElement>('.carousel-card');
    if (primeiroCard) {
      const styles = window.getComputedStyle(track);
      const gap = Number.parseFloat(styles.columnGap || styles.gap || '20') || 20;
      return primeiroCard.offsetWidth + gap;
    }
    return Math.max(280, Math.round(track.clientWidth * 0.75));
  }
}
