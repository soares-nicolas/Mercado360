package com.mercado360.dao;

import com.mercado360.config.ConnectionFactory;
import com.mercado360.exception.PersistenciaException;
import com.mercado360.model.Banca;
import com.mercado360.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoDaoImpl implements ProdutoDao {

    @Override
    public Produto salvar(Produto produto) throws PersistenciaException {
        String sql = "INSERT INTO produto (nome, categoria, preco, banca_id) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getCategoria());
            stmt.setBigDecimal(3, produto.getPreco());
            stmt.setLong(4, produto.getBanca().getId());
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    produto.setId(rs.getLong("id"));
                }
            }
            return produto;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao salvar produto no banco de dados", e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) throws PersistenciaException {
        String sql = """
                SELECT p.id, p.nome, p.categoria, p.preco, p.banca_id, b.nome AS banca_nome
                FROM produto p
                INNER JOIN banca b ON b.id = p.banca_id
                WHERE p.id = ?
                """;
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearProduto(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar produto por ID: " + id, e);
        }
    }

    @Override
    public List<Produto> listarTodos() throws PersistenciaException {
        String sql = """
                SELECT p.id, p.nome, p.categoria, p.preco, p.banca_id, b.nome AS banca_nome
                FROM produto p
                INNER JOIN banca b ON b.id = p.banca_id
                ORDER BY p.id
                """;
        List<Produto> produtos = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                produtos.add(mapearProduto(rs));
            }
            return produtos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos", e);
        }
    }

    @Override
    public List<Produto> listarPorBanca(Long bancaId) throws PersistenciaException {
        String sql = """
                SELECT p.id, p.nome, p.categoria, p.preco, p.banca_id, b.nome AS banca_nome
                FROM produto p
                INNER JOIN banca b ON b.id = p.banca_id
                WHERE p.banca_id = ?
                ORDER BY p.id
                """;
        List<Produto> produtos = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, bancaId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produtos.add(mapearProduto(rs));
                }
            }
            return produtos;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar produtos da banca ID: " + bancaId, e);
        }
    }

    @Override
    public boolean atualizar(Produto produto) throws PersistenciaException {
        String sql = "UPDATE produto SET nome = ?, categoria = ?, preco = ?, banca_id = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getCategoria());
            stmt.setBigDecimal(3, produto.getPreco());
            stmt.setLong(4, produto.getBanca().getId());
            stmt.setLong(5, produto.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar produto ID: " + produto.getId(), e);
        }
    }

    @Override
    public boolean remover(Long id) throws PersistenciaException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover produto ID: " + id, e);
        }
    }

    private Produto mapearProduto(ResultSet rs) throws SQLException {
        Banca banca = new Banca();
        banca.setId(rs.getLong("banca_id"));
        banca.setNome(rs.getString("banca_nome"));

        Produto produto = new Produto();
        produto.setId(rs.getLong("id"));
        produto.setNome(rs.getString("nome"));
        produto.setCategoria(rs.getString("categoria"));
        produto.setPreco(rs.getBigDecimal("preco"));
        produto.setBanca(banca);
        return produto;
    }
}