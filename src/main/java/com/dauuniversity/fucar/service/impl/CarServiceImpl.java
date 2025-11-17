// File: src/main/java/com/dauuniversity/fucar/service/impl/CarServiceImpl.java
package com.dauuniversity.fucar.service.impl;

import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.config.JPAConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class CarServiceImpl {

    public List<Car> getAllCars() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            String jpql = "SELECT c FROM Car c LEFT JOIN FETCH c.producer";
            TypedQuery<Car> query = em.createQuery(jpql, Car.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // THÊM: CẬP NHẬT TRẠNG THÁI XE
    public void updateCarStatus(Integer carId, String status) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Car car = em.find(Car.class, carId);
            if (car != null) {
                car.setStatus(status);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Không thể cập nhật trạng thái xe: " + e.getMessage(), e);
        } finally {
            em.close();
        }
    }
}