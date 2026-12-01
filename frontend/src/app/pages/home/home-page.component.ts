import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { environment } from '../../../environments/environment';
import { FabricaResponse } from '../../core/models/catalogo.models';
import { CatalogoService } from '../../core/services/catalogo.service';
import { naoEmBrancoValidator } from '../../core/utils/formatters';

@Component({
  selector: 'ft4-home-page',
  standalone: true,
  imports: [RouterLink, ReactiveFormsModule],
  templateUrl: './home-page.component.html',
  styleUrl: './home-page.component.scss',
})
export class HomePageComponent implements OnInit {
  private readonly catalogoService = inject(CatalogoService);
  private readonly fb = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly fabricas = signal<FabricaResponse[]>([]);
  readonly carregandoFabricas = signal(true);
  readonly erroFabricas = signal<string | null>(null);
  readonly contatoEnviado = signal(false);

  readonly emailComercial = environment.emailComercial;
  readonly whatsappDisplay = environment.whatsappDisplay;
  readonly whatsappBaseUrl = `https://wa.me/${environment.whatsappFt4}`;
  readonly skeletonItens = [1, 2, 3, 4, 5, 6];

  readonly contatoForm = this.fb.nonNullable.group({
    nomeLoja: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(120)]],
    nomeContato: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(100)]],
    mensagem: ['', [Validators.required, naoEmBrancoValidator(), Validators.maxLength(400)]],
  });

  ngOnInit(): void {
    this.carregarFabricas();
  }

  carregarFabricas(): void {
    this.carregandoFabricas.set(true);
    this.erroFabricas.set(null);

    this.catalogoService
      .listarFabricas()
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (lista) => {
          this.fabricas.set(lista);
          this.carregandoFabricas.set(false);
        },
        error: () => {
          this.erroFabricas.set(
            'Não foi possível carregar as fábricas representadas no momento. Verifique se o servidor está ativo.'
          );
          this.carregandoFabricas.set(false);
        },
      });
  }

  enviarContatoWhatsapp(): void {
    if (this.contatoForm.invalid) {
      this.contatoForm.markAllAsTouched();
      return;
    }

    const { nomeLoja, nomeContato, mensagem } = this.contatoForm.getRawValue();
    const texto = [
      'Olá, equipe FT4 Representações!',
      `Loja: ${nomeLoja.trim()}`,
      `Contato: ${nomeContato.trim()}`,
      `Mensagem: ${mensagem.trim()}`,
    ].join('\n');

    const url = `${this.whatsappBaseUrl}?text=${encodeURIComponent(texto)}`;
    window.open(url, '_blank', 'noopener,noreferrer');
    this.contatoEnviado.set(true);
    this.contatoForm.reset();
  }
}
