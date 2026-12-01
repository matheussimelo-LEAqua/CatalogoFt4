import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CestaService } from '../../core/services/cesta.service';

@Component({
  selector: 'ft4-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
})
export class HeaderComponent {
  readonly cestaService = inject(CestaService);
  readonly menuMobileAberto = signal(false);

  alternarMenuMobile(): void {
    this.menuMobileAberto.update((aberto) => !aberto);
  }

  fecharMenuMobile(): void {
    this.menuMobileAberto.set(false);
  }

  abrirCesta(): void {
    this.fecharMenuMobile();
    this.cestaService.abrirDrawer();
  }
}
