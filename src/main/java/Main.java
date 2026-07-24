import java.time.LocalDate;
import java.time.Month;
import java.util.Optional;

public class Main {

    static void main(String[] args) {

        StudentDao studentDao = new StudentDao();
        HomeworkDao homeworkDao = new HomeworkDao();

        try {
            Student student = new Student("name4", "surname4", "name4@gmail.com");
            studentDao.save(student);

            Homework homework = new Homework("description3", LocalDate.of(2026, Month.JULY, 25), student);
            homeworkDao.save(homework);

            Long studentId = student.getId();
            Optional<Student> optionalStudent = studentDao.findById(studentId);
            if (optionalStudent.isPresent()) {
                Student studentFound = optionalStudent.get();
                studentFound.setEmail("updateEmail@gmail.com");
                studentDao.update(studentFound);
            }

            studentDao.deleteById(studentId);

        } catch (DataProcessingException ex) {
            System.err.println(ex.getMessage());
            ex.printStackTrace();
        }
    }
}
