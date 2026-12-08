import { Component, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import { EDITORIAL_MEDIA } from '../../core/config/editorial-media';
import { FABRICAS_REPRESENTADAS } from '../../core/config/fabricas-representadas';
import { ScrollRevealDirective } from '../../shared/directives/scroll-reveal.directive';

@Component({
  selector: 'ft4-sobre-page',
  standalone: true,
  imports: [RouterLink, ScrollRevealDirective],
  templateUrl: './sobre-page.component.html',
  styleUrl: './sobre-page.component.scss',
})
export class SobrePageComponent {
  readonly media = EDITORIAL_MEDIA;
  readonly fabricasRepresentadas = FABRICAS_REPRESENTADAS;
  readonly emailComercial = environment.emailComercial;
  readonly whatsappDisplay = environment.whatsappDisplay;
  readonly whatsappUrl = `https://wa.me/${environment.whatsappFt4}`;

  readonly logosComErro = signal<Set<string>>(new Set());

  logoComErro(slug: string): boolean {
    return this.logosComErro().has(slug);
  }

  marcarLogoComErro(slug: string): void {
    if (this.logosComErro().has(slug)) {
      return;
    }
    this.logosComErro.update((atual) => {
      const proximo = new Set(atual);
      proximo.add(slug);
      return proximo;
    });
  }
}
