package com.mercado360.controller;

import com.mercado360.exception.Mercado360Exception;
import com.mercado360.model.Produto;
import com.mercado360.service.ProdutoService;
import java.text.NumberFormat;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;

/** Interface de gerenciamento; operacoes delegadas ao ProdutoService. */
public class GerenciarProdutosController {
    @FXML private TextField campoFiltro;
    @FXML private TableView<Produto> tabelaProdutos;
    @FXML private TableColumn<Produto, String> colunaProduto;
    @FXML private TableColumn<Produto, String> colunaCategoria;
    @FXML private TableColumn<Produto, String> colunaPreco;
    @FXML private TableColumn<Produto, String> colunaBanca;
    @FXML private TableColumn<Produto, Void> colunaAcoes;
    @FXML private Label mensagemTabela;

    private LayoutController layout;
    private ProdutoService produtoService;
    private final List<Produto> produtos = new ArrayList<>();
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    @FXML
    private void initialize() {
        // Distribui as cinco colunas por toda a largura da tabela, mesmo ao redimensionar.
        tabelaProdutos.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colunaProduto.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNome()));
        colunaCategoria.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCategoria()));
        colunaPreco.setCellValueFactory(c -> new ReadOnlyStringWrapper(
            c.getValue().getPreco() == null ? "—" : moeda.format(c.getValue().getPreco())));
        colunaBanca.setCellValueFactory(c -> new ReadOnlyStringWrapper(
            c.getValue().getBanca() == null ? "—" : c.getValue().getBanca().getNome()));

        colunaAcoes.setCellFactory(coluna -> new TableCell<>() {
            private final Button editar = criarBotao("Editar", "small-edit", "small-icon-edit",
                "M12 19l7-7 3 3-7 7-4 1z M17 14l3 3");
            private final Button excluir = criarBotao("Excluir", "small-delete", "small-icon-delete",
                "M3 6h18 M8 6V4h8v2 M5 6l1 15h12l1-15 M10 10v7 M14 10v7");
            private final HBox botoes = new HBox(9, editar, excluir);
            {
                botoes.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                editar.setOnAction(e -> {
                    Produto selecionado = getTableRow() == null ? null : getTableRow().getItem();
                    if (selecionado != null) layout.abrirCadastro(selecionado);
                });
                excluir.setOnAction(e -> {
                    Produto selecionado = getTableRow() == null ? null : getTableRow().getItem();
                    if (selecionado != null) excluirProduto(selecionado);
                });
            }
            @Override protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : botoes);
            }
        });
        campoFiltro.textProperty().addListener((obs, antigo, novo) -> filtrar());
    }

    private static Button criarBotao(String titulo, String css, String cssIcone, String caminhoIcone) {
        Button botao = new Button(titulo);
        botao.getStyleClass().add(css);
        SVGPath icone = new SVGPath();
        icone.setContent(caminhoIcone);
        icone.setFill(Color.TRANSPARENT);
        icone.getStyleClass().addAll("small-icon", cssIcone);
        botao.setGraphic(icone);
        botao.setGraphicTextGap(5);
        return botao;
    }

    public void configurar(LayoutController layout, ProdutoService produtoService) {
        this.layout = Objects.requireNonNull(layout);
        this.produtoService = Objects.requireNonNull(produtoService);
        atualizarTabela();
    }

    /**
     * Faz uma consulta nova ao DAO, exibe o catálogo completo, restaura
     * a pesquisa e mostra ao usuário quando a lista foi atualizada.
     */
    @FXML
    public void atualizarTabela() {
        if (produtoService == null) return;
        try {
            // Consultar primeiro para preservar a lista antiga em caso de falha.
            List<Produto> atualizados = produtoService.listarTodos();
            produtos.clear();
            produtos.addAll(atualizados);

            // Limpar o filtro permite ver que o botão recarregou a lista toda.
            campoFiltro.clear();
            tabelaProdutos.getItems().setAll(produtos);
            tabelaProdutos.refresh();
            layout.atualizarIndicadores();

            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            mensagemTabela.setText("Lista atualizada às " + hora +
                    " — " + produtos.size() + " produto(s) carregado(s).");
        } catch (Mercado360Exception e) {
            mensagemTabela.setText("Erro ao atualizar lista: " + e.getMessage());
            layout.mostrarErro("Falha ao atualizar lista", e.getMessage());
        }
    }

    private void filtrar() {
        if (produtoService == null) return;
        String termo = campoFiltro.getText() == null ? "" : campoFiltro.getText().trim().toLowerCase(Locale.ROOT);
        tabelaProdutos.getItems().setAll(produtos.stream().filter(p ->
            (p.getNome() != null && p.getNome().toLowerCase(Locale.ROOT).contains(termo))
            || (p.getCategoria() != null && p.getCategoria().toLowerCase(Locale.ROOT).contains(termo))
        ).toList());
        mensagemTabela.setText(tabelaProdutos.getItems().size() + " produto(s) na lista.");
    }

    private void excluirProduto(Produto produto) {
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Mercado360 — Confirmar exclusão");
        confirmacao.setHeaderText("Excluir o produto “" + produto.getNome() + "”?");
        confirmacao.setContentText("Essa operação removerá o produto do catálogo.");
        if (confirmacao.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            produtoService.excluir(produto.getId());
            atualizarTabela();
            layout.atualizarIndicadores();
            mensagemTabela.setText("Produto excluído com sucesso.");
        } catch (Mercado360Exception e) {
            layout.mostrarErro("Não foi possível excluir o produto", e.getMessage());
        }
    }

    @FXML private void novoProduto() { layout.irParaCadastro(); }
}
