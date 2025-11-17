package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.CarRepository;
import com.dauuniversity.fucar.dao.repository.RentRepository;
import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.entity.Rent;

import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class RentalManagementController {

    @FXML private TableView<Rent> rentalTable;
    @FXML private TableColumn<Rent, Integer> colID;
    @FXML private TableColumn<Rent, String> colCustomer;
    @FXML private TableColumn<Rent, String> colCar;
    @FXML private TableColumn<Rent, LocalDate> colPickup;
    @FXML private TableColumn<Rent, LocalDate> colReturn;
    @FXML private TableColumn<Rent, Double> colTotal;
    @FXML private TableColumn<Rent, String> colStatus;

    private final RentRepository rentRepo = new RentRepository();
    private final CarRepository carRepo = new CarRepository();
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {  // PHẢI LÀ public!!!
        setupColumns();
        loadRentals();
    }

    private void setupColumns() {
        colID.setCellValueFactory(new PropertyValueFactory<>("rentID"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        colCustomer.setCellValueFactory(cellData -> {
            Rent r = cellData.getValue();
            String name = (r.getCustomer() != null && r.getCustomer().getCustomerName() != null)
                ? r.getCustomer().getCustomerName()
                : "Khách lẻ";
            return new javafx.beans.property.SimpleStringProperty(name);
        });

        colCar.setCellValueFactory(cellData -> {
            Rent r = cellData.getValue();
            String carName = (r.getCar() != null && r.getCar().getCarName() != null)
                ? r.getCar().getCarName()
                : "Không xác định";
            return new javafx.beans.property.SimpleStringProperty(carName);
        });

        colPickup.setCellValueFactory(cellData -> new javafx.beans.property.SimpleObjectProperty<>(cellData.getValue().getRentDate()));
        colPickup.setCellFactory(column -> new TableCell<Rent, LocalDate>() {
            @Override protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? "" : df.format(date));
            }
        });

        colReturn.setCellValueFactory(cellData -> 
        new SimpleObjectProperty<>(cellData.getValue().getReturnDate())
    );

        colReturn.setCellFactory(column -> new TableCell<Rent, LocalDate>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);  // DÒNG NÀY LÀ TỐI QUAN TRỌNG NHẤT!!!
                if (empty || item == null) {
                   
                } else {
                    setText(item.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
                }
            }
        });
    }

    @FXML
    public void loadRentals() {
        try {
            rentalTable.getItems().clear(); // XÓA DỮ LIỆU CŨ

            // DÙNG HÀM MỚI: CHỈ 1 QUERY
            List<Rent> rents = rentRepo.findAllWithDetails();

            // THAY HOÀN TOÀN DANH SÁCH → KHÔNG CỘNG DỒN
            rentalTable.setItems(FXCollections.observableArrayList(rents));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void returnCar() {
        Rent selected = rentalTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn hợp đồng để trả xe!");
            return;
        }
        if ("Returned".equals(selected.getStatus())) {
            showAlert("Thông báo", "Xe này đã được trả rồi!");
            return;
        }

        selected.setStatus("Returned");
        selected.setReturnDate(LocalDate.now());
        rentRepo.update(selected);

        Car car = selected.getCar();
        if (car != null) {
            car.setStatus("Available");
            carRepo.update(car);
        }

        showAlert("Thành công", "Trả xe thành công!");
        loadRentals(); // Chỉ refresh bảng hiện tại
    }

    @FXML
    private void close() {
        Stage stage = (Stage) rentalTable.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }
}