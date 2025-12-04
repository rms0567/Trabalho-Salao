package crud_colmeia;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

import dao.DAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.StackPane;
import model.Colmeia;

public class ColmeiaListController {

    // =====================================
    // Elementos da tela vinculados pelo FXML
    @FXML private TableView<Colmeia> tableColmeias;
    @FXML private TableColumn<Colmeia, Long> colId;
    @FXML private TableColumn<Colmeia, String> colIdentificacao;
    @FXML private TableColumn<Colmeia, String> colLocalizacao;
    @FXML private TableColumn<Colmeia, String> colTipo;
    @FXML private TableColumn<Colmeia, String> colStatus;
    @FXML private TableColumn<Colmeia, String> colData;
    @FXML private TableColumn<Colmeia, Integer> colQuadros;

    // Lista observável para atualizar a TableView automaticamente
    private final ObservableList<Colmeia> dados = FXCollections.observableArrayList();

    // =====================================
    // Inicialização da tela
    @FXML
    public void initialize() {
        // Configura colunas da tabela
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getId()));
        colIdentificacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getIdentificacao()));
        colLocalizacao.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getLocalizacao()));
        colTipo.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTipo()));
        colStatus.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getStatus()));

        // Coluna de Data com tratamento de valor nulo
        colData.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataInstalacao() != null
                    ? c.getValue().getDataInstalacao().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    : "Não definida" // Mostra texto se data for nula
            )
        );

        colQuadros.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getNumeroQuadros()));

        // Carrega os dados do banco
        carregarColmeias();
    }

    // =====================================
    // Carrega as colmeias do banco usando DAO
    void carregarColmeias() {
        try {
            List<Colmeia> lista = new DAO<>(Colmeia.class).obterTodos(100, 0);
            dados.setAll(lista);          // Atualiza a lista observável
            tableColmeias.setItems(dados); // Atualiza a tabela
        } catch (Exception e) {
            System.err.println("❌ Erro ao carregar clientes: " + e.getMessage());
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao carregar dados", 
                         "Não foi possível carregar a lista de clientes: " + e.getMessage());
        }
    }

    // =====================================
    // Botão Cadastrar
    @FXML
    private void abrirCadastro() {
        try {
            Node tela = FXMLLoader.load(getClass().getResource("/telas/view/TelaCadastroColmeia.fxml"));
            StackPane painel = (StackPane) tableColmeias.getScene().lookup("#painelConteudo");
            painel.getChildren().setAll(tela); // Substitui conteúdo do painel
        } catch (IOException e) {
            e.printStackTrace();
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao abrir cadastro", 
                         "Não foi possível abrir a tela de cadastro: " + e.getMessage());
        }
    }

    // =====================================
    // Botão Editar - ATUALIZADO
    @FXML
    private void editarColmeia() {
        Colmeia selecionada = tableColmeias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Nenhum cliente selecionado", 
                         "Selecione um cliente na tabela para editar.");
            return;
        }
        
        try {
            // Abre a tela de edição
            BelezaEditarController.abrirTelaEdicao(selecionada, this);
        } catch (Exception e) {
            System.err.println("❌ Erro ao abrir tela de edição: " + e.getMessage());
            mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao abrir edição", 
                         "Não foi possível abrir a tela de edição: " + e.getMessage());
        }
    }

    // =====================================
    // Botão Excluir - MELHORADO
    @FXML
    private void excluirColmeia() {
        Colmeia selecionada = tableColmeias.getSelectionModel().getSelectedItem();
        if (selecionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Nenhum cliente selecionado", 
                         "Selecione um cliente na tabela para excluir.");
            return;
        }
        
        // Confirmação antes de excluir
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacao.setTitle("Confirmar Exclusão");
        confirmacao.setHeaderText("Excluir Cliente");
        confirmacao.setContentText("Tem certeza que deseja excluir o cliente:\n" + 
                                  selecionada.getIdentificacao() + "?\n\n" +
                                  "Esta ação não pode ser desfeita.");
        
        confirmacao.getButtonTypes().setAll(ButtonType.YES, ButtonType.NO);
        
        if (confirmacao.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
            try {
                new DAO<>(Colmeia.class).removerPorIdTransacional(selecionada.getId()); // Remove do banco
                carregarColmeias(); // Recarrega a tabela
                
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sucesso", "Cliente excluído", 
                             "O cliente foi excluído com sucesso!");
                
            } catch (Exception e) {
                System.err.println("❌ Erro ao excluir cliente: " + e.getMessage());
                mostrarAlerta(Alert.AlertType.ERROR, "Erro", "Falha ao excluir", 
                             "Não foi possível excluir o cliente: " + e.getMessage());
            }
        }
    }

    // =====================================
    // Método auxiliar para mostrar alertas
    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String cabecalho, String conteudo) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(cabecalho);
        alerta.setContentText(conteudo);
        alerta.showAndWait();
    }
}