export interface AdminSessaoResponse {
  username: string;
  roles: string[];
}

export interface CriarFabricaRequest {
  nome: string;
  slug: string;
  categoriaResumo: string | null;
}

export interface CriarProdutoRequest {
  codigoSku: string;
  nome: string;
  especificacoes: string | null;
  preco: number | null;
  imagemUrl: string | null;
  fabricaId: number;
}

export interface FabricaResponse {
  id: number;
  nome: string;
  slug: string;
  categoriaResumo: string | null;
  ativa: boolean;
}

export interface ProdutoResponse {
  id: number;
  codigoSku: string;
  nome: string;
  especificacoes: string | null;
  preco: number | null;
  imagemUrl: string | null;
  ativo: boolean;
  fabricaId: number;
  fabricaNome: string;
  fabricaSlug: string;
}

export interface ItemPedidoRequest {
  produtoId: number;
  quantidade: number;
}

export interface CriarPedidoRequest {
  nomeLoja: string;
  cnpj: string;
  nomeComprador: string;
  whatsapp: string;
  observacoes: string | null;
  itens: ItemPedidoRequest[];
}

export interface ItemPedidoResponse {
  produtoId: number;
  codigoSku: string;
  produtoNome: string;
  quantidade: number;
  precoUnitario: number | null;
}

export interface GrupoFabricaPedidoResponse {
  fabricaId: number;
  fabricaNome: string;
  itens: ItemPedidoResponse[];
}

export interface PedidoResponse {
  id: number;
  protocolo: string;
  nomeLoja: string;
  cnpj: string;
  nomeComprador: string;
  whatsapp: string;
  observacoes: string | null;
  criadoEm: string;
  gruposPorFabrica: GrupoFabricaPedidoResponse[];
  mensagemWhatsapp: string;
}

export interface ErroResponse {
  status: number;
  mensagem: string;
  timestamp: string;
}

export interface ItemCesta {
  produtoId: number;
  codigoSku: string;
  nome: string;
  preco: number | null;
  imagemUrl: string | null;
  fabricaId: number;
  fabricaNome: string;
  fabricaSlug: string;
  quantidade: number;
}

export interface GrupoFabricaCesta {
  fabricaId: number;
  fabricaNome: string;
  itens: ItemCesta[];
}
