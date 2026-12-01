package com.devmatheusmelo.catalogoft4;

import com.devmatheusmelo.catalogoft4.domain.Fabrica;
import com.devmatheusmelo.catalogoft4.domain.Produto;
import java.lang.reflect.Field;
import java.math.BigDecimal;

public final class TestFixtures {

    private TestFixtures() {
    }

    public static Fabrica fabrica(Long id, String nome, String slug) {
        Fabrica fabrica = new Fabrica(nome, slug, "Componentes de bicicleta");
        setId(fabrica, id);
        return fabrica;
    }

    public static Produto produto(Long id, Fabrica fabrica, String sku, String nome, BigDecimal preco) {
        Produto produto = new Produto(sku, nome, "Especificação técnica", preco, null, fabrica);
        setId(produto, id);
        return produto;
    }

    public static void setId(Object target, Long id) {
        try {
            Field field = target.getClass().getDeclaredField("id");
            field.setAccessible(true);
            field.set(target, id);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
