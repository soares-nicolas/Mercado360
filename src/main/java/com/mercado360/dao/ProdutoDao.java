package com.mercado360.dao;

import com.mercado360.exception.PersistenciaException;
import com.mercado360.model.Produto;
import java.util.List;
import java.util.Optional;

public interface ProdutoDao {
    Produto salvar(Produto produto) throws PersistenciaException;
    Optional<Produto> buscarPorId(Long id) throws PersistenciaException;
    List<Produto> listarTodos() throws PersistenciaException;
    List<Produto> listarPorBanca(Long bancaId) throws PersistenciaException;
    boolean atualizar(Produto produto) throws PersistenciaException;
    boolean remover(Long id) throws PersistenciaException;
}