package org.example.modbudslavedesktopproject.Controllers;

import com.fazecast.jSerialComm.SerialPort;
import javafx.application.Platform;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import org.example.modbudslavedesktopproject.Data.SlaveData;
import org.example.modbudslavedesktopproject.HelloApplication;
import org.example.modbudslavedesktopproject.Models.CoilsRow;
import org.example.modbudslavedesktopproject.Models.ModbusListener;
import org.example.modbudslavedesktopproject.Services.RTUService;
import org.example.modbudslavedesktopproject.Services.SerialService;
import org.example.modbudslavedesktopproject.Services.TCPService;

import java.util.ArrayList;
import java.util.List;

public class CoilStatusController implements ModbusListener {

    @FXML
    private GridPane gridCoils;
    @FXML
    private TableView<CoilsRow> table1;
    @FXML
    private TableView<CoilsRow> table2;
    @FXML
    private TableView<CoilsRow> table3;
    @FXML
    private TableView<CoilsRow> table4;
    @FXML
    private Label lblPage;
    private int currentPage = 0;
    private static final int REGISTERS_PER_SECTION = 25;
    private static final int SECTIONS = 4;
    private static final int REGISTERS_PER_PAGE = REGISTERS_PER_SECTION * SECTIONS;
    @FXML private TextField modeSelected;


    public void initialize(){
        modeSelected.setText("Modo "+ AppContext.getInstance().getManager().getService().whichProtocol() + " selecionado!");
        configureTable(table1);
        configureTable(table2);
        configureTable(table3);
        configureTable(table4);
        generateCoils();
        AppContext.getInstance().getManager().getService().addListener(this);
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

    public void generateCoils(){
        int startIndex =
                currentPage * REGISTERS_PER_PAGE;

        loadSection(
                table1,
                startIndex
        );

        loadSection(
                table2,
                startIndex + 25
        );

        loadSection(
                table3,
                startIndex + 50
        );

        loadSection(
                table4,
                startIndex + 75
        );

        int startAddress =
                10000 + startIndex;

        int endAddress =
                Math.min(
                        40000 + startIndex + 99,
                        40000 + SlaveData.coils.length - 1
                );

        lblPage.setText(
                "Coils "
                        + startAddress
                        + " - "
                        + endAddress
        );
    }

    private void configureTable(
            TableView<CoilsRow> table
    ) {

        TableColumn<CoilsRow, String> addressCol =
                new TableColumn<>("Address");

        addressCol.setCellValueFactory(
                data ->
                        new SimpleObjectProperty<>(
                                String.format(
                                        "%05d",
                                        data.getValue().getAddress())
                        )
        );

        TableColumn<CoilsRow, Boolean> valueCol =
                new TableColumn<>("Value");

        valueCol.setCellValueFactory(
                data ->
                        new SimpleObjectProperty<>(
                                data.getValue().value
                        )
        );

        addressCol.setPrefWidth(100);
        valueCol.setPrefWidth(100);

        table.getColumns().add(addressCol);
        table.getColumns().add(valueCol);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }

    private void loadSection(
            TableView<CoilsRow> table,
            int startIndex
    ) {

        ObservableList<CoilsRow> rows =
                FXCollections.observableArrayList();

        for (
                int i = startIndex;
                i < startIndex + REGISTERS_PER_SECTION
                        && i < SlaveData.coils.length;
                i++
        ) {

            rows.add(
                    CoilsRow.builder()
                            .index(i)
                            .address(i)
                            .value(SlaveData.coils[i])
                            .build()
            );
        }

        table.setItems(rows);
    }

    @FXML
    private void nextPage() {

        int maxPage =
                (SlaveData.holdingRegisters.length - 1)
                        / REGISTERS_PER_PAGE;

        if (currentPage < maxPage) {

            currentPage++;

            generateCoils();
        }
    }

    @FXML
    private void previousPage() {

        if (currentPage > 0) {

            currentPage--;

            generateCoils();
        }
    }

    @Override
    public void onRequestReceived(byte[] req) {
    }

    @Override
    public void onResponseSent(byte[] res) {
        Platform.runLater(this::generateCoils);
    }
}
