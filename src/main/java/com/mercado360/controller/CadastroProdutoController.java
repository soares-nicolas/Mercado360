package com.mercado360.controller;

import com.mercado360.dao.BancaDao;
import com.mercado360.exception.Mercado360Exception;
import com.mercado360.model.Banca;
import com.mercado360.model.Produto;
import com.mercado360.service.ProdutoService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

/** Cadastro e edição. Todas as operações passam pelo ProdutoService existente. */
public class CadastroProdutoController {
    @FXML private Label tituloFormulario;
    @FXML private Label descricaoFormulario;
    @FXML private Label rotuloModo;
    @FXML private Label mensagemFormulario;
    @FXML private TextField campoNome;
    @FXML private TextField campoPreco;
    @FXML private ComboBox<String> campoCategoria;
    @FXML private ComboBox<Banca> campoBanca;
    @FXML private Button botaoSalvar;

    private LayoutController layout;
    private ProdutoService produtoService;
    private Produto produtoEmEdicao;

    @FXML
    private void initialize() {
        campoCategoria.setEditable(true);
        campoCategoria.getItems().setAll("Frutas", "Verduras e Legumes", "Carnes", "Mercearia");
        campoBanca.setConverter(new StringConverter<>() {
            @Override public String toString(Banca banca) {
                return banca == null ? "" : banca.getNome() + " — " + banca.getSetor() + " - " + banca.getNumero();
            }
            @Override public Banca fromString(String texto) { return null; }
        });
    }

    public void configurar(LayoutController layout, ProdutoService produtos, BancaDao bancaDao, Produto emEdicao) {
        this.layout = Objects.requireNonNull(layout);
        this.produtoService = Objects.requireNonNull(produtos);
        this.produtoEmEdicao = emEdicao;
        try {
            List<Banca> bancas = bancaDao.listarTodos();
            campoBanca.getItems().setAll(bancas);
            if (bancas.isEmpty()) {
                mensagemFormulario.setText("Cadastre uma banca antes de cadastrar produtos.");
                botaoSalvar.setDisable(true);
            }
        } catch (Mercado360Exception e) {
            layout.mostrarErro("Falha ao carregar bancas", e.getMessage());
            botaoSalvar.setDisable(true);
        }
        if (emEdicao != null) {
            tituloFormulario.setText("Editar produto");
            descricaoFormulario.setText("Atualize as informações do produto no catálogo do Mercado360.");
            rotuloModo.setText("Edição de produto");
            botaoSalvar.setText("Salvar alterações");
            campoNome.setText(emEdicao.getNome());
            campoCategoria.setValue(emEdicao.getCategoria());
            campoPreco.setText(emEdicao.getPreco() == null ? "" : emEdicao.getPreco().toPlainString().replace('.', ','));
            if (emEdicao.getBanca() != null) {
                Long id = emEdicao.getBanca().getId();
                campoBanca.getItems().stream().filter(b -> Objects.equals(b.getId(), id))
                    .findFirst().ifPresent(campoBanca::setValue);
            }
        }
    }

    @FXML
    private void salvar() {
        try {
            String nome = campoNome.getText() == null ? "" : campoNome.getText().trim();

            // Verifica antes de salvar e oferece a edição do registro existente.
            Long idEmEdicao = produtoEmEdicao == null ? null : produtoEmEdicao.getId();
            Optional<Produto> repetido = produtoService.buscarProdutoComMesmoNome(nome, idEmEdicao);
            if (repetido.isPresent()) {
                avisarProdutoJaCadastrado(repetido.get());
                return;
            }

            String categoria = campoCategoria.getEditor().getText();
            if (categoria == null || categoria.isBlank()) {
                categoria = campoCategoria.getValue();
            }
            categoria = categoria == null ? "" : categoria.trim();
            String valor = campoPreco.getText() == null ? "" : campoPreco.getText().trim().replace(',', '.');
            BigDecimal preco;
            try {
                preco = new BigDecimal(valor);
            } catch (NumberFormatException e) {
                mensagemFormulario.setText("Informe um preço válido. Exemplo: 15,00");
                return;
            }
            Banca banca = campoBanca.getValue();
            Produto produto = produtoEmEdicao == null
                ? new Produto(nome, categoria, preco, banca)
                : new Produto(produtoEmEdicao.getId(), nome, categoria, preco, banca);
            if (produtoEmEdicao == null) {
                produtoService.cadastrar(produto);
            } else {
                produtoService.atualizar(produto);
            }
            layout.atualizarIndicadores();
            Alert aviso = new Alert(Alert.AlertType.INFORMATION);
            aviso.setTitle("Mercado360");
            aviso.setHeaderText("Produto salvo com sucesso!");
            aviso.setContentText("O produto estará disponível na listagem e na pesquisa.");
            aviso.showAndWait();
            layout.irParaGerenciamento();
        } catch (Mercado360Exception e) {
            mensagemFormulario.setText("Verifique os dados: " + e.getMessage());
        } catch (Exception e) {
            layout.mostrarErro("Erro inesperado ao salvar", e.getMessage());
        }
    }

    private void avisarProdutoJaCadastrado(Produto existente) {
        Alert aviso = new Alert(Alert.AlertType.CONFIRMATION);
        aviso.setTitle("Mercado360 — Produto já cadastrado");
        aviso.setHeaderText("O produto '" + existente.getNome() + "' já está cadastrado.");
        aviso.setContentText("Não é permitido cadastrá-lo novamente. "
                + "Para alterar o preço ou a banca, abra o cadastro existente para edição.");

        ButtonType editar = new ButtonType("Editar produto");
        ButtonType voltar = new ButtonType("Voltar", ButtonBar.ButtonData.CANCEL_CLOSE);
        aviso.getButtonTypes().setAll(editar, voltar);
        if (aviso.showAndWait().orElse(voltar) == editar) {
            layout.abrirCadastro(existente);
        } else {
            mensagemFormulario.setText("Produto já cadastrado. Selecione 'Editar produto' "
                    + "para atualizar preço ou banca.");
        }
    }

    @FXML
    private void cancelar() {
        layout.irParaGerenciamento();
    }
}
