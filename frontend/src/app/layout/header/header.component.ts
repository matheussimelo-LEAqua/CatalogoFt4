import {
  AfterViewInit,
  Component,
  DestroyRef,
  ElementRef,
  NgZone,
  inject,
  signal,
} from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { EDITORIAL_MEDIA } from '../../core/config/editorial-media';
import { CestaService } from '../../core/services/cesta.service';

@Component({
  selector: 'ft4-header',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
})
export class HeaderComponent implements AfterViewInit {
  readonly cestaService = inject(CestaService);
  private readonly ngZone = inject(NgZone);
  private readonly destroyRef = inject(DestroyRef);
  private readonly elementRef = inject(ElementRef<HTMLElement>);

  readonly logoFt4 = EDITORIAL_MEDIA.logoFt4;
  readonly menuMobileAberto = signal(false);
  readonly dropdownInicioAberto = signal(false);
  readonly rolado = signal(false);

  ngAfterViewInit(): void {
    const atualizarScroll = (): void => {
      const estaRolado = window.scrollY > 18;
      if (this.rolado() !== estaRolado) {
        this.ngZone.run(() => this.rolado.set(estaRolado));
      }
    };

    const aoClicarFora = (event: MouseEvent): void => {
      if (!this.dropdownInicioAberto()) {
        return;
      }
      const alvo = event.target as Node | null;
      if (alvo && !this.elementRef.nativeElement.contains(alvo)) {
        this.ngZone.run(() => this.dropdownInicioAberto.set(false));
      }
    };

    const aoPressionarTecla = (event: KeyboardEvent): void => {
      if (event.key === 'Escape' && (this.dropdownInicioAberto() || this.menuMobileAberto())) {
        this.ngZone.run(() => {
          this.dropdownInicioAberto.set(false);
          this.menuMobileAberto.set(false);
        });
      }
    };

    this.ngZone.runOutsideAngular(() => {
      atualizarScroll();
      window.addEventListener('scroll', atualizarScroll, { passive: true });
      document.addEventListener('click', aoClicarFora);
      document.addEventListener('keydown', aoPressionarTecla);

      this.destroyRef.onDestroy(() => {
        window.removeEventListener('scroll', atualizarScroll);
        document.removeEventListener('click', aoClicarFora);
        document.removeEventListener('keydown', aoPressionarTecla);
      });
    });
  }

  abrirDropdownInicio(): void {
    this.dropdownInicioAberto.set(true);
  }

  fecharDropdownInicio(): void {
    this.dropdownInicioAberto.set(false);
  }

  alternarDropdownInicio(event: Event): void {
    event.preventDefault();
    event.stopPropagation();
    this.dropdownInicioAberto.update((aberto) => !aberto);
  }

  alternarMenuMobile(): void {
    this.menuMobileAberto.update((aberto) => !aberto);
  }

  fecharMenuMobile(): void {
    this.menuMobileAberto.set(false);
    this.dropdownInicioAberto.set(false);
  }

  abrirCesta(): void {
    this.fecharMenuMobile();
    this.cestaService.abrirDrawer();
  }
}
