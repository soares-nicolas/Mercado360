package com.mercado360.controller;

import com.mercado360.dao.BancaDao;
import com.mercado360.exception.Mercado360Exception;
import com.mercado360.model.Produto;
import com.mercado360.service.BuscaService;
import com.mercado360.service.ProdutoService;
import java.io.IOException;
import java.util.List;
import java.util.Objects;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

/** Layout compartilhado: navegação entre Pesquisa, Cadastro e Gerenciamento. */
public class LayoutController {
    @FXML private StackPane areaConteudo;
    @FXML private Button botaoPesquisa;
    @FXML private Button botaoCadastro;
    @FXML private Button botaoGerenciar;
    @FXML private Label totalProdutos;
    @FXML private Label totalBancas;
    @FXML private Label totalCategorias;

    private ProdutoService produtoService;
    private BuscaService buscaService;
    private BancaDao bancaDao;

    public void configurar(ProdutoService produtos, BuscaService busca, BancaDao bancas) {
        this.produtoService = Objects.requireNonNull(produtos);
        this.buscaService = Objects.requireNonNull(busca);
        this.bancaDao = Objects.requireNonNull(bancas);
        atualizarIndicadores();
        irParaPesquisa();
    }

    public void atualizarIndicadores() {
        try {
            List<Produto> produtos = produtoService.listarTodos();
            totalProdutos.setText(Integer.toString(produtos.size()));
            totalBancas.setText(Integer.toString(bancaDao.listarTodos().size()));
            totalCategorias.setText(Long.toString(produtos.stream()
                .map(Produto::getCategoria).filter(Objects::nonNull).distinct().count()));
        } catch (Mercado360Exception e) {
            totalProdutos.setText("!");
            totalBancas.setText("!");
            totalCategorias.setText("!");
            mostrarErro("Erro ao atualizar os indicadores", e.getMessage());
        }
    }

    @FXML
    public void irParaPesquisa() {
        try {
            FXMLLoader loader = novoLoader("/view/pesquisa-nova.fxml");
            Parent conteudo = loader.load();
            BuscaController buscaController = loader.getController();
            buscaController.configurarServico(buscaService);
            buscaController.mostrarTodos();
            colocarConteudo(conteudo, botaoPesquisa);
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir a pesquisa", e.getMessage());
        }
    }

    @FXML
    public void irParaCadastro() {
        abrirCadastro(null);
    }

    public void abrirCadastro(Produto produtoEmEdicao) {
        try {
            FXMLLoader loader = novoLoader("/view/cadastro-produto.fxml");
            Parent conteudo = loader.load();
            CadastroProdutoController cadastro = loader.getController();
            cadastro.configurar(this, produtoService, bancaDao, produtoEmEdicao);
            colocarConteudo(conteudo, botaoCadastro);
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir o cadastro", e.getMessage());
        }
    }

    @FXML
    public void irParaGerenciamento() {
        try {
            FXMLLoader loader = novoLoader("/view/gerenciar-produtos.fxml");
            Parent conteudo = loader.load();
            GerenciarProdutosController gerenciar = loader.getController();
            gerenciar.configurar(this, produtoService);
            colocarConteudo(conteudo, botaoGerenciar);
            atualizarIndicadores();
        } catch (IOException e) {
            mostrarErro("Não foi possível abrir o gerenciamento", e.getMessage());
        }
    }

    private FXMLLoader novoLoader(String caminho) {
        return new FXMLLoader(Objects.requireNonNull(getClass().getResource(caminho)));
    }

    private void colocarConteudo(Parent conteudo, Button botaoSelecionado) {
        areaConteudo.getChildren().setAll(conteudo);
        for (Button botao : new Button[] {botaoPesquisa, botaoCadastro, botaoGerenciar}) {
            botao.getStyleClass().remove("nav-active");
        }
        botaoSelecionado.getStyleClass().add("nav-active");
    }

    public void mostrarErro(String titulo, String mensagem) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Mercado360");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensagem);
        alerta.showAndWait();
    }
}
