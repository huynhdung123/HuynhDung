package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.RentRepository;
import com.dauuniversity.fucar.entity.Rent;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ReportStatisticController {

    @FXML private DatePicker dpStart, dpEnd;
    @FXML private TableView<Rent> reportTable;
    @FXML private TableColumn<Rent, Integer> colReportID;
    @FXML private TableColumn<Rent, String> colReportCustomer, colReportCar;
    @FXML private TableColumn<Rent, LocalDate> colReportRentDate, colReportReturnDate;
    @FXML private TableColumn<Rent, Double> colReportTotal;
    @FXML private Label lblTotalRevenue;

    private final RentRepository rentRepo = new RentRepository();
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private void initialize() {
        setupColumns();
        reportTable.setPlaceholder(new Label("Chọn khoảng thời gian và nhấn XEM BÁO CÁO"));
    }

    private void setupColumns() {
        reportTable.setRowFactory(tv -> new TableRow<>() {
            @Override protected void updateItem(Rent item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        colReportID.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getRentID()));
        colReportTotal.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getTotalAmount()));
        colReportCustomer.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCustomer() != null ? cell.getValue().getCustomer().getCustomerName() : "Khách lẻ"));
        colReportCar.setCellValueFactory(cell -> new javafx.beans.property.SimpleStringProperty(
                cell.getValue().getCar() != null ? cell.getValue().getCar().getCarName() : "Không xác định"));

        colReportRentDate.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getRentDate()));
        colReportRentDate.setCellFactory(tc -> cell(""));

        colReportReturnDate.setCellValueFactory(cell -> new javafx.beans.property.SimpleObjectProperty<>(cell.getValue().getReturnDate()));
        colReportReturnDate.setCellFactory(tc -> cell("Chưa trả"));
    }

    private TableCell<Rent, LocalDate> cell(String emptyText) {
        return new TableCell<>() {
            @Override protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? emptyText : df.format(date));
            }
        };
    }

    @FXML
    private void generateReport() {
        LocalDate start = dpStart.getValue();
        LocalDate end = dpEnd.getValue();
        if (start == null || end == null || start.isAfter(end)) {
            new Alert(Alert.AlertType.WARNING, "Vui lòng chọn khoảng thời gian hợp lệ!", ButtonType.OK).show();
            return;
        }

        var filtered = rentRepo.findAll().stream()
                .filter(r -> !r.getRentDate().isBefore(start) && !r.getRentDate().isAfter(end))
                .sorted((a,b) -> Double.compare(b.getTotalAmount(), a.getTotalAmount()))
                .toList();

        reportTable.setItems(FXCollections.observableArrayList(filtered));
        double total = filtered.stream().mapToDouble(Rent::getTotalAmount).sum();
        lblTotalRevenue.setText(String.format("%,.0f VNĐ", total));
    }
}