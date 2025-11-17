// File: src/main/java/com/dauuniversity/fucar/entity/Review.java
package com.dauuniversity.fucar.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "review")
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ReviewID")
    private Integer reviewID;

    @ManyToOne
    @JoinColumn(name = "CustomerID")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "CarID")
    private Car car;

    @Column(name = "ReviewStar")
    private Integer reviewStar;

    @Column(name = "Comment")
    private String comment;

    // Getters & Setters
    public Integer getReviewID() { return reviewID; }
    public void setReviewID(Integer reviewID) { this.reviewID = reviewID; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public Car getCar() { return car; }
    public void setCar(Car car) { this.car = car; }

    public Integer getReviewStar() { return reviewStar; }
    public void setReviewStar(Integer reviewStar) { this.reviewStar = reviewStar; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
}