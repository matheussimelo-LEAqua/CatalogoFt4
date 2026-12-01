import { Component, HostListener, inject } from '@angular/core';
import { Router } from '@angular/router';
import { CestaService } from '../../../core/services/cesta.service';
import { formatarMoeda } from '../../../core/utils/formatters';

@Component({
  selector: 'ft4-cesta-drawer',
  standalone: true,
  templateUrl: './cesta-drawer.component.html',
  styleUrl: './cesta-drawer.component.scss',
})
export class CestaDrawerComponent {
  readonly cestaService = inject(CestaService);
  private readonly router = inject(Router);

  readonly formatarMoeda = formatarMoeda;

  @HostListener('document:keydown.escape')
  aoPressionarEscape(): void {
    if (this.cestaService.drawerAberto()) {
      this.cestaService.fecharDrawer();
    }
  }

  irParaFechamento(): void {
    this.cestaService.fecharDrawer();
    void this.router.navigate(['/finalizar-pedido']);
  }

  irParaCatalogo(): void {
    this.cestaService.fecharDrawer();
    void this.router.navigate(['/catalogo']);
  }
}
