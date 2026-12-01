import { Injectable, computed, effect, signal } from '@angular/core';
import {
  GrupoFabricaCesta,
  ItemCesta,
  ItemPedidoRequest,
  ProdutoResponse,
} from '../models/catalogo.models';

const STORAGE_KEY = 'ft4_cesta_v1';

@Injectable({
  providedIn: 'root',
})
export class CestaService {
  private readonly itensSignal = signal<ItemCesta[]>(this.carregarDoStorage());
  private readonly drawerAbertoSignal = signal<boolean>(false);

  readonly itens = this.itensSignal.asReadonly();
  readonly drawerAberto = this.drawerAbertoSignal.asReadonly();

  readonly estaVazia = computed(() => this.itensSignal().length === 0);

  readonly totalItensDistintos = computed(() => this.itensSignal().length);

  readonly totalPecas = computed(() =>
    this.itensSignal().reduce((acc, item) => acc + item.quantidade, 0)
  );

  readonly gruposPorFabrica = computed<GrupoFabricaCesta[]>(() => {
    const mapa = new Map<number, GrupoFabricaCesta>();

    for (const item of this.itensSignal()) {
      const grupo = mapa.get(item.fabricaId);
      if (grupo) {
        grupo.itens.push(item);
      } else {
        mapa.set(item.fabricaId, {
          fabricaId: item.fabricaId,
          fabricaNome: item.fabricaNome,
          itens: [item],
        });
      }
    }

    return Array.from(mapa.values()).sort((a, b) =>
      a.fabricaNome.localeCompare(b.fabricaNome, 'pt-BR', { sensitivity: 'base' })
    );
  });

  readonly temItensComPreco = computed(() =>
    this.itensSignal().some((item) => item.preco !== null)
  );

  readonly temItensSobConsulta = computed(() =>
    this.itensSignal().some((item) => item.preco === null)
  );

  readonly subtotalEstimado = computed(() =>
    this.itensSignal().reduce((acc, item) => {
      if (item.preco === null) {
        return acc;
      }
      return acc + item.preco * item.quantidade;
    }, 0)
  );

  constructor() {
    effect(() => {
      this.salvarNoStorage(this.itensSignal());
    });
  }

  abrirDrawer(): void {
    this.drawerAbertoSignal.set(true);
  }

  fecharDrawer(): void {
    this.drawerAbertoSignal.set(false);
  }

  alternarDrawer(): void {
    this.drawerAbertoSignal.update((aberto) => !aberto);
  }

  adicionar(produto: ProdutoResponse, quantidade: number): void {
    const qtdValida = Math.max(1, Math.floor(Number(quantidade) || 1));

    this.itensSignal.update((atuais) => {
      const indice = atuais.findIndex((item) => item.produtoId === produto.id);
      if (indice >= 0) {
        return atuais.map((item, idx) =>
          idx === indice
            ? {
                ...item,
                nome: produto.nome,
                codigoSku: produto.codigoSku,
                preco: produto.preco,
                imagemUrl: produto.imagemUrl,
                fabricaNome: produto.fabricaNome,
                fabricaSlug: produto.fabricaSlug,
                quantidade: item.quantidade + qtdValida,
              }
            : item
        );
      }

      return [
        ...atuais,
        {
          produtoId: produto.id,
          codigoSku: produto.codigoSku,
          nome: produto.nome,
          preco: produto.preco,
          imagemUrl: produto.imagemUrl,
          fabricaId: produto.fabricaId,
          fabricaNome: produto.fabricaNome,
          fabricaSlug: produto.fabricaSlug,
          quantidade: qtdValida,
        },
      ];
    });
  }

  atualizarQuantidade(produtoId: number, quantidade: number): void {
    const qtdValida = Math.floor(Number(quantidade) || 0);
    if (qtdValida <= 0) {
      this.remover(produtoId);
      return;
    }

    this.itensSignal.update((atuais) =>
      atuais.map((item) =>
        item.produtoId === produtoId ? { ...item, quantidade: qtdValida } : item
      )
    );
  }

  incrementar(produtoId: number): void {
    this.itensSignal.update((atuais) =>
      atuais.map((item) =>
        item.produtoId === produtoId
          ? { ...item, quantidade: item.quantidade + 1 }
          : item
      )
    );
  }

  decrementar(produtoId: number): void {
    const alvo = this.itensSignal().find((item) => item.produtoId === produtoId);
    if (!alvo) {
      return;
    }
    if (alvo.quantidade <= 1) {
      this.remover(produtoId);
      return;
    }
    this.atualizarQuantidade(produtoId, alvo.quantidade - 1);
  }

  remover(produtoId: number): void {
    this.itensSignal.update((atuais) =>
      atuais.filter((item) => item.produtoId !== produtoId)
    );
  }

  limpar(): void {
    this.itensSignal.set([]);
  }

  paraItensPedidoRequest(): ItemPedidoRequest[] {
    return this.itensSignal().map((item) => ({
      produtoId: item.produtoId,
      quantidade: item.quantidade,
    }));
  }

  private carregarDoStorage(): ItemCesta[] {
    try {
      const bruto = localStorage.getItem(STORAGE_KEY);
      if (!bruto) {
        return [];
      }
      const parsed = JSON.parse(bruto);
      if (!Array.isArray(parsed)) {
        return [];
      }
      return parsed.filter(
        (item): item is ItemCesta =>
          item !== null &&
          typeof item === 'object' &&
          typeof item.produtoId === 'number' &&
          typeof item.quantidade === 'number' &&
          item.quantidade >= 1 &&
          typeof item.fabricaId === 'number' &&
          typeof item.fabricaNome === 'string' &&
          typeof item.nome === 'string' &&
          typeof item.codigoSku === 'string'
      );
    } catch {
      return [];
    }
  }

  private salvarNoStorage(itens: ItemCesta[]): void {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(itens));
    } catch {
      // Ignora erro caso storage esteja bloqueado pelo navegador
    }
  }
}
