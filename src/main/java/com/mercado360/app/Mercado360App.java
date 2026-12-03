package com.mercado360.app;

import com.mercado360.config.ConnectionFactory;
import com.mercado360.controller.LayoutController;
import com.mercado360.dao.BancaDao;
import com.mercado360.dao.BancaDaoImpl;
import com.mercado360.dao.ProdutoDao;
import com.mercado360.dao.ProdutoDaoImpl;
import com.mercado360.exception.PersistenciaException;
import com.mercado360.service.BuscaService;
import com.mercado360.service.ProdutoService;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Mercado360: todas as operações de Produto e Banca utilizam PostgreSQL via JDBC.
 * Não recadastra dados demonstrativos a cada inicialização.
 */
public class Mercado360App extends Application {
    @Override
    public void start(Stage palco) throws Exception {
        // Teste de conexão somente leitura, antes de abrir a tela.
        try (Connection conn = ConnectionFactory.getConnection()) {
            if (!conn.isValid(5)) {
                throw new SQLException("Conexão com PostgreSQL indisponível.");
            }
        } catch (PersistenciaException | SQLException e) {
            Alert erro = new Alert(Alert.AlertType.ERROR);
            erro.setTitle("Mercado360 — Banco de Dados");
            erro.setHeaderText("Não foi possível conectar ao PostgreSQL");
            erro.setContentText("Verifique o servidor e as variáveis DB_URL, DB_USER e DB_PASSWORD. "
                + "A aplicação não foi iniciada com dados em memória.");
            erro.showAndWait();
            return;
        }

        FXMLLoader carregador = new FXMLLoader(Objects.requireNonNull(
            getClass().getResource("/view/layout-principal.fxml")));
        Parent raiz = carregador.load();
        LayoutController controller = carregador.getController();

        // Instâncias JDBC compartilhadas por todos os serviços e telas.
        BancaDao bancaDao = new BancaDaoImpl();
        ProdutoDao produtoDao = new ProdutoDaoImpl();
        ProdutoService produtoService = new ProdutoService(produtoDao, bancaDao);
        BuscaService buscaService = new BuscaService(produtoDao);

        // Os dados vêm exclusivamente do PostgreSQL; não há inserção automática.
        controller.configurar(produtoService, buscaService, bancaDao);

        Scene cena = new Scene(raiz, 1280, 780);
        palco.setTitle("Mercado360 — Pesquisa, Cadastro e Gerenciamento");
        palco.setMinWidth(1090);
        palco.setMinHeight(700);
        palco.setScene(cena);
        palco.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
