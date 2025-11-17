package com.dauuniversity.fucar.dao.repository;

import com.dauuniversity.fucar.config.HibernateConfig;
import com.dauuniversity.fucar.config.JPAConfig;
import com.dauuniversity.fucar.entity.CarProducer;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

public class CarProducerRepository {


	    public CarProducer findById(Integer id) {
	        EntityManager em = JPAConfig.getEntityManager();
	        try {
	            return em.find(CarProducer.class, id);
	        } finally {
	            em.close();
	        }
	    }

	    public List<CarProducer> findAll() {
	        EntityManager em = JPAConfig.getEntityManager();
	        try {
	            String jpql = "SELECT p FROM CarProducer p ORDER BY p.producerName";
	            TypedQuery<CarProducer> query = em.createQuery(jpql, CarProducer.class);
	            return query.getResultList();
	        } finally {
	            em.close();
	        }
	    }
}