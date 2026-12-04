import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AdminAuthService } from '../../../core/services/admin-auth.service';
import { ToastService } from '../../../core/services/toast.service';
import { naoEmBrancoValidator } from '../../../core/utils/formatters';

@Component({
  selector: 'ft4-admin-login-page',
  standalone: true,
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './admin-login-page.component.html',
  styleUrl: './admin-login-page.component.scss',
})
export class AdminLoginPageComponent implements OnInit {
  private readonly authService = inject(AdminAuthService);
  private readonly toastService = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly autenticando = signal(false);
  readonly erroLogin = signal<string | null>(null);
  readonly mostrarSenha = signal(false);

  readonly loginForm = this.fb.nonNullable.group({
    username: ['', [Validators.required, naoEmBrancoValidator()]],
    password: ['', [Validators.required]],
  });

  ngOnInit(): void {
    if (this.authService.isAuthenticated()) {
      void this.router.navigate(['/admin']);
    }
  }

  entrar(): void {
    this.erroLogin.set(null);

    if (this.loginForm.invalid) {
      this.loginForm.markAllAsTouched();
      return;
    }

    const { username, password } = this.loginForm.getRawValue();
    this.autenticando.set(true);

    this.authService
      .login(username, password)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (sessao) => {
          this.autenticando.set(false);
          this.toastService.success('Acesso autorizado', `Bem-vindo ao painel FT4, ${sessao.username}.`);
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl') || '/admin';
          void this.router.navigateByUrl(returnUrl.startsWith('/admin') ? returnUrl : '/admin');
        },
        error: (err: HttpErrorResponse) => {
          this.autenticando.set(false);
          if (err.status === 401 || err.status === 403) {
            this.erroLogin.set('Usuário ou senha inválidos. Verifique as credenciais administrativas.');
          } else {
            this.erroLogin.set(
              'Não foi possível conectar ao servidor da API. Verifique se o backend está em execução.'
            );
          }
        },
      });
  }

  alternarSenha(): void {
    this.mostrarSenha.update((v) => !v);
  }
}
