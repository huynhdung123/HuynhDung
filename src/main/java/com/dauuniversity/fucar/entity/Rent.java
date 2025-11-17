package com.dauuniversity.fucar.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "rent")
public class Rent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RentID")
    private Integer rentID;

    @Column(name = "RentDate")
    private LocalDate rentDate;

    @Column(name = "ReturnDate")
    private LocalDate returnDate;

    @Column(name = "TotalAmount")
    private Double totalAmount;

    @Column(name = "Status", length = 20)
    private String status; // "Renting", "Returned", "Overdue"...

    @Column(name = "CustomerID")
    private Integer customerID;

    @Column(name = "CarID")
    private Integer carID;

    // Quan hệ với Car và Customer (tùy chọn)
    @ManyToOne
    @JoinColumn(name = "CarID", insertable = false, updatable = false)
    private Car car;

    @ManyToOne
    @JoinColumn(name = "CustomerID", insertable = false, updatable = false)
    private Customer customer;

    // Constructor rỗng
    public Rent() {}

    // Getter & Setter
    public Integer getRentID() { return rentID; }
    public void setRentID(Integer rentID) { this.rentID = rentID; }

    public LocalDate getRentDate() { return rentDate; }
    public void setRentDate(LocalDate rentDate) { this.rentDate = rentDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public Double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Integer getCustomerID() { return customerID; }
    public void setCustomerID(Integer customerID) { this.customerID = customerID; }

    public Integer getCarID() { return carID; }
    public void setCarID(Integer carID) { this.carID = carID; }

    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}