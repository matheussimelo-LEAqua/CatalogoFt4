import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { FooterComponent } from './layout/footer/footer.component';
import { HeaderComponent } from './layout/header/header.component';
import { CestaDrawerComponent } from './shared/components/cesta-drawer/cesta-drawer.component';

@Component({
  selector: 'ft4-root',
  standalone: true,
  imports: [RouterOutlet, HeaderComponent, FooterComponent, CestaDrawerComponent],
  templateUrl: './app.component.html',
  styleUrl: './app.component.scss',
})
export class AppComponent {}
