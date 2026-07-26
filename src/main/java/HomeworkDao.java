import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class HomeworkDao {

    private final EntityManagerFactory emf;

    public HomeworkDao(EntityManagerFactory emf) {
        this.emf = HibernateUtil.getEntityManagerFactory();
    }

    public Homework save(Homework entity) {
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
        try (EntityManager manager = emf.createEntityManager()) {
            Homework homework = manager.find(Homework.class, id);
            return Optional.ofNullable(homework);
        } catch (Exception ex) {
            throw new DataProcessingException("Failed to find homework with id=" + id, ex);
        }
    }

    public void update(Homework entity) {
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

    public boolean deleteById(Long id) {
        try (EntityManager manager = emf.createEntityManager()) {
            Homework homework = manager.find(Homework.class, id);
            if (homework == null) {
                return false;
            }

            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.remove(homework);
                transaction.commit();
                return true;
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during delete for homework with id=" + id, ex);
            }
        }
    }
}
