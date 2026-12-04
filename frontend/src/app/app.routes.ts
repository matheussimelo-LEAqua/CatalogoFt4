import { Routes } from '@angular/router';
import { adminAuthGuard } from './core/guards/admin-auth.guard';
import { PublicLayoutComponent } from './layout/public-layout/public-layout.component';
import { CatalogoPageComponent } from './pages/catalogo/catalogo-page.component';
import { FabricasPageComponent } from './pages/fabricas/fabricas-page.component';
import { FinalizarPedidoPageComponent } from './pages/finalizar-pedido/finalizar-pedido-page.component';
import { HomePageComponent } from './pages/home/home-page.component';
import { SobrePageComponent } from './pages/sobre/sobre-page.component';

export const routes: Routes = [
  {
    path: 'admin/login',
    loadComponent: () =>
      import('./pages/admin/login/admin-login-page.component').then(
        (m) => m.AdminLoginPageComponent
      ),
    title: 'Login ADM - FT4 Representações',
  },
  {
    path: 'admin',
    loadComponent: () =>
      import('./pages/admin/shell/admin-shell.component').then((m) => m.AdminShellComponent),
    canActivate: [adminAuthGuard],
    children: [
      {
        path: '',
        loadComponent: () =>
          import('./pages/admin/overview/admin-overview-page.component').then(
            (m) => m.AdminOverviewPageComponent
          ),
        title: 'Visão Geral ADM - FT4 Representações',
      },
      {
        path: 'fabricas',
        loadComponent: () =>
          import('./pages/admin/fabricas/admin-fabricas-page.component').then(
            (m) => m.AdminFabricasPageComponent
          ),
        title: 'Gestão de Fábricas - FT4 ADM',
      },
      {
        path: 'produtos',
        loadComponent: () =>
          import('./pages/admin/produtos/admin-produtos-page.component').then(
            (m) => m.AdminProdutosPageComponent
          ),
        title: 'Gestão de Produtos - FT4 ADM',
      },
      {
        path: 'pedidos',
        loadComponent: () =>
          import('./pages/admin/pedidos/admin-pedidos-page.component').then(
            (m) => m.AdminPedidosPageComponent
          ),
        title: 'Consulta de Pedidos - FT4 ADM',
      },
    ],
  },
  {
    path: '',
    component: PublicLayoutComponent,
    children: [
      {
        path: '',
        component: HomePageComponent,
        title: 'FT4 Representações - Catálogo de Peças de Bicicleta',
      },
      {
        path: 'catalogo',
        component: CatalogoPageComponent,
        title: 'Catálogo - FT4 Representações',
      },
      {
        path: 'fabricas',
        component: FabricasPageComponent,
        title: 'Fábricas Representadas - FT4 Representações',
      },
      {
        path: 'fabricas/:slug',
        component: CatalogoPageComponent,
        title: 'Fábrica - Catálogo FT4 Representações',
      },
      {
        path: 'sobre',
        component: SobrePageComponent,
        title: 'Sobre - FT4 Representações',
      },
      {
        path: 'pedido',
        component: FinalizarPedidoPageComponent,
        title: 'Pedido - FT4 Representações',
      },
      {
        path: 'pre-pedido',
        redirectTo: 'pedido',
        pathMatch: 'full',
      },
      {
        path: 'finalizar-pedido',
        redirectTo: 'pedido',
        pathMatch: 'full',
      },
    ],
  },
  {
    path: '**',
    redirectTo: '',
  },
];
