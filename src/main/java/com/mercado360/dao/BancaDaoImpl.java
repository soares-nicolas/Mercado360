package com.mercado360.dao;

import com.mercado360.config.ConnectionFactory;
import com.mercado360.exception.PersistenciaException;
import com.mercado360.model.Banca;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Implementação JDBC de BancaDao (PostgreSQL). SQL escrito à mão, sem ORM. */
public class BancaDaoImpl implements BancaDao {

    @Override
    public Banca inserir(Banca banca) throws PersistenciaException {
        String sql = "INSERT INTO banca (nome, numero, setor) VALUES (?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, banca.getNome());
            stmt.setString(2, banca.getNumero());
            stmt.setString(3, banca.getSetor());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    banca.setId(rs.getLong("id")); // id gerado pelo banco
                }
            }
            return banca;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar banca no banco de dados", e);
        }
    }

    @Override
    public void atualizar(Banca banca) throws PersistenciaException {
        String sql = "UPDATE banca SET nome = ?, numero = ?, setor = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, banca.getNome());
            stmt.setString(2, banca.getNumero());
            stmt.setString(3, banca.getSetor());
            stmt.setLong(4, banca.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar banca ID: " + banca.getId(), e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM banca WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir banca ID: " + id, e);
        }
    }

    @Override
    public Optional<Banca> buscarPorId(Long id) throws PersistenciaException {
        String sql = "SELECT id, nome, numero, setor FROM banca WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearBanca(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar banca por ID: " + id, e);
        }
    }

    @Override
    public List<Banca> listarTodos() throws PersistenciaException {
        String sql = "SELECT id, nome, numero, setor FROM banca ORDER BY id";
        List<Banca> bancas = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                bancas.add(mapearBanca(rs));
            }
            return bancas;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar bancas", e);
        }
    }

    /** Converte uma linha do ResultSet em objeto Banca. */
    private Banca mapearBanca(ResultSet rs) throws SQLException {
        Banca banca = new Banca();
        banca.setId(rs.getLong("id"));
        banca.setNome(rs.getString("nome"));
        banca.setNumero(rs.getString("numero"));
        banca.setSetor(rs.getString("setor"));
        return banca;
    }
}