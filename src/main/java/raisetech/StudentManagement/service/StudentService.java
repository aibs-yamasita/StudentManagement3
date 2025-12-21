package raisetech.StudentManagement.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;

@Service
public class StudentService {

  private StudentRepository repository;

  @Autowired
  public StudentService(StudentRepository repository) {

    this.repository = repository;
  }


  public List<Student> searchStudentList() {

    return repository.search();
  }

  public StudentDetail searchStudent(String id) {
    Student student = repository.searchStudent(id);
    List<StudentCourse> studentCourseList = repository.searchStudentCoursesList(student.getId());
    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(student);
    studentDetail.setStudentCourseList(studentCourseList);
    return studentDetail;

  }


  public List<StudentCourse> searchStudentsCourseList() {
    return repository.searchStudentCourseList();
  }

  /**
   * 受講生詳細の登録を行います。
   * 受講生と受講生コース情報を個別に登録し、受講生コース情報には受講生情報を紐づける値とコース開始日、コース終了日を設定します。
   *
   * @param studentDetail　受講生詳細
   * @return 登録情報を付与した受講生詳細
   *
   */
  @Transactional
  public StudentDetail registerStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();
    repository.registerStudent(student);
    //TODO :コース情報登録も行う。
    studentDetail.getStudentCourseList().forEach(studentCourses -> {
      initStudentsCourse(studentCourses, student);
      repository.registerStudentCourse(studentCourses);
    });

    return studentDetail;
  }

  /**
   * 受講生コース情報を登録する際の初期情報を設置する。
   *
   * @param studentsCourses　受講生コース情報
   * @param student　受講生
   */
  private void initStudentsCourse(StudentCourse studentsCourses, Student student) {
    LocalDateTime now = LocalDateTime.now();

    studentsCourses.setStudentId(student.getId());
    studentsCourses.setCourseStartAt(now);
    studentsCourses.setCourseEndAt(now.plusYears(1));
  }

  /**
   * 受講生詳細の更新を行います。
   * 受講生と受講生コース情報をそれぞれ更新します。
   * @param studentDetail　受講生詳細
   */

  @Transactional
  public void updateStudent(StudentDetail studentDetail) {
    repository.updateStudent(studentDetail.getStudent());
    //TODO :コース情報登録も行う。
    studentDetail.getStudentCourseList().forEach(studentsCourses -> repository.updateStudentCourse(studentsCourses));
  }
}

