package com.dauuniversity.fucar.dao.repository;

import com.dauuniversity.fucar.config.JPAConfig;
import com.dauuniversity.fucar.entity.Review;
import jakarta.persistence.EntityManager;

public class ReviewRepository {

    public void save(Review review) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(review);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }
}