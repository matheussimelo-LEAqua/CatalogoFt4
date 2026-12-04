import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AdminSessaoResponse } from '../models/catalogo.models';

interface AdminSession {
  username: string;
  basicToken: string;
}

const SESSION_STORAGE_KEY = 'ft4_admin_basic_session';

@Injectable({
  providedIn: 'root',
})
export class AdminAuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly apiUrl = environment.apiUrl;

  private readonly sessionSignal = signal<AdminSession | null>(this.carregarSessao());

  readonly isAuthenticated = computed(() => this.sessionSignal() !== null);
  readonly username = computed(() => this.sessionSignal()?.username ?? '');

  getAuthorizationHeader(): string | null {
    const token = this.sessionSignal()?.basicToken;
    return token ? `Basic ${token}` : null;
  }

  login(username: string, password: string): Observable<AdminSessaoResponse> {
    const userLimpo = username.trim();
    const basicToken = this.codificarBase64Utf8(`${userLimpo}:${password}`);
    const headers = new HttpHeaders({
      Authorization: `Basic ${basicToken}`,
    });

    return this.http
      .get<AdminSessaoResponse>(`${this.apiUrl}/admin/me`, { headers })
      .pipe(
        tap((resposta) => {
          const usernameAutenticado = resposta.username?.trim() || userLimpo;
          const sessao: AdminSession = { username: usernameAutenticado, basicToken };
          this.salvarSessao(sessao);
          this.sessionSignal.set(sessao);
        })
      );
  }

  logout(redirecionar = true): void {
    this.limparSessao();
    if (redirecionar) {
      void this.router.navigate(['/admin/login']);
    }
  }

  limparSessao(): void {
    try {
      sessionStorage.removeItem(SESSION_STORAGE_KEY);
    } catch {
      // Ignora indisponibilidade de sessionStorage
    }
    this.sessionSignal.set(null);
  }

  private carregarSessao(): AdminSession | null {
    try {
      const bruto = sessionStorage.getItem(SESSION_STORAGE_KEY);
      if (!bruto) {
        return null;
      }
      const parsed = JSON.parse(bruto) as Partial<AdminSession>;
      if (
        typeof parsed.username === 'string' &&
        parsed.username.length > 0 &&
        typeof parsed.basicToken === 'string' &&
        parsed.basicToken.length > 0
      ) {
        return { username: parsed.username, basicToken: parsed.basicToken };
      }
      return null;
    } catch {
      return null;
    }
  }

  private salvarSessao(sessao: AdminSession): void {
    try {
      sessionStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(sessao));
    } catch {
      // Ignora indisponibilidade de sessionStorage
    }
  }

  private codificarBase64Utf8(valor: string): string {
    const bytes = new TextEncoder().encode(valor);
    let binario = '';
    for (const byte of bytes) {
      binario += String.fromCharCode(byte);
    }
    return btoa(binario);
  }
}
