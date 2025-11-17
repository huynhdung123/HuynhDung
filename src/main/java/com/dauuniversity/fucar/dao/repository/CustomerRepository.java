// File: src/main/java/com/dauuniversity/fucar/dao/repository/CustomerRepository.java
package com.dauuniversity.fucar.dao.repository;

import com.dauuniversity.fucar.config.JPAConfig;
import com.dauuniversity.fucar.entity.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

public class CustomerRepository {

	public Integer findCustomerIDByAccountID(Integer accountID) {
	    EntityManager em = JPAConfig.getEntityManager();
	    try {
	        String jpql = "SELECT c.customerID FROM Customer c WHERE c.accountID = :accountID";
	        return em.createQuery(jpql, Integer.class)
	                 .setParameter("accountID", accountID)
	                 .getSingleResult();
	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    } finally {
	        em.close();
	    }
	}
	
	public Customer findByAccountID(Integer accountID) {
	    if (accountID == null) return null;
	    EntityManager em = JPAConfig.getEntityManager();
	    try {
	        String jpql = "SELECT c FROM Customer c WHERE c.accountID = :accountID";
	        TypedQuery<Customer> query = em.createQuery(jpql, Customer.class);
	        query.setParameter("accountID", accountID);
	        return query.setMaxResults(1).getResultList().stream().findFirst().orElse(null);
	        // → KHÔNG NỔ NỮA, CHỈ TRẢ VỀ NULL THÔI!!!
	    } catch (Exception e) {
	        e.printStackTrace();
	        return null;
	    } finally {
	        em.close();
	    }
	}
}