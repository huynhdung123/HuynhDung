// File: src/main/java/com/dauuniversity/fucar/entity/CarProducer.java
package com.dauuniversity.fucar.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "carproducer")
public class CarProducer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProducerID")
    private Integer producerID;

    @Column(name = "ProducerName", nullable = false)
    private String producerName;

    // Constructor, getter, setter...

    public Integer getProducerID() { return producerID; }
    public void setProducerID(Integer producerID) { this.producerID = producerID; }

    public String getProducerName() { return producerName; }
    public void setProducerName(String producerName) { this.producerName = producerName; }

    // GHI ĐÈ toString()
    @Override
    public String toString() {
        return producerName != null ? producerName : "Unknown";
    }
}