import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CriarFabricaRequest,
  CriarProdutoRequest,
  FabricaResponse,
  PedidoResponse,
  ProdutoResponse,
} from '../models/catalogo.models';

@Injectable({
  providedIn: 'root',
})
export class AdminApiService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  // === FÁBRICAS ===

  listarFabricas(): Observable<FabricaResponse[]> {
    return this.http.get<FabricaResponse[]>(`${this.apiUrl}/admin/fabricas`);
  }

  criarFabrica(payload: CriarFabricaRequest): Observable<FabricaResponse> {
    return this.http.post<FabricaResponse>(`${this.apiUrl}/admin/fabricas`, payload);
  }

  ativarFabrica(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/admin/fabricas/${id}/ativar`, null);
  }

  desativarFabrica(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/admin/fabricas/${id}/desativar`, null);
  }

  // === PRODUTOS ===

  listarProdutos(): Observable<ProdutoResponse[]> {
    return this.http.get<ProdutoResponse[]>(`${this.apiUrl}/admin/produtos`);
  }

  criarProduto(payload: CriarProdutoRequest): Observable<ProdutoResponse> {
    return this.http.post<ProdutoResponse>(`${this.apiUrl}/admin/produtos`, payload);
  }

  ativarProduto(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/admin/produtos/${id}/ativar`, null);
  }

  desativarProduto(id: number): Observable<void> {
    return this.http.patch<void>(`${this.apiUrl}/admin/produtos/${id}/desativar`, null);
  }

  // === PEDIDOS ===

  buscarPedidoPorProtocolo(protocolo: string): Observable<PedidoResponse> {
    return this.http.get<PedidoResponse>(
      `${this.apiUrl}/admin/pedidos/${encodeURIComponent(protocolo.trim().toUpperCase())}`
    );
  }

  listarPedidosPorCnpj(cnpj: string): Observable<PedidoResponse[]> {
    const params = new HttpParams().set('cnpj', cnpj.trim());
    return this.http.get<PedidoResponse[]>(`${this.apiUrl}/admin/pedidos`, { params });
  }
}
