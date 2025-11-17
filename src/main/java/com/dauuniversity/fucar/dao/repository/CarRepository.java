// File: src/main/java/com/dauuniversity/fucar/dao/repository/CarRepository.java
package com.dauuniversity.fucar.dao.repository;

import com.dauuniversity.fucar.entity.Car;
import com.dauuniversity.fucar.config.JPAConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.List;

public class CarRepository {

    // LẤY TẤT CẢ XE
    public List<Car> findAll() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            String jpql = "SELECT c FROM Car c LEFT JOIN FETCH c.producer";
            TypedQuery<Car> query = em.createQuery(jpql, Car.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // THÊM: TÌM XE THEO ID
    public Car findById(Integer carId) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return em.find(Car.class, carId);
        } finally {
            em.close();
        }
    }

    // LƯU XE MỚI
    public void save(Car car) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(car);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // CẬP NHẬT XE
    public void update(Car car) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(car);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // XÓA XE
    public void delete(Integer carId) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            Car car = em.find(Car.class, carId);
            if (car != null) {
                em.remove(car);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}