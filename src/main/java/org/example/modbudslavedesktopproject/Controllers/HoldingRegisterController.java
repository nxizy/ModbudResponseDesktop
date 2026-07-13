package org.example.modbudslavedesktopproject.Controllers;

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
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.example.modbudslavedesktopproject.Data.SlaveData;
import org.example.modbudslavedesktopproject.HelloApplication;
import org.example.modbudslavedesktopproject.Models.HoldingRegisterRow;

public class HoldingRegisterController {
    @FXML
    private GridPane gridHoldingRegisters;
    @FXML
    private TableView<HoldingRegisterRow> table1;
    @FXML
    private TableView<HoldingRegisterRow> table2;
    @FXML
    private TableView<HoldingRegisterRow> table3;
    @FXML
    private TableView<HoldingRegisterRow> table4;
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
        generateHoldingRegisters();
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

    public void generateHoldingRegisters(){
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
                40000 + startIndex;

        int endAddress =
                Math.min(
                        40000 + startIndex + 99,
                        40000 + SlaveData.holdingRegisters.length - 1
                );

        lblPage.setText(
                "Holding Registers "
                        + startAddress
                        + " - "
                        + endAddress
        );
    }

    private void configureTable(
            TableView<HoldingRegisterRow> table
    ) {

        TableColumn<HoldingRegisterRow, Integer> addressCol =
                new TableColumn<>("Address");

        addressCol.setCellValueFactory(
                data ->
                        new SimpleObjectProperty<>(
                                data.getValue().getAddress()
                        )
        );

        TableColumn<HoldingRegisterRow, Integer> valueCol =
                new TableColumn<>("Value");

        valueCol.setCellValueFactory(
                data ->
                        new SimpleObjectProperty<>(
                                data.getValue().getValue()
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
            TableView<HoldingRegisterRow> table,
            int startIndex
    ) {

        ObservableList<HoldingRegisterRow> rows =
                FXCollections.observableArrayList();

        for (
                int i = startIndex;
                i < startIndex + REGISTERS_PER_SECTION
                        && i < SlaveData.holdingRegisters.length;
                i++
        ) {

            rows.add(
                    HoldingRegisterRow.builder()
                            .index(i)
                            .address(40000 + i)
                            .value(SlaveData.holdingRegisters[i])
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

            generateHoldingRegisters();
        }
    }

    @FXML
    private void previousPage() {

        if (currentPage > 0) {

            currentPage--;

            generateHoldingRegisters();
        }
    }
}
