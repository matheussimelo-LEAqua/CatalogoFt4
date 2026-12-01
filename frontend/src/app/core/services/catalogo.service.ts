import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';
import { FabricaResponse, ProdutoResponse } from '../models/catalogo.models';

@Injectable({
  providedIn: 'root',
})
export class CatalogoService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = environment.apiUrl;

  listarFabricas(): Observable<FabricaResponse[]> {
    return this.http.get<FabricaResponse[]>(`${this.apiUrl}/fabricas`);
  }

  buscarFabricaPorSlug(slug: string): Observable<FabricaResponse> {
    return this.http.get<FabricaResponse>(`${this.apiUrl}/fabricas/${encodeURIComponent(slug)}`);
  }

  buscarProdutos(fabricaId?: number | null, q?: string | null): Observable<ProdutoResponse[]> {
    let params = new HttpParams();

    if (fabricaId !== null && fabricaId !== undefined) {
      params = params.set('fabricaId', String(fabricaId));
    }

    const termo = q?.trim();
    if (termo) {
      params = params.set('q', termo);
    }

    return this.http.get<ProdutoResponse[]>(`${this.apiUrl}/produtos`, { params });
  }
}
