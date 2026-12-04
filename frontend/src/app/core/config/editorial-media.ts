/**
 * Referências centralizadas de mídia editorial da FT4 Representações.
 * Facilita substituição futura por fotografias proprietárias sem alterar templates.
 */
export interface MidiaEditorial {
  readonly src: string;
  readonly alt: string;
}

export interface VitrinePecaEditorial {
  readonly id: string;
  readonly nome: string;
  readonly imagemUrl: string;
}

export const EDITORIAL_MEDIA = {
  logoFt4: {
    src: '/images/logo-ft4.png',
    alt: 'Logo FT4 Representações',
  },
  heroBike: {
    src: '/images/hero-bike-parts.jpg',
    alt: 'Componentes mecânicos de alta performance para bicicletas - FT4 Representações',
  },
  aboutWorkshop: {
    src: '/images/sobre-ft4.jpg',
    alt: 'Atendimento técnico especializado e representação comercial FT4',
  },
  bannerWorkshop: {
    src: '/images/hero-bike-parts.jpg',
    alt: 'Oficina técnica e componentes de ciclismo',
  },
} as const;

export const VITRINE_PECAS_EDITORIAL: readonly VitrinePecaEditorial[] = [
  {
    id: 'editorial-cassete-12v',
    nome: 'Cassete 12 Velocidades 11-50D',
    imagemUrl: '/images/pecas/cassete-12v.jpg',
  },
  {
    id: 'editorial-cambio-traseiro',
    nome: 'Câmbio Traseiro Shadow 12v',
    imagemUrl: '/images/pecas/cambio-traseiro.jpg',
  },
  {
    id: 'editorial-pedivela-integrado',
    nome: 'Pedivela Integrado Coroa Única 34D',
    imagemUrl: '/images/pecas/pedivela-integrado.jpg',
  },
  {
    id: 'editorial-freio-hidraulico',
    nome: 'Conjunto Freio a Disco Hidráulico',
    imagemUrl: '/images/pecas/freio-hidraulico.jpg',
  },
  {
    id: 'editorial-rotor-disco',
    nome: 'Rotor de Freio Inox 160mm',
    imagemUrl: '/images/pecas/rotor-disco.jpg',
  },
  {
    id: 'editorial-corrente-12v',
    nome: 'Corrente 12 Velocidades Cromada',
    imagemUrl: '/images/pecas/corrente-12v.jpg',
  },
  {
    id: 'editorial-cubo-boost',
    nome: 'Cubo Traseiro Alumínio CNC Boost',
    imagemUrl: '/images/pecas/cubo-boost.jpg',
  },
];

const GALERIA_EDITORIAL_FABRICAS: readonly string[] = [
  '/images/hero-bike-parts.jpg',
  '/images/sobre-ft4.jpg',
  '/images/pecas/cassete-12v.jpg',
  '/images/pecas/cambio-traseiro.jpg',
  '/images/pecas/pedivela-integrado.jpg',
  '/images/pecas/freio-hidraulico.jpg',
  '/images/pecas/rotor-disco.jpg',
  '/images/pecas/corrente-12v.jpg',
  '/images/pecas/cubo-boost.jpg',
];

export const FABRICA_MEDIA_POR_SLUG: Readonly<Record<string, string>> = {};

export function obterMidiaFabrica(slug: string, nome: string, indice: number): MidiaEditorial {
  const imagemPorSlug = FABRICA_MEDIA_POR_SLUG[slug];
  const src =
    imagemPorSlug ??
    GALERIA_EDITORIAL_FABRICAS[Math.abs(indice) % GALERIA_EDITORIAL_FABRICAS.length];

  return {
    src,
    alt: `Linha de peças da fábrica ${nome}`,
  };
}
