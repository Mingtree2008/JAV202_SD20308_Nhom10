package dao;
 
import java.util.List;
 
import entity.Drink;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import utils.JPAUtil;
 
public class DrinkDAO {
 
    // 1. Lấy danh sách (READ)
    public List<Drink> getAllDrinks() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT d FROM Drink d", Drink.class).getResultList();
        } finally {
            em.close();
        }
    }
 
    // 2. Tìm 1 đồ uống theo ID (Dùng cho chức năng Sửa)
    public Drink findById(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Drink.class, id);
        } finally {
            em.close();
        }
    }
 
    // 3. Thêm mới (CREATE)
    public void insert(Drink drink) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(drink);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
 
    // 4. Cập nhật (UPDATE)
    public void update(Drink drink) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(drink);
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
 
    // 5. Xóa (DELETE)
    public void delete(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Drink drink = em.find(Drink.class, id);
            if (drink != null) {
                em.remove(drink);
            }
            em.getTransaction().commit();
        } catch (Exception e) {
            em.getTransaction().rollback();
            e.printStackTrace();
        } finally {
            em.close();
        }
    }
 
    // FIX: Bỏ filter status vì entity Drink không có field status
    public List<Drink> searchAndPaginate(String name, String typeIdStr, String status, int offset, int limit) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT d FROM Drink d WHERE 1=1");
 
            if (name != null && !name.trim().isEmpty()) {
                jpql.append(" AND d.drinkName LIKE :name");
            }
            if (typeIdStr != null && !typeIdStr.trim().isEmpty()) {
                jpql.append(" AND d.typeId = :typeId");
            }
            // ĐÃ XÓA: filter status — entity Drink không có cột này, giữ lại sẽ crash
 
            TypedQuery<Drink> query = em.createQuery(jpql.toString(), Drink.class);
 
            if (name != null && !name.trim().isEmpty()) {
                query.setParameter("name", "%" + name + "%");
            }
            if (typeIdStr != null && !typeIdStr.trim().isEmpty()) {
                query.setParameter("typeId", Integer.parseInt(typeIdStr));
            }
 
            query.setFirstResult(offset);
            query.setMaxResults(limit);
            return query.getResultList();
        } finally {
            em.close();
        }
    }
 
    public long countSearchDrinks(String name, String typeIdStr, String status) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            StringBuilder jpql = new StringBuilder("SELECT COUNT(d) FROM Drink d WHERE 1=1");
 
            if (name != null && !name.trim().isEmpty()) {
                jpql.append(" AND d.drinkName LIKE :name");
            }
            if (typeIdStr != null && !typeIdStr.trim().isEmpty()) {
                jpql.append(" AND d.typeId = :typeId");
            }
            // ĐÃ XÓA: filter status — entity Drink không có cột này, giữ lại sẽ crash
 
            TypedQuery<Long> query = em.createQuery(jpql.toString(), Long.class);
 
            if (name != null && !name.trim().isEmpty()) {
                query.setParameter("name", "%" + name + "%");
            }
            if (typeIdStr != null && !typeIdStr.trim().isEmpty()) {
                query.setParameter("typeId", Integer.parseInt(typeIdStr));
            }
 
            return query.getSingleResult();
        } finally {
            em.close();
        }
    }
}