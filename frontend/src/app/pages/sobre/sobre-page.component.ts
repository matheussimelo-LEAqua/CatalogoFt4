import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import { CLIENTES_FT4, ClienteFt4 } from '../../core/config/clientes-ft4';
import { EDITORIAL_MEDIA } from '../../core/config/editorial-media';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

const PREPOSICOES_MONOGRAMA = new Set(['DE', 'DA', 'DO', 'DAS', 'DOS', 'E', '&']);

@Component({
  selector: 'ft4-sobre-page',
  standalone: true,
  imports: [RouterLink, ScrollRevealDirective],
  templateUrl: './sobre-page.component.html',
  styleUrl: './sobre-page.component.scss',
})
export class SobrePageComponent {
  readonly media = EDITORIAL_MEDIA;
  readonly clientes = CLIENTES_FT4;
  readonly emailComercial = environment.emailComercial;
  readonly whatsappDisplay = environment.whatsappDisplay;
  readonly whatsappUrl = `https://wa.me/${environment.whatsappFt4}`;

  readonly logosComErro = signal<Record<string, boolean>>({});

  exibirLogo(cliente: ClienteFt4): boolean {
    return Boolean(cliente.logoUrl?.trim()) && !this.logosComErro()[cliente.id];
  }

  marcarErroLogo(clienteId: string): void {
    if (this.logosComErro()[clienteId]) {
      return;
    }
    this.logosComErro.update((atual) => ({ ...atual, [clienteId]: true }));
  }

  obterMonograma(nome: string): string {
    const palavras = nome
      .trim()
      .toUpperCase()
      .split(/\s+/)
      .filter((palavra) => palavra.length > 0 && !PREPOSICOES_MONOGRAMA.has(palavra));

    if (palavras.length >= 2) {
      return `${palavras[0][0]}${palavras[1][0]}`;
    }

    return (palavras[0] ?? 'FT').slice(0, 2);
  }
}
