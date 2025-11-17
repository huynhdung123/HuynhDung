package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.dao.repository.RentRepository;
import com.dauuniversity.fucar.entity.Car;           // THÊM
import com.dauuniversity.fucar.entity.Rent;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.time.LocalDate;                         // THÊM
import java.time.format.DateTimeFormatter;

public class RentHistoryController {

    @FXML private TableView<Rent> historyTable;
    @FXML private TableColumn<Rent, Integer> colRentID;
    @FXML private TableColumn<Rent, String> colCarName;
    @FXML private TableColumn<Rent, String> colRentDate;
    @FXML private TableColumn<Rent, String> colReturnDate;
    @FXML private TableColumn<Rent, Double> colTotal;
    @FXML private TableColumn<Rent, String> colStatus;

    private final RentRepository rentRepo = new RentRepository();
    private final DateTimeFormatter df = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private Integer accountID;

    public void setAccountID(Integer accountID) {
        this.accountID = accountID;
        loadHistory(); // BẮT BUỘC PHẢI CÓ
    }

    @FXML
    private void initialize() {
        // DÙNG ĐÚNG TÊN FIELD TRONG ENTITY Rent.java (chữ thường)
        colRentID.setCellValueFactory(new PropertyValueFactory<>("rentID"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Tên xe từ quan hệ Car
        colCarName.setCellValueFactory(cellData -> {
            Car car = cellData.getValue().getCar();
            return new SimpleStringProperty(car != null ? car.getCarName() : "Không xác định");
        });

        // Ngày thuê – dùng đúng tên field "rentDate"
        colRentDate.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getRentDate();
            return new SimpleStringProperty(date != null ? df.format(date) : "");
        });

        // Ngày trả – dùng đúng tên field "returnDate"
        colReturnDate.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getReturnDate();
            String text = date != null ? df.format(date) : "Chưa trả";
            return new SimpleStringProperty(text);
        });

        // BẮT BUỘC PHẢI GỌI loadHistory() Ở ĐÂY NỮA ĐỂ DỮ LIỆU HIỆN KHI MỞ FORM
        if (accountID != null) {
            loadHistory();
        }
    }

    private void loadHistory() {
        var list = rentRepo.findByAccountID(accountID);
        historyTable.setItems(FXCollections.observableArrayList(list));
    }

    @FXML private void close() {
        Stage stage = (Stage) historyTable.getScene().getWindow();
        stage.close();
    }
}