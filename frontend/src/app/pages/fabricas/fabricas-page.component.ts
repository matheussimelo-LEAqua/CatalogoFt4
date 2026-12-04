import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { RouterLink } from '@angular/router';
import { MidiaEditorial, obterMidiaFabrica } from '../../core/config/editorial-media';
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

  obterMidia(fabrica: FabricaResponse, indice: number): MidiaEditorial {
    return obterMidiaFabrica(fabrica.slug, fabrica.nome, indice);
  }

  marcarErroImagem(fabricaId: number): void {
    this.imagensComErro.update((atual) => ({ ...atual, [fabricaId]: true }));
  }

  formatarIndice(indice: number): string {
    return String(indice + 1).padStart(2, '0');
  }
}
