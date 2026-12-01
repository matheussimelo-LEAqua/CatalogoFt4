package com.devmatheusmelo.catalogoft4.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fabricas")
@Getter
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
public class Fabrica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, unique = true, length = 120)
    private String slug;

    @Column(length = 255)
    private String categoriaResumo;

    @Column(nullable = false)
    private boolean ativa = true;

    public Fabrica(String nome, String slug, String categoriaResumo) {
        this.nome = nome;
        this.slug = slug;
        this.categoriaResumo = categoriaResumo;
    }

    public void ativar() {
        this.ativa = true;
    }

    public void desativar() {
        this.ativa = false;
    }

    public void atualizarDados(String nome, String slug, String categoriaResumo) {
        this.nome = nome;
        this.slug = slug;
        this.categoriaResumo = categoriaResumo;
    }
}
