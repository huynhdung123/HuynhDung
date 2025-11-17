// File: src/main/java/com/dauuniversity/fucar/view/controller/RentCarFormController.java
package com.dauuniversity.fucar.view.controller;

import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.entity.Rent;                    // DÙNG Rent
import com.dauuniversity.fucar.dao.repository.RentRepository;   // DÙNG RentRepository
import com.dauuniversity.fucar.dao.repository.CarRepository;
import com.dauuniversity.fucar.dao.repository.CustomerRepository;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class RentCarFormController {

    @FXML private Label lblCarName;
    @FXML private Label lblPrice;
    @FXML private DatePicker dpPickup;
    @FXML private DatePicker dpReturn;
    @FXML private Label lblTotal;

    private Car car;
    private Integer customerId;
    private CustomerCarController parentController;

    private final RentRepository rentRepo = new RentRepository();  // ĐÃ CÓ SẴN
    private final CarRepository carRepo = new CarRepository();

    public void setCarAndCustomer(Car car, Integer customerId) {
        this.car = car;
        this.customerId = customerId;
        initForm();
    }

    public void setParentController(CustomerCarController parent) {
        this.parentController = parent;
    }

    private void initForm() {
        lblCarName.setText(car.getCarName());
        lblPrice.setText(String.format("%,.0f VNĐ/ngày", car.getRentPrice()));
        dpPickup.setOnAction(e -> calculateTotal());
        dpReturn.setOnAction(e -> calculateTotal());
    }

    private void calculateTotal() {
        LocalDate pickup = dpPickup.getValue();
        LocalDate returnDate = dpReturn.getValue();
        if (pickup != null && returnDate != null && !returnDate.isBefore(pickup)) {
            long days = ChronoUnit.DAYS.between(pickup, returnDate) + 1;
            double total = days * car.getRentPrice();
            lblTotal.setText(String.format("Tổng: %,.0f VNĐ", total));
        } else {
            lblTotal.setText("Tổng: 0 VNĐ");
        }
    }

    @FXML
    private void confirmRent() {
        LocalDate pickup = dpPickup.getValue();
        LocalDate returnDate = dpReturn.getValue();

        if (pickup == null || returnDate == null) {
            showAlert("Lỗi", "Vui lòng chọn ngày thuê và ngày trả!");
            return;
        }
        if (returnDate.isBefore(pickup)) {
            showAlert("Lỗi", "Ngày trả phải sau ngày thuê!");
            return;
        }

        try {
        	// === SỬA ĐÚNG 100% TẠI ĐÂY – CHỈ 8 DÒNG LINH HỒN ===
        	CustomerRepository custRepo = new CustomerRepository();
        	Integer realCustomerID = custRepo.findCustomerIDByAccountID(customerId);

        	if (realCustomerID == null) {
        	    showAlert("Lỗi", "Không tìm thấy thông tin khách hàng! Vui lòng thử lại.");
        	    return;
        	}

        	Rent rent = new Rent();
        	rent.setCustomerID(realCustomerID);  // ← ĐÚNG RỒI ĐÂY CON ƠI!!!
        	rent.setCarID(car.getCarID());
        	rent.setRentDate(pickup);
        	rent.setReturnDate(returnDate);
        	long days = ChronoUnit.DAYS.between(pickup, returnDate) + 1;
        	rent.setTotalAmount(days * car.getRentPrice());
        	rent.setStatus("Renting");
        	
            rentRepo.save(rent);           // lưu vào bảng rent
            car.setStatus("Rented");
            carRepo.update(car);

            showAlert("Thành công", "Thuê xe thành công!");
            if (parentController != null) parentController.loadCars();
            closeForm();
        } catch (Exception e) {
            showAlert("Lỗi", "Không thể thuê xe: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML private void cancel() { closeForm(); }

    private void closeForm() {
        Stage stage = (Stage) lblCarName.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}