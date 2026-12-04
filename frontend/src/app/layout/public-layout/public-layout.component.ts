import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FooterComponent } from '../footer/footer.component';
import { HeaderComponent } from '../header/header.component';
import { CestaDrawerComponent } from '../../shared/components/cesta-drawer/cesta-drawer.component';
import { ScrollProgressComponent } from '../../shared/components/scroll-progress/scroll-progress.component';

@Component({
  selector: 'ft4-public-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    ScrollProgressComponent,
    HeaderComponent,
    FooterComponent,
    CestaDrawerComponent,
  ],
  template: `
    <div class="public-shell">
      <ft4-scroll-progress />
      <ft4-header />
      <main class="public-main">
        <router-outlet />
      </main>
      <ft4-footer />
      <ft4-cesta-drawer />
    </div>
  `,
  styles: [
    `
      .public-shell {
        min-height: 100vh;
        display: flex;
        flex-direction: column;
        background-color: var(--bg-canvas);
      }

      .public-main {
        flex: 1;
        padding-top: var(--header-height);
      }
    `,
  ],
})
export class PublicLayoutComponent {}
