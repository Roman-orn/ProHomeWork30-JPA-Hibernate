import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

import java.util.List;
import java.util.Optional;

public class StudentDao {

    private final EntityManagerFactory emf;

    public StudentDao(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public Student save(Student entity) {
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
        try (EntityManager manager = emf.createEntityManager()) {
            Student student = manager.find(Student.class, id);
            return Optional.ofNullable(student);
        } catch (Exception ex) {
            throw new DataProcessingException("Failed to find student with id=" + id, ex);
        }
    }

    public void update(Student entity) {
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

    public boolean deleteById(Long id) {
        try (EntityManager manager = emf.createEntityManager()) {
            Student student = manager.find(Student.class, id);
            if (student == null) {
                return false;
            }

            EntityTransaction transaction = manager.getTransaction();
            try {
                transaction.begin();
                manager.remove(student);
                transaction.commit();
                return true;
            } catch (Exception ex) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw new DataProcessingException("Database error during delete for student with id=" + id, ex);
            }
        }
    }

    public Optional<Student> findByEmail(String email) {
        try (EntityManager manager = emf.createEntityManager()) {
            Student student = manager
                    .createQuery("FROM Student s WHERE s.email = :email", Student.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.of(student);
        } catch (NoResultException ex) {
            return Optional.empty();
        } catch (Exception ex) {
            throw new DataProcessingException("Database error when searching for a student by email=" + email, ex);
        }
    }

    public List<Student> findAll() {
        try (EntityManager manager = emf.createEntityManager()) {
            return manager
                    .createQuery("FROM Student", Student.class)
                    .getResultList();
        } catch (Exception ex) {
            throw new DataProcessingException("Database error while retrieving the list of all students", ex);
        }
    }
}
