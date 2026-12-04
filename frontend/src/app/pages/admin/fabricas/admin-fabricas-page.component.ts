import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { CriarFabricaRequest, ErroResponse, FabricaResponse } from '../../../core/models/catalogo.models';
import { AdminApiService } from '../../../core/services/admin-api.service';
import { ToastService } from '../../../core/services/toast.service';
import { gerarSlug, naoEmBrancoValidator } from '../../../core/utils/formatters';
import { ConfirmDialogComponent } from '../../../shared/components/confirm-dialog/confirm-dialog.component';

type FiltroStatus = 'todas' | 'ativas' | 'inativas';

@Component({
  selector: 'ft4-admin-fabricas-page',
  standalone: true,
  imports: [ReactiveFormsModule, FormsModule, ConfirmDialogComponent],
  templateUrl: './admin-fabricas-page.component.html',
  styleUrl: './admin-fabricas-page.component.scss',
})
export class AdminFabricasPageComponent implements OnInit {
  private readonly adminApi = inject(AdminApiService);
  private readonly toastService = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly carregando = signal(true);
  readonly erroLista = signal<string | null>(null);

  readonly busca = signal('');
  readonly filtroStatus = signal<FiltroStatus>('todas');

  readonly drawerAberto = signal(false);
  readonly salvando = signal(false);
  readonly erroForm = signal<string | null>(null);
  private slugEditadoManualmente = false;

  readonly fabricaParaDesativar = signal<FabricaResponse | null>(null);
  readonly processandoStatusId = signal<number | null>(null);

  readonly fabricaForm = this.fb.nonNullable.group({
    nome: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(120)]],
    slug: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(120)]],
    categoriaResumo: ['', [Validators.maxLength(255)]],
  });

  readonly fabricasFiltradas = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const status = this.filtroStatus();

    return this.fabricas().filter((f) => {
      if (status === 'ativas' && !f.ativa) return false;
      if (status === 'inativas' && f.ativa) return false;
      if (!termo) return true;
      return (
        f.nome.toLowerCase().includes(termo) ||
        f.slug.toLowerCase().includes(termo) ||
        (f.categoriaResumo?.toLowerCase().includes(termo) ?? false) ||
        String(f.id) === termo
      );
    });
  });

  ngOnInit(): void {
    this.carregarFabricas();
    if (this.route.snapshot.queryParamMap.get('novo') === '1') {
      this.abrirDrawer();
    }
  }

  carregarFabricas(): void {
    this.carregando.set(true);
    this.erroLista.set(null);

    this.adminApi
      .listarFabricas()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => {
          this.fabricas.set(lista);
          this.carregando.set(false);
        },
        error: () => {
          this.erroLista.set('Não foi possível carregar as fábricas.');
          this.carregando.set(false);
        },
      });
  }

  abrirDrawer(): void {
    this.erroForm.set(null);
    this.slugEditadoManualmente = false;
    this.fabricaForm.reset({ nome: '', slug: '', categoriaResumo: '' });
    this.drawerAberto.set(true);
  }

  fecharDrawer(): void {
    if (!this.salvando()) {
      this.drawerAberto.set(false);
    }
  }

  aoDigitarNome(): void {
    if (!this.slugEditadoManualmente) {
      const nome = this.fabricaForm.controls.nome.value;
      this.fabricaForm.controls.slug.setValue(gerarSlug(nome), { emitEvent: false });
    }
  }

  aoEditarSlugManualmente(): void {
    this.slugEditadoManualmente = true;
  }

  criarFabrica(): void {
    this.erroForm.set(null);

    if (this.fabricaForm.invalid) {
      this.fabricaForm.markAllAsTouched();
      return;
    }

    const { nome, slug, categoriaResumo } = this.fabricaForm.getRawValue();
    const resumoLimpo = categoriaResumo.trim();

    const payload: CriarFabricaRequest = {
      nome: nome.trim(),
      slug: gerarSlug(slug),
      categoriaResumo: resumoLimpo.length > 0 ? resumoLimpo : null,
    };

    if (!payload.slug) {
      this.erroForm.set('Informe um slug válido contendo letras ou números.');
      return;
    }

    this.salvando.set(true);

    this.adminApi
      .criarFabrica(payload)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (criada) => {
          this.salvando.set(false);
          this.drawerAberto.set(false);
          this.toastService.success('Fábrica cadastrada', `${criada.nome} adicionada ao catálogo.`);
          this.carregarFabricas();
        },
        error: (err: HttpErrorResponse) => {
          this.salvando.set(false);
          this.erroForm.set(this.extrairMensagemErro(err, 'Erro ao cadastrar fábrica.'));
        },
      });
  }

  solicitarDesativacao(fabrica: FabricaResponse): void {
    this.fabricaParaDesativar.set(fabrica);
  }

  cancelarDesativacao(): void {
    if (this.processandoStatusId() === null) {
      this.fabricaParaDesativar.set(null);
    }
  }

  confirmarDesativacao(): void {
    const alvo = this.fabricaParaDesativar();
    if (!alvo) {
      return;
    }

    this.processandoStatusId.set(alvo.id);

    this.adminApi
      .desativarFabrica(alvo.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.processandoStatusId.set(null);
          this.fabricaParaDesativar.set(null);
          this.toastService.info('Fábrica desativada', `${alvo.nome} foi ocultada do catálogo público.`);
          this.carregarFabricas();
        },
        error: (err: HttpErrorResponse) => {
          this.processandoStatusId.set(null);
          this.fabricaParaDesativar.set(null);
          this.toastService.error(
            'Erro ao desativar',
            this.extrairMensagemErro(err, 'Não foi possível desativar a fábrica.')
          );
        },
      });
  }

  ativarFabrica(fabrica: FabricaResponse): void {
    this.processandoStatusId.set(fabrica.id);

    this.adminApi
      .ativarFabrica(fabrica.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: () => {
          this.processandoStatusId.set(null);
          this.toastService.success('Fábrica ativada', `${fabrica.nome} voltou ao catálogo público.`);
          this.carregarFabricas();
        },
        error: (err: HttpErrorResponse) => {
          this.processandoStatusId.set(null);
          this.toastService.error(
            'Erro ao ativar',
            this.extrairMensagemErro(err, 'Não foi possível ativar a fábrica.')
          );
        },
      });
  }

  private extrairMensagemErro(err: HttpErrorResponse, fallback: string): string {
    const body = err.error as Partial<ErroResponse> | null;
    if (body && typeof body === 'object' && typeof body.mensagem === 'string' && body.mensagem) {
      return body.mensagem;
    }
    return fallback;
  }
}
