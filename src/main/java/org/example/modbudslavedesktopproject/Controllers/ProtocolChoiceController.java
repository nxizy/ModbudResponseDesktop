package org.example.modbudslavedesktopproject.Controllers;

import com.fazecast.jSerialComm.SerialPort;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.stage.Stage;
import org.example.modbudslavedesktopproject.HelloApplication;
import org.example.modbudslavedesktopproject.Services.RTUService;
import org.example.modbudslavedesktopproject.Services.SerialService;
import org.example.modbudslavedesktopproject.Services.TCPService;

import java.util.ArrayList;
import java.util.List;

public class ProtocolChoiceController {
    @FXML
    private ComboBox<String> comboPorts;
    @FXML
    private Button btnRefreshPorts;
    @FXML
    private CheckBox rtuCheckBox;
    @FXML
    private CheckBox tcpCheckBox;
    private SerialPort selectedPort;
    private final List<CheckBox> coilCheckBoxes = new ArrayList<>();
    private final SerialService serialService = new SerialService();

    public void initialize(){
        btnRefreshPorts.setOnAction(e -> loadPorts());
        comboPorts.setOnAction(e -> setSelectedPort());
        loadPorts();
    }

    @FXML
    public void irParaMain(ActionEvent event){
        try{
            Stage janela = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
            janela.close();

            Parent root = FXMLLoader.load(HelloApplication.class.getResource("MainWindow.fxml"));

            Stage novaJanela = new Stage();
            novaJanela.setScene(new Scene(root));
            novaJanela.setTitle("Modbud - A Modbus Communication Project!");
            novaJanela.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void tcpChoice() {
        rtuCheckBox.setSelected(false);
        AppContext.getInstance().getManager().stop();
        TCPService tcp = new TCPService();
        AppContext.getInstance().getManager().use(tcp);
        AppContext.getInstance().getManager().start();
    }

    public void rtuChoice() {
        tcpCheckBox.setSelected(false);
        AppContext.getInstance().getManager().stop();
        if(selectedPort == null) {
            rtuCheckBox.setSelected(false);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Erro ao habilitar o modo RTU.");
            alert.setHeaderText(null);
            alert.setContentText("Selecione primeiro uma porta COM para se comunicar com o mestre.");
            alert.showAndWait();
            return;
        }
        RTUService rtu = new RTUService(selectedPort);
        AppContext.getInstance().getManager().use(rtu);
        AppContext.getInstance().getManager().start();
    }

    public void setSelectedPort() {
        if (selectedPort != null && selectedPort.isOpen()) {
            SerialService.disconnect(selectedPort);
        }
        selectedPort = serialService.getPort(comboPorts.getValue());
        SerialService.connect(selectedPort);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Porta selecionada");
        alert.setHeaderText(null);
        alert.setContentText(comboPorts.getValue());
        alert.showAndWait();
    }

    private void loadPorts(){
        comboPorts.getItems().clear();

        var ports = serialService.getAvailablePorts();
        comboPorts.getItems().addAll(ports);
    }
}
