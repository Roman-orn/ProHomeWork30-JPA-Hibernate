import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class HomeworkDao {

    public Homework save(Homework entity) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.persist(entity);
                transaction.commit();
                return entity;
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during to save the homework", ex);
            }
        }
    }

    public Optional<Homework> findById(Long id) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            Homework homework = manager.find(Homework.class, id);
            return Optional.ofNullable(homework);
        } catch (Exception ex) {
            throw new DataProcessingException("Failed to find homework with id=" + id, ex);
        }
    }

    public void update(Homework entity) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            if (entity.getId() == null || manager.find(Homework.class, entity.getId()) == null) {
                throw new DataProcessingException("Failed to update homework. Homework not found");
            }

            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.merge(entity);
                transaction.commit();
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during update for homework ID=" + entity.getId(), ex);
            }
        }
    }

    public void deleteById(Long id) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            Homework homework = manager.find(Homework.class, id);
            if (homework == null) {
                throw new DataProcessingException(String.format("Failed to delete the homework. Homework with ID=%d not found.", id));
            }

            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.remove(homework);
                transaction.commit();
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during delete for homework with id=" + id, ex);
            }
        }
    }
}
