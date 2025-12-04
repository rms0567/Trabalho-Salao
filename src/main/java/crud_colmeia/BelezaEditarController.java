package crud_colmeia;

import java.io.IOException;

import dao.DAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.Colmeia;

/**
 * 🚀 BelezaEditarController
 * Controller para edição de clientes da loja de beleza
 */
public class BelezaEditarController {

    @FXML private TextField txtNome;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private ComboBox<String> comboServico;
    @FXML private ComboBox<String> comboStatus;
    @FXML private DatePicker dateCadastro;
    @FXML private TextField txtValor;
    @FXML private TextArea txtObservacoes;

    private Colmeia clienteEmEdicao;
    private ColmeiaListController listaController;

    /**
     * Inicializa a tela de edição
     */
    @FXML
    public void initialize() {
        // Preencher comboboxes
        comboServico.getItems().addAll(
            "Corte de Cabelo", 
            "Coloração", 
            "Manicure", 
            "Pedicure", 
            "Massagem", 
            "Limpeza de Pele", 
            "Maquiagem",
            "Depilação",
            "Outro"
        );
        
        comboStatus.getItems().addAll(
            "Ativo", 
            "Inativo", 
            "Pendente", 
            "Concluído",
            "Agendado",
            "Cancelado"
        );
    }

    /**
     * Carrega os dados do cliente para edição
     */
    public void carregarCliente(Colmeia cliente) {
        this.clienteEmEdicao = cliente;
        
        if (cliente != null) {
            // Preenche os campos com os dados atuais do cliente
            txtNome.setText(cliente.getIdentificacao());
            txtTelefone.setText(cliente.getLocalizacao());
            txtEmail.setText(cliente.getTipo()); // Reutilizando campo tipo para email
            comboServico.setValue(cliente.getStatus());
            comboStatus.setValue("Ativo"); // Status padrão
            dateCadastro.setValue(cliente.getDataInstalacao());
            txtValor.setText(String.valueOf(cliente.getNumeroQuadros())); // Reutilizando numeroQuadros para valor
            txtObservacoes.setText(cliente.getObservacoes());
        }
    }

    /**
     * Define o controller da lista para atualização após edição
     */
    public void setListaController(ColmeiaListController controller) {
        this.listaController = controller;
    }

    /**
     * Valida se todos os campos obrigatórios estão preenchidos
     */
    private boolean validarCampos() {
        if (txtNome.getText() == null || txtNome.getText().trim().isEmpty()) {
            mostrarErro("Nome é obrigatório!");
            txtNome.requestFocus();
            return false;
        }
        
        if (txtTelefone.getText() == null || txtTelefone.getText().trim().isEmpty()) {
            mostrarErro("Telefone é obrigatório!");
            txtTelefone.requestFocus();
            return false;
        }
        
        if (comboServico.getValue() == null || comboServico.getValue().trim().isEmpty()) {
            mostrarErro("Serviço é obrigatório!");
            return false;
        }
        
        if (dateCadastro.getValue() == null) {
            mostrarErro("Data de cadastro é obrigatória!");
            return false;
        }
        
        // Valida valor
        try {
            if (txtValor.getText() != null && !txtValor.getText().trim().isEmpty()) {
                Double.parseDouble(txtValor.getText());
            }
        } catch (NumberFormatException e) {
            mostrarErro("Valor deve ser um número válido!");
            txtValor.requestFocus();
            return false;
        }
        
        return true;
    }

    /**
     * Salva as alterações do cliente
     */
    @FXML
    private void salvarEdicao() {
        if (!validarCampos()) {
            return;
        }

        try {
            // Atualiza os dados do cliente
            clienteEmEdicao.setIdentificacao(txtNome.getText().trim());
            clienteEmEdicao.setLocalizacao(txtTelefone.getText().trim());
            clienteEmEdicao.setTipo(txtEmail.getText().trim()); // Reutilizando para email
            clienteEmEdicao.setStatus(comboServico.getValue());
            clienteEmEdicao.setDataInstalacao(dateCadastro.getValue());
            
            // Converte valor para inteiro (reutilizando numeroQuadros)
            if (txtValor.getText() != null && !txtValor.getText().trim().isEmpty()) {
                double valor = Double.parseDouble(txtValor.getText());
                clienteEmEdicao.setNumeroQuadros((int) valor); // Converte para inteiro
            } else {
                clienteEmEdicao.setNumeroQuadros(0);
            }
            
            clienteEmEdicao.setObservacoes(txtObservacoes.getText());

            // Salva no banco
            new DAO<>(Colmeia.class).atualizarTransacional(clienteEmEdicao);

            // Mostra mensagem de sucesso
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Sucesso");
            alert.setHeaderText("Cliente atualizado");
            alert.setContentText("Os dados do cliente foram atualizados com sucesso!");
            alert.showAndWait();

            // Fecha a tela de edição
            fecharTela();

        } catch (Exception e) {
            e.printStackTrace();
            mostrarErro("Erro ao atualizar cliente: " + e.getMessage());
        }
    }

    /**
     * Cancela a edição e volta para a lista
     */
    @FXML
    private void cancelarEdicao() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmar Cancelamento");
        alert.setHeaderText("Cancelar Edição");
        alert.setContentText("Tem certeza que deseja cancelar? Todas as alterações serão perdidas.");
        
        if (alert.showAndWait().get().getText().equals("OK")) {
            fecharTela();
        }
    }

    /**
     * Volta para a lista de clientes
     */
    @FXML
    private void voltarParaLista() {
        fecharTela();
    }

    /**
     * Fecha a tela de edição
     */
    private void fecharTela() {
        Stage stage = (Stage) txtNome.getScene().getWindow();
        stage.close();
        
        // Atualiza a lista se houver um controller
        if (listaController != null) {
            listaController.carregarColmeias();
        }
    }

    /**
     * Mostra mensagem de erro
     */
    private void mostrarErro(String mensagem) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erro de Validação");
        alert.setHeaderText("Dados inválidos");
        alert.setContentText(mensagem);
        alert.showAndWait();
    }

    /**
     * Método estático para abrir a tela de edição
     */
    public static void abrirTelaEdicao(Colmeia cliente, ColmeiaListController listaController) {
        try {
            FXMLLoader loader = new FXMLLoader(BelezaEditarController.class.getResource("/telas/view/TelaBelezaEditar.fxml"));
            Parent root = loader.load();
            
            BelezaEditarController controller = loader.getController();
            controller.carregarCliente(cliente);
            controller.setListaController(listaController);
            
            Stage stage = new Stage();
            stage.setTitle("Editar Cliente - Brilho Único Estética");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            
            // Define como modal (bloqueia a tela principal)
            stage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            
            stage.showAndWait();
            
        } catch (IOException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erro");
            alert.setHeaderText("Falha ao abrir tela de edição");
            alert.setContentText("Erro: " + e.getMessage());
            alert.showAndWait();
        }
    }
}