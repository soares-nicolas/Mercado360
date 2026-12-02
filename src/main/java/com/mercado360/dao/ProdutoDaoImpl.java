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

/** Implementação JDBC de ProdutoDao (PostgreSQL). Sempre traz a banca via INNER JOIN. */
public class ProdutoDaoImpl implements ProdutoDao {

    /** SQLState do PostgreSQL para "função não existe" (ex.: extensão unaccent ausente). */
    private static final String FUNCAO_INEXISTENTE = "42883";

    /** Base de todas as consultas: produto + dados completos da banca. */
    private static final String SELECT_COM_BANCA = """
            SELECT p.id, p.nome, p.categoria, p.preco, p.banca_id,
                   b.nome AS banca_nome, b.numero AS banca_numero, b.setor AS banca_setor
            FROM produto p
            INNER JOIN banca b ON b.id = p.banca_id
            """;

    @Override
    public Produto inserir(Produto produto) throws PersistenciaException {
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
    public void atualizar(Produto produto) throws PersistenciaException {
        String sql = "UPDATE produto SET nome = ?, categoria = ?, preco = ?, banca_id = ? WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, produto.getNome());
            stmt.setString(2, produto.getCategoria());
            stmt.setBigDecimal(3, produto.getPreco());
            stmt.setLong(4, produto.getBanca().getId());
            stmt.setLong(5, produto.getId());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar produto ID: " + produto.getId(), e);
        }
    }

    @Override
    public void excluir(Long id) throws PersistenciaException {
        String sql = "DELETE FROM produto WHERE id = ?";
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao excluir produto ID: " + id, e);
        }
    }

    @Override
    public Optional<Produto> buscarPorId(Long id) throws PersistenciaException {
        String sql = SELECT_COM_BANCA + "WHERE p.id = ?";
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
        String sql = SELECT_COM_BANCA + "ORDER BY p.id";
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

    /**
     * Busca pelo nome ignorando maiúsculas e acentos (unaccent + ILIKE).
     * Se a extensão unaccent não estiver instalada, usa só ILIKE (ignora maiúsculas).
     */
    @Override
    public List<Produto> buscarPorNome(String termo) throws PersistenciaException {
        String padrao = "%" + (termo == null ? "" : termo.trim()) + "%";
        String comAcento = SELECT_COM_BANCA + "WHERE unaccent(p.nome) ILIKE unaccent(?) ORDER BY p.nome";
        String simples = SELECT_COM_BANCA + "WHERE p.nome ILIKE ? ORDER BY p.nome";
        try {
            return consultarPorNome(comAcento, padrao);
        } catch (SQLException e) {
            if (FUNCAO_INEXISTENTE.equals(e.getSQLState())) {
                try {
                    return consultarPorNome(simples, padrao);
                } catch (SQLException e2) {
                    throw new PersistenciaException("Erro ao buscar produtos por nome: " + termo, e2);
                }
            }
            throw new PersistenciaException("Erro ao buscar produtos por nome: " + termo, e);
        }
    }

    /** Extra da Pessoa 1 (não faz parte da interface ProdutoDao). */
    public List<Produto> listarPorBanca(Long bancaId) throws PersistenciaException {
        String sql = SELECT_COM_BANCA + "WHERE p.banca_id = ? ORDER BY p.id";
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

    private List<Produto> consultarPorNome(String sql, String padrao)
            throws SQLException, PersistenciaException {
        List<Produto> produtos = new ArrayList<>();
        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, padrao);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    produtos.add(mapearProduto(rs));
                }
            }
        }
        return produtos;
    }

    /** Converte uma linha do JOIN em Produto, já com a Banca completa (id, nome, número, setor). */
    private Produto mapearProduto(ResultSet rs) throws SQLException {
        Banca banca = new Banca();
        banca.setId(rs.getLong("banca_id"));
        banca.setNome(rs.getString("banca_nome"));
        banca.setNumero(rs.getString("banca_numero"));
        banca.setSetor(rs.getString("banca_setor"));

        Produto produto = new Produto();
        produto.setId(rs.getLong("id"));
        produto.setNome(rs.getString("nome"));
        produto.setCategoria(rs.getString("categoria"));
        produto.setPreco(rs.getBigDecimal("preco"));
        produto.setBanca(banca);
        return produto;
    }
}