// src/main/java/com/dauuniversity/fucar/entity/Producer.java
package com.dauuniversity.fucar.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "producer")
public class Producer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProducerID")
    private Integer producerID;

    @Column(name = "ProducerName", nullable = false)
    private String producerName;

    // Constructors
    public Producer() {}

    public Producer(Integer producerID, String producerName) {
        this.producerID = producerID;
        this.producerName = producerName;
    }

    // Getters & Setters
    public Integer getProducerID() { return producerID; }
    public void setProducerID(Integer producerID) { this.producerID = producerID; }
    public String getProducerName() { return producerName; }
    public void setProducerName(String producerName) { this.producerName = producerName; }
}