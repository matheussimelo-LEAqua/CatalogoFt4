/**
 * Lista centralizada de lojistas e oficinas atendidos pela FT4 Representações.
 *
 * Para exibir logos reais:
 * 1. Adicione os arquivos PNG ou SVG em `frontend/public/images/clientes/`.
 * 2. Preencha o campo `logoUrl` com o caminho público (ex.: `'/images/clientes/pedal-forte.svg'`).
 *
 * Enquanto `logoUrl` não for informada, a seção "Clientes FT4" exibe um
 * placeholder editorial minimalista com monograma e nome da loja.
 */
export interface ClienteFt4 {
  readonly id: string;
  readonly nome: string;
  readonly cidade?: string;
  readonly logoUrl?: string;
}

export const CLIENTES_FT4: readonly ClienteFt4[] = [
  {
    id: 'pedal-forte',
    nome: 'Pedal Forte Bike Shop',
    cidade: 'Recife, PE',
  },
  {
    id: 'ciclo-norte',
    nome: 'Ciclo Norte Oficina',
    cidade: 'Caruaru, PE',
  },
  {
    id: 'rota-livre',
    nome: 'Rota Livre Bicicletaria',
    cidade: 'João Pessoa, PB',
  },
  {
    id: 'veloce-bike',
    nome: 'Veloce Bike Center',
    cidade: 'Maceió, AL',
  },
  {
    id: 'trilha-sul',
    nome: 'Trilha Sul Bike Store',
    cidade: 'Fortaleza, CE',
  },
  {
    id: 'giro-tecnico',
    nome: 'Oficina Giro Técnico',
    cidade: 'Natal, RN',
  },
  {
    id: 'ponto-ciclista',
    nome: 'Ponto do Ciclista',
    cidade: 'Salvador, BA',
  },
  {
    id: 'apex-bike',
    nome: 'Apex Bike & Service',
    cidade: 'Aracaju, SE',
  },
];
