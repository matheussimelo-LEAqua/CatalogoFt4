# AGENTS.md — FT4 Representações (Catálogo B2B e Pré-Pedidos)

## 1. Visão Geral do Projeto
Backend de uma plataforma **B2B de catálogo digital e pré-pedidos** para a **FT4 Representações**, empresa de representação comercial de peças de bicicleta que atende exclusivamente lojistas (não há venda direta ao consumidor final).

A operação representa **12 fábricas**, cada uma associada a uma linha/categoria de peças. Este sistema **não é um e-commerce tradicional**: não processa pagamentos, frete ou emissão fiscal. Seu papel é permitir que o lojista navegue por fábrica ou pesquise peças (por nome, código SKU ou especificações técnicas), monte sua cesta e envie o pré-pedido já estruturado e **agrupado por fábrica** para atendimento comercial via WhatsApp e e-mail, mantendo o histórico salvo em banco de dados.

## 2. Estrutura de Código e Convenções
- **Respeite integralmente a skill de estruturação de código ativa no ambiente** para organização de pacotes, camadas, nomenclatura de diretórios, estilo de DTOs, tratamento de exceções e documentação OpenAPI.
- Não introduza padrões estruturais alternativos que conflitem com essa skill.

## 3. Stack Tecnológica
- **Linguagem / Framework:** Java 21, Spring Boot, Maven
- **Persistência:** Spring Data JPA, Hibernate, PostgreSQL
- **Validação e Utilitários:** Bean Validation (`@Valid`, `@CNPJ` do Hibernate Validator), Lombok
- **Documentação e Testes:** Springdoc OpenAPI (Swagger), JUnit 5, Mockito

## 4. Domínio e Modelagem (Regras Inegociáveis)
O domínio da V1 é composto por exatamente **4 entidades**: `Fabrica`, `Produto`, `Pedido` e `ItemPedido`.

- **Fábricas são dados, não classes:** Nunca crie uma entidade ou tabela separada por fábrica/categoria. As 12 fábricas são registros na tabela `fabricas`.
- **Aggregate Root:** `Pedido` é o dono da relação com `ItemPedido` (`cascade = CascadeType.ALL`, `orphanRemoval = true`). **Não crie** `ItemPedidoRepository`, `ItemPedidoService` ou endpoints isolados para `ItemPedido`. Toda manipulação de itens acontece via métodos de domínio em `Pedido` (ex: `pedido.adicionarItem(produto, quantidade)`).
- **Cesta/Carrinho fora do backend:** Na V1, o carrinho vive exclusivamente no frontend (`localStorage`). O backend só recebe e persiste o pedido no momento do envio final.
- **Identificadores:** Todas as chaves primárias usam `Long` com `GenerationType.IDENTITY`. O identificador público de negócio do pedido é o campo único `protocolo` (ex: `FT4-2026-0001`).
- **Soft Delete obrigatório:** Fábricas e produtos possuem flags booleanas (`ativa` / `ativo`, padrão `true`). Nunca implemente exclusão física (`DELETE`) para entidades que podem estar referenciadas em pedidos históricos.
- **Unicidade de SKU por fábrica:** A tabela `produtos` deve possuir constraint composta `UNIQUE(fabrica_id, codigo_sku)`, pois fábricas distintas podem usar códigos internos iguais.
- **Campos preparados para evolução:** `Produto.preco`, `Produto.imagemUrl` e `ItemPedido.precoUnitario` existem desde a V1 como campos **opcionais (`nullable = true`)**. Sempre que `Produto.preco` estiver preenchido, `ItemPedido.precoUnitario` deve registrar o snapshot do valor no momento da criação do pedido.

## 5. Regras de Negócio da V1
- **Catálogo e Busca:**
  - Listagem de fábricas retorna apenas `ativa = true`, ordenadas por nome.
  - Busca de produtos retorna apenas itens com `produto.ativo = true` **e** `fabrica.ativa = true`.
  - A busca deve suportar filtro opcional por `fabricaId` (ou `slug`) e termo livre `q` (case-insensitive) cobrindo `nome`, `codigoSku` e `especificacoes`.
- **Criação e Agrupamento de Pedidos:**
  - Deve exigir ao menos 1 item com `quantidade >= 1`.
  - Deve validar que todos os produtos informados existem, estão ativos e pertencem a fábricas ativas.
  - Deve validar o CNPJ usando `@CNPJ` e persistir **apenas os 14 dígitos numéricos** (sem pontuação), preparando a base para futuras consultas de histórico agrupado por CNPJ.
  - Ao finalizar o pedido, o sistema deve persistir `Pedido` + `ItemPedido`, gerar o `protocolo` e **agrupar os itens por `Fabrica`** na resposta e nos textos formatados para WhatsApp e e-mail (uma seção por fábrica).

## 6. Fora de Escopo na V1 (Não Implementar Agora)
- Autenticação, login por CNPJ, Spring Security ou JWT (previsto para V2).
- Gateway de pagamento, cálculo de frete, controle de estoque em tempo real ou emissão de NF-e.
- Tabelas ou endpoints de carrinho de compras no backend.
- Parser automático de PDFs de catálogo dentro da API.

## 7. Guardrails Técnicos
- **Proibido `@Data` em `@Entity`:** Use `@Getter`, construtor `protected` sem argumentos exigido pelo JPA e construtores/métodos de domínio explícitos. Evite setters públicos genéricos que quebrem invariantes.
- **Fetch Strategy:** Todo `@ManyToOne` deve declarar explicitamente `fetch = FetchType.LAZY`. Evite consultas N+1 usando `JOIN FETCH` nas queries JPQL quando a relação for necessária na resposta (ex: listar produtos com sua fábrica ou formatar pedido agrupado por fábrica).
- **Coleções imutáveis na leitura:** Retorne `Collections.unmodifiableList(...)` em getters de coleções de entidades (ex: `Pedido.getItens()`).
- **Valores monetários:** Use exclusivamente `BigDecimal` (`precision = 12, scale = 2`). Nunca use `double` ou `float`.
- **Fronteira de API:** Entidades JPA nunca devem ser expostas diretamente em Controllers; utilize Java `record` para DTOs de entrada e saída.
- **Nomenclatura no banco:** Tabelas e colunas sempre em `snake_case`.
- **Verificação obrigatória:** Ao concluir qualquer etapa de implementação, execute `mvn test-compile` (e `mvn test` quando houver testes) e reporte claramente quaisquer falhas antes de encerrar.