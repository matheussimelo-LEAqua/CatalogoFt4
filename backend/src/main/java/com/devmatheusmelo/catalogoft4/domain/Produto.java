package com.devmatheusmelo.catalogoft4.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "produtos",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_produtos_fabrica_codigo_sku",
                columnNames = {"fabrica_id", "codigo_sku"}
        )
)
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String codigoSku;

    @Column(nullable = false, length = 180)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String especificacoes;

    @Column(precision = 12, scale = 2)
    private BigDecimal preco;

    @Column(length = 500)
    private String imagemUrl;

    @Column(nullable = false)
    private boolean ativo = true;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "fabrica_id", nullable = false)
    private Fabrica fabrica;

    public Produto(
            String codigoSku,
            String nome,
            String especificacoes,
            BigDecimal preco,
            String imagemUrl,
            Fabrica fabrica
    ) {
        this.codigoSku = codigoSku;
        this.nome = nome;
        this.especificacoes = especificacoes;
        this.preco = preco;
        this.imagemUrl = imagemUrl;
        this.fabrica = fabrica;
    }

    public void ativar() {
        this.ativo = true;
    }

    public void desativar() {
        this.ativo = false;
    }
}
