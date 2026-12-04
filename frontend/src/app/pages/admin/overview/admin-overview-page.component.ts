import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { FabricaResponse, ProdutoResponse } from '../../../core/models/catalogo.models';
import { AdminApiService } from '../../../core/services/admin-api.service';

@Component({
  selector: 'ft4-admin-overview-page',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './admin-overview-page.component.html',
  styleUrl: './admin-overview-page.component.scss',
})
export class AdminOverviewPageComponent implements OnInit {
  private readonly adminApi = inject(AdminApiService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly produtos = signal<ProdutoResponse[]>([]);
  readonly carregando = signal(true);
  readonly erro = signal<string | null>(null);
  readonly protocoloRapido = signal('');

  readonly fabricasAtivas = computed(() => this.fabricas().filter((f) => f.ativa).length);
  readonly fabricasInativas = computed(() => this.fabricas().filter((f) => !f.ativa).length);
  readonly produtosAtivos = computed(() => this.produtos().filter((p) => p.ativo).length);
  readonly produtosInativos = computed(() => this.produtos().filter((p) => !p.ativo).length);

  readonly resumoPorFabrica = computed(() => {
    const mapa = new Map<number, number>();
    for (const p of this.produtos()) {
      if (p.ativo) {
        mapa.set(p.fabricaId, (mapa.get(p.fabricaId) ?? 0) + 1);
      }
    }
    return this.fabricas()
      .filter((f) => f.ativa)
      .map((f) => ({
        fabrica: f,
        totalProdutos: mapa.get(f.id) ?? 0,
      }));
  });

  ngOnInit(): void {
    this.carregarDados();
  }

  carregarDados(): void {
    this.carregando.set(true);
    this.erro.set(null);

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
          this.erro.set('Não foi possível carregar os indicadores do catálogo.');
          this.carregando.set(false);
        },
      });
  }

  buscarProtocoloRapido(): void {
    const termo = this.protocoloRapido().trim().toUpperCase();
    if (!termo) {
      return;
    }
    void this.router.navigate(['/admin/pedidos'], {
      queryParams: { protocolo: termo },
    });
  }
}
