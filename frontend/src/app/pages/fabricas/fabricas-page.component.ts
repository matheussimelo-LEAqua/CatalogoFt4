import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import {
  FABRICAS_REPRESENTADAS,
  FabricaRepresentada,
} from '../../core/config/fabricas-representadas';
import { FabricaResponse } from '../../core/models/catalogo.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

@Component({
  selector: 'ft4-fabricas-page',
  standalone: true,
  imports: [RouterLink, ScrollRevealDirective],
  templateUrl: './fabricas-page.component.html',
  styleUrl: './fabricas-page.component.scss',
})
export class FabricasPageComponent implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly destroyRef = inject(DestroyRef);

  private readonly fabricasOficiaisPorSlug = new Map<string, FabricaRepresentada>(
    FABRICAS_REPRESENTADAS.map((item) => [item.slug.toLowerCase(), item])
  );

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly imagensComErro = signal<Record<number, boolean>>({});
  readonly skeletonItens = [1, 2, 3, 4];

  ngOnInit(): void {
    this.carregarFabricas();
  }

  carregarFabricas(): void {
    this.carregando.set(true);
    this.erro.set(null);

    this.catalogoService
      .listarFabricas()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => {
          this.fabricas.set(lista);
          this.carregando.set(false);
        },
        error: () => {
          this.erro.set(
            'Não foi possível carregar as fábricas representadas no momento. Tente novamente em instantes.'
          );
          this.carregando.set(false);
        },
      });
  }

  obterLogoUrl(fabrica: FabricaResponse): string | null {
    const oficial = this.fabricasOficiaisPorSlug.get(fabrica.slug.trim().toLowerCase());
    return oficial?.logo ?? null;
  }

  obterSigla(fabrica: FabricaResponse): string {
    const oficial = this.fabricasOficiaisPorSlug.get(fabrica.slug.trim().toLowerCase());
    if (oficial?.sigla) {
      return oficial.sigla;
    }

    const palavras = fabrica.nome
      .trim()
      .split(/\s+/)
      .filter((parte) => parte.length > 0);

    if (palavras.length >= 2) {
      return `${palavras[0][0]}${palavras[1][0]}`.toUpperCase();
    }

    if (palavras.length === 1) {
      return palavras[0].slice(0, 2).toUpperCase();
    }

    return 'FT';
  }

  marcarErroImagem(fabricaId: number): void {
    this.imagensComErro.update((atual) => ({ ...atual, [fabricaId]: true }));
  }

  formatarIndice(indice: number): string {
    return String(indice + 1).padStart(2, '0');
  }
}
