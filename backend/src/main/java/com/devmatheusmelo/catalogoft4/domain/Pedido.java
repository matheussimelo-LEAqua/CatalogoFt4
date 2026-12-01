package com.devmatheusmelo.catalogoft4.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "pedidos")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String protocolo;

    @Column(nullable = false, length = 150)
    private String nomeLoja;

    @Column(nullable = false, length = 14)
    private String cnpj;

    @Column(nullable = false, length = 120)
    private String nomeComprador;

    @Column(nullable = false, length = 20)
    private String whatsapp;

    @Column(length = 500)
    private String observacoes;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private final List<ItemPedido> itens = new ArrayList<>();

    public Pedido(
            String protocolo,
            String nomeLoja,
            String cnpj,
            String nomeComprador,
            String whatsapp,
            String observacoes,
            LocalDateTime criadoEm
    ) {
        this.protocolo = protocolo;
        this.nomeLoja = nomeLoja;
        this.cnpj = cnpj;
        this.nomeComprador = nomeComprador;
        this.whatsapp = whatsapp;
        this.observacoes = observacoes;
        this.criadoEm = criadoEm;
    }

    public void adicionarItem(Produto produto, Integer quantidade) {
        if (produto == null) {
            throw new IllegalArgumentException("Produto é obrigatório");
        }
        if (quantidade == null || quantidade <= 0) {
            throw new IllegalArgumentException("Quantidade deve ser maior que zero");
        }

        itens.add(new ItemPedido(this, produto, quantidade, produto.getPreco()));
    }

    public List<ItemPedido> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
