// Tạo file BaseRepository.java nếu chưa có
package com.dauuniversity.fucar.dao.repository;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

import com.dauuniversity.fucar.config.JPAConfig;

import jakarta.persistence.EntityManager;

import java.util.List;

public class BaseRepository<T> {
    protected static final SessionFactory sessionFactory = new Configuration().configure().buildSessionFactory();
    private final Class<T> entityClass;

    public BaseRepository(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    public List<T> findAll() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            String jpql = "FROM " + entityClass.getSimpleName();
            return em.createQuery(jpql, entityClass).getResultList();
        } finally {
            em.close();
        }
    }

    // Thêm các hàm save, update, delete nếu cần...
}