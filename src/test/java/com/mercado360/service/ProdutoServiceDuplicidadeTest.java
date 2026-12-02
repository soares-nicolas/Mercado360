package com.mercado360.service;

import com.mercado360.dao.memory.BancaDaoMemoria;
import com.mercado360.dao.memory.ProdutoDaoMemoria;
import com.mercado360.exception.Mercado360Exception;
import com.mercado360.exception.ValidacaoException;
import com.mercado360.model.Banca;
import com.mercado360.model.Produto;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Verifica a regra de unicidade solicitada para o cadastro de produtos. */
class ProdutoServiceDuplicidadeTest {
    private ProdutoService produtos;
    private Banca bancaMaria;
    private Banca bancaJoao;

    @BeforeEach
    void preparar() throws Mercado360Exception {
        BancaDaoMemoria bancasDao = new BancaDaoMemoria();
        ProdutoDaoMemoria produtosDao = new ProdutoDaoMemoria();
        BancaService bancas = new BancaService(bancasDao, produtosDao);
        produtos = new ProdutoService(produtosDao, bancasDao);
        bancaMaria = bancas.cadastrar(new Banca("Dona Maria", "A-12", "Hortifruti"));
        bancaJoao = bancas.cadastrar(new Banca("Seu João", "B-03", "Mercearia"));
    }

    @Test
    void bloqueiaDuplicadoComLetrasAcentosOuEspacosDiferentes() throws Mercado360Exception {
        produtos.cadastrar(new Produto("Melancia", "Frutas", new BigDecimal("18.00"), bancaMaria));
        ValidacaoException erro = assertThrows(ValidacaoException.class,
                () -> produtos.cadastrar(new Produto("  MELÂNCIA  ", "Frutas", new BigDecimal("10.00"), bancaJoao)));
        assertTrue(erro.getMessage().contains("já está cadastrado"));
        assertEquals(1, produtos.listarTodos().size());
    }

    @Test
    void permiteEditarPrecoEBancaNoProdutoExistente() throws Mercado360Exception {
        Produto existente = produtos.cadastrar(new Produto("Melancia", "Frutas", new BigDecimal("18.00"), bancaMaria));
        produtos.atualizar(new Produto(existente.getId(), "Melancia", "Frutas", new BigDecimal("10.00"), bancaJoao));
        assertEquals(1, produtos.listarTodos().size());
        assertEquals(0, produtos.buscarPorId(existente.getId()).getPreco().compareTo(new BigDecimal("10.00")));
        assertEquals(bancaJoao.getId(), produtos.buscarPorId(existente.getId()).getBanca().getId());
    }

    @Test
    void naoPermiteRenomearParaNomeDeOutroProduto() throws Mercado360Exception {
        produtos.cadastrar(new Produto("Melancia", "Frutas", new BigDecimal("18.00"), bancaMaria));
        Produto banana = produtos.cadastrar(new Produto("Banana", "Frutas", new BigDecimal("5.00"), bancaMaria));
        assertThrows(ValidacaoException.class,
                () -> produtos.atualizar(new Produto(banana.getId(), "melancia", "Frutas", new BigDecimal("5.00"), bancaMaria)));
        assertEquals("Banana", produtos.buscarPorId(banana.getId()).getNome());
    }
}
