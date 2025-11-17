// File: src/main/java/com/dauuniversity/fucar/dao/repository/RentRepository.java
package com.dauuniversity.fucar.dao.repository;

import com.dauuniversity.fucar.entity.Rent;
import com.dauuniversity.fucar.config.JPAConfig;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import java.util.ArrayList;
import java.util.List;

public class RentRepository {

	public List<Rent> findByAccountID(Integer accountID) {
	    EntityManager em = JPAConfig.getEntityManager();
	    try {
	        String jpql = """
	            SELECT r FROM Rent r 
	            WHERE r.customerID IN (
	                SELECT c.customerID FROM Customer c 
	                WHERE c.accountID = :accountID
	            )
	            ORDER BY r.rentDate DESC
	            """;

	        return em.createQuery(jpql, Rent.class)
	                 .setParameter("accountID", accountID)
	                 .getResultList();

	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ArrayList<>();
	    } finally {
	        em.close();
	    }
	}

	public List<Rent> findAllWithDetails() {
	    EntityManager em = JPAConfig.getEntityManager();
	    try {
	        String jpql = """
	            SELECT r FROM Rent r
	            LEFT JOIN FETCH r.car c
	            LEFT JOIN FETCH c.producer
	            LEFT JOIN FETCH r.customer
	            ORDER BY r.rentID
	            """;
	        return em.createQuery(jpql, Rent.class).getResultList();
	    } catch (Exception e) {
	        e.printStackTrace();
	        return new ArrayList<>();
	    } finally {
	        em.close();
	    }
	}

    // 2. LƯU HỢP ĐỒNG MỚI (khi thuê xe)
    public void save(Rent rent) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(rent);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // 3. CẬP NHẬT HỢP ĐỒNG (khi trả xe, hủy, v.v.)
    public void update(Rent rent) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(rent);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // 4. KIỂM TRA XE ĐANG ĐƯỢC THUÊ HAY CHƯA (dùng khi xóa xe)
    public boolean existsByCarID(Integer carID) {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            String jpql = "SELECT COUNT(r) > 0 FROM Rent r WHERE r.carID = :carID AND r.status NOT IN ('Returned', 'Cancelled')";
            return em.createQuery(jpql, Boolean.class)
                     .setParameter("carID", carID)
                     .getSingleResult();
        } finally {
            em.close();
        }
    }

    // 5. (TÙY CHỌN) LẤY TẤT CẢ HỢP ĐỒNG (dùng cho Admin nếu cần)
    public List<Rent> findAll() {
        EntityManager em = JPAConfig.getEntityManager();
        try {
            return em.createQuery("SELECT r FROM Rent r", Rent.class).getResultList();
        } finally {
            em.close();
        }
    }
}