import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class StudentDao {

    public Student save(Student entity) {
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
                throw new DataProcessingException("Database error during to save the student: " + entity.getLastName(), ex);
            }
        }
    }

    public Optional<Student> findById(Long id) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            Student student = manager.find(Student.class, id);
            return Optional.ofNullable(student);
        } catch (Exception ex) {
            throw new DataProcessingException("Failed to find student with id=" + id, ex);
        }
    }

    public void update(Student entity) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            if (entity.getId() == null || manager.find(Student.class, entity.getId()) == null) {
                throw new DataProcessingException("Failed to update student. Student not found");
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
                throw new DataProcessingException("Database error during update for student ID=" + entity.getId(), ex);
            }
        }
    }

    public void deleteById(Long id) {
        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        try (EntityManager manager = emf.createEntityManager()) {
            Student student = manager.find(Student.class, id);
            if (student == null) {
                throw new DataProcessingException(String.format("Failed to delete the student. Student with ID=%d not found.", id));
            }

            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.remove(student);
                transaction.commit();
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during delete for student with id=" + id, ex);
            }
        }
    }
}
