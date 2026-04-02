package dao;

import java.util.List;

import entity.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import utils.JPAUtil;

public class UserDAO {

    public User findByEmail(String email) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<User> q = em.createQuery(
                "SELECT u FROM User u WHERE u.email = :email", User.class);
            q.setParameter("email", email);
            return q.getSingleResult();
        } catch (NoResultException e) {
            return null;
        } finally {
            em.close();
        }
    }
    public void update(User user) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(user);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    // THÊM MỚI: Dùng cho Bài 2 (Phân trang NV)
    public List<User> searchAndPaginateUsers(String name, String email, String status, int offset, int limit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT u FROM User u WHERE 1=1");
            // Giả sử entity User của bạn có biến là fullname. Đổi lại nếu là biến khác (vd: name, username...)
            if (name != null && !name.trim().isEmpty()) jpql.append(" AND u.fullname LIKE :name");
            if (email != null && !email.trim().isEmpty()) jpql.append(" AND u.email LIKE :email");
            if (status != null && !status.trim().isEmpty()) jpql.append(" AND u.status = :status");

            TypedQuery<User> query = em.createQuery(jpql.toString(), User.class);

            if (name != null && !name.trim().isEmpty()) query.setParameter("name", "%" + name + "%");
            if (email != null && !email.trim().isEmpty()) query.setParameter("email", "%" + email + "%");
            if (status != null && !status.trim().isEmpty()) query.setParameter("status", status);

            query.setFirstResult(offset);
            query.setMaxResults(limit);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    public long countSearchUsers(String name, String email, String status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT COUNT(u) FROM User u WHERE 1=1");
            if (name != null && !name.trim().isEmpty()) jpql.append(" AND u.fullname LIKE :name");
            if (email != null && !email.trim().isEmpty()) jpql.append(" AND u.email LIKE :email");
            if (status != null && !status.trim().isEmpty()) jpql.append(" AND u.status = :status");

            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);

            if (name != null && !name.trim().isEmpty()) query.setParameter("name", "%" + name + "%");
            if (email != null && !email.trim().isEmpty()) query.setParameter("email", "%" + email + "%");
            if (status != null && !status.trim().isEmpty()) query.setParameter("status", status);

            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}
