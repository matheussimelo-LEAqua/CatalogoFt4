import { Routes } from '@angular/router';
import { CatalogoPageComponent } from './pages/catalogo/catalogo-page.component';
import { FinalizarPedidoPageComponent } from './pages/finalizar-pedido/finalizar-pedido-page.component';
import { HomePageComponent } from './pages/home/home-page.component';

export const routes: Routes = [
  {
    path: '',
    component: HomePageComponent,
    title: 'FT4 Representações — Catálogo B2B de Peças de Bicicleta',
  },
  {
    path: 'catalogo',
    component: CatalogoPageComponent,
    title: 'Catálogo — FT4 Representações',
  },
  {
    path: 'finalizar-pedido',
    component: FinalizarPedidoPageComponent,
    title: 'Finalizar Pré-Pedido — FT4 Representações',
  },
  {
    path: '**',
    redirectTo: '',
  },
];
