import jakarta.persistence.EntityManagerFactory;

import java.time.LocalDate;
import java.time.Month;

public class Main {

    static void main(String[] args) {

        EntityManagerFactory emf = HibernateUtil.getEntityManagerFactory();
        StudentDao studentDao = new StudentDao(emf);
        HomeworkDao homeworkDao = new HomeworkDao(emf);

        try {
            Student student = new Student("name3", "surname3", "name3@gmail.com");
            studentDao.save(student);

            Homework homework = new Homework("description3", LocalDate.of(2026, Month.JULY, 25), student);
            homeworkDao.save(homework);

            Long studentId = student.getId();
            Student studentFound = studentDao
                    .findById(studentId)
                    .orElseThrow(() -> new DataProcessingException("Student not found with id=" + studentId));

            studentFound.setEmail("updateEmail@gmail.com");
            studentDao.update(studentFound);

            studentDao.deleteById(studentId);

        } catch (DataProcessingException ex) {
            System.err.println("App exception: " + ex.getMessage());
            Throwable cause = ex.getCause();
            while (cause != null) {
                System.err.printf("Cause: [%s] %s\n", cause.getClass().getName(), cause.getMessage());
                cause = cause.getCause();
            }
            ex.printStackTrace();
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
