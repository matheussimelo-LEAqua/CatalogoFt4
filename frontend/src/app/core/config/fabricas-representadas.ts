/**
 * Lista oficial das 15 indústrias representadas pela FT4 Representações.
 *
 * Para exibir as logos reais:
 * Salve os arquivos PNG em `frontend/public/images/fabricas/<slug>.png`.
 * Enquanto a logo de uma fábrica não existir na pasta, o card exibe
 * automaticamente o badge quadrado com a `sigla` como fallback visual.
 */
export interface FabricaRepresentada {
  readonly slug: string;
  readonly nome: string;
  readonly sigla: string;
  readonly regiao: string;
  readonly logo?: string;
}

export const FABRICAS_REPRESENTADAS: readonly FabricaRepresentada[] = [
  {
    slug: 'belumi',
    nome: 'Belumi',
    sigla: 'BL',
    regiao: 'PE • PB • RN • CE',
    logo: '/images/fabricas/belumi.jpeg',
  },
  {
    slug: 'cairu',
    nome: 'Cairu',
    sigla: 'CR',
    regiao: 'Todo o Nordeste',
    logo: '/images/fabricas/cairu.png',
  },
  {
    slug: 'carrera',
    nome: 'Carrera',
    sigla: 'CA',
    regiao: 'PE • PB • RN • CE • PI • MA • AL',
    logo: '/images/fabricas/carrera.png',
  },
  {
    slug: 'cinborg-pneus',
    nome: 'Cinborg Pneus',
    sigla: 'CP',
    regiao: 'Consulte região',
    logo: '/images/fabricas/cinborg-pneus.png',
  },
  {
    slug: 'ecos',
    nome: 'Ecos',
    sigla: 'EC',
    regiao: 'PE • PB • RN • CE • PI • MA',
    logo: '/images/fabricas/ecos.jpeg',
  },
  {
    slug: 'emtecorp',
    nome: 'Emtecorp',
    sigla: 'EM',
    regiao: 'Consulte região',
    logo: '/images/fabricas/emtecorp.jpeg',
  },
  {
    slug: 'hs',
    nome: 'HS Bike',
    sigla: 'HS',
    regiao: 'PE • PB • RN • CE • PI • MA',
    logo: '/images/fabricas/hs.jpeg',
  },
  {
    slug: 'jks',
    nome: 'JKS',
    sigla: 'JK',
    regiao: 'PE • PB • RN • CE • PI • MA',
    logo: '/images/fabricas/jks.png',
  },
  {
    slug: 'monaco',
    nome: 'Mônaco',
    sigla: 'MN',
    regiao: 'Consulte região',
    logo: '/images/fabricas/monaco.png',
  },
  {
    slug: 'nathor',
    nome: 'Nathor',
    sigla: 'NT',
    regiao: 'PE • PB • RN • CE • PI • MA • AL',
    logo: '/images/fabricas/nathor.png',
  },
  {
    slug: 'ocidente',
    nome: 'Ocidente',
    sigla: 'OC',
    regiao: 'Consulte região',
  },
  {
    slug: 'rad7',
    nome: 'RAD7',
    sigla: 'R7',
    regiao: 'Consulte região',
    logo: '/images/fabricas/rad7.png',
  },
  {
    slug: 'samy',
    nome: 'Samy',
    sigla: 'SM',
    regiao: 'PE • PB • RN • CE • PI • MA • AL',
    logo: '/images/fabricas/samy.png',
  },
  {
    slug: 'vulcaflex',
    nome: 'Vulcaflex',
    sigla: 'VF',
    regiao: 'PE • PB • RN • CE',
    logo: '/images/fabricas/vulcaflex.jpeg',
  },
  {
    slug: 'wester',
    nome: 'Wester',
    sigla: 'WS',
    regiao: 'PE • PB • RN • CE • PI • MA',
    logo: '/images/fabricas/wester.jpeg',
  },
];
