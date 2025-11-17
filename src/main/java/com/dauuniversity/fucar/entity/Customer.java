package com.dauuniversity.fucar.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "customer")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CustomerID")
    private Integer customerID;

    @Column(name = "CustomerName", nullable = false, length = 100)
    private String customerName;

    @Column(name = "Mobile", length = 15)
    private String mobile;

    @Column(name = "Birthday")
    private LocalDate birthday;

    @Column(name = "IdentityCard", length = 20)
    private String identityCard;

    @Column(name = "LicenceNumber", length = 20)  // Chính tả trong DB là "Licence" (Anh-Anh)
    private String licenceNumber;

    @Column(name = "LicenceDate")
    private LocalDate licenceDate;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "address")
    private String address;

    @Column(name = "AccountID")
    private Integer accountID;

    // ================ CONSTRUCTOR RỖNG (bắt buộc cho JPA) ================
    public Customer() {}

    // ================ GETTER & SETTER ================
    public Integer getCustomerID() { return customerID; }
    public void setCustomerID(Integer customerID) { this.customerID = customerID; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getMobile() { return mobile; }
    public void setMobile(String mobile) { this.mobile = mobile; }

    public LocalDate getBirthday() { return birthday; }
    public void setBirthday(LocalDate birthday) { this.birthday = birthday; }

    public String getIdentityCard() { return identityCard; }
    public void setIdentityCard(String identityCard) { this.identityCard = identityCard; }

    public String getLicenceNumber() { return licenceNumber; }
    public void setLicenceNumber(String licenceNumber) { this.licenceNumber = licenceNumber; }

    public LocalDate getLicenceDate() { return licenceDate; }
    public void setLicenceDate(LocalDate licenceDate) { this.licenceDate = licenceDate; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public Integer getAccountID() { return accountID; }
    public void setAccountID(Integer accountID) { this.accountID = accountID; }
}