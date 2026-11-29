package com.mercado360.dao;

import com.mercado360.exception.PersistenciaException;
import com.mercado360.model.Banca;
import java.util.List;
import java.util.Optional;

public interface BancaDao {
    Banca salvar(Banca banca) throws PersistenciaException;
    Optional<Banca> buscarPorId(Long id) throws PersistenciaException;
    List<Banca> listarTodas() throws PersistenciaException;
    boolean atualizar(Banca banca) throws PersistenciaException;
    boolean remover(Long id) throws PersistenciaException;
}