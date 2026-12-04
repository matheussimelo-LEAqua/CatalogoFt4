import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AdminAuthService } from '../../../core/services/admin-auth.service';
import { ToastService } from '../../../core/services/toast.service';

@Component({
  selector: 'ft4-admin-shell',
  standalone: true,
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './admin-shell.component.html',
  styleUrl: './admin-shell.component.scss',
})
export class AdminShellComponent {
  readonly authService = inject(AdminAuthService);
  private readonly toastService = inject(ToastService);

  readonly sidebarMobileAberta = signal(false);

  alternarSidebar(): void {
    this.sidebarMobileAberta.update((v) => !v);
  }

  fecharSidebar(): void {
    this.sidebarMobileAberta.set(false);
  }

  sair(): void {
    this.fecharSidebar();
    this.toastService.info('Sessão encerrada', 'Você saiu da Área Administrativa FT4.');
    this.authService.logout(true);
  }
}
