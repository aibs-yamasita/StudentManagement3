
package raisetech.StudentManagement.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;

@Service
public class StudentService {

  private final StudentRepository repository;
  private final StudentConverter converter;

  // ★ Converter を注入する 2 引数コンストラクタ（テストの new と一致）
  public StudentService(StudentRepository repository, StudentConverter converter) {
    this.repository = repository;
    this.converter = converter;
  }

  /** 受講生「詳細」一覧の取得（学生一覧＋全コース一覧を結合して返す） */
  public List<StudentDetail> searchStudentList() {
    List<Student> students = repository.search();
    List<StudentCourse> courses = repository.searchAllStudentCourses(); // ← 全件取得（Repository に追加）
    return converter.convertStudentDetails(students, courses);
  }

  /** 受講生詳細の取得（受講生＋その受講生のコース一覧） */
  public StudentDetail searchStudent(String id) {
    Student student = repository.searchStudent(id);
    List<StudentCourse> studentCourseList = repository.searchStudentCoursesList(student.getId());

    StudentDetail studentDetail = new StudentDetail();
    studentDetail.setStudent(student);
    studentDetail.setStudentCourseList(studentCourseList);
    return studentDetail;
  }

  /** 特定受講生IDのコース一覧（補助メソッド） */
  public List<StudentCourse> searchStudentsCourseList(String studentId) {
    return repository.searchStudentCoursesList(studentId);
  }

  /** 受講生詳細の登録（受講生＋コース） */
  @Transactional
  public StudentDetail registerStudent(StudentDetail studentDetail) {
    Student student = studentDetail.getStudent();
    repository.registerStudent(student);

    studentDetail.getStudentCourseList().forEach(studentCourse -> {
      initStudentsCourse(studentCourse, student);
      repository.registerStudentCourse(studentCourse);
    });

    return studentDetail;
  }

  /** コース登録時の初期設定 */
  private void initStudentsCourse(StudentCourse studentsCourses, Student student) {
    LocalDateTime now = LocalDateTime.now();
    studentsCourses.setStudentId(student.getId());
    studentsCourses.setCourseStartAt(now);
    studentsCourses.setCourseEndAt(now.plusYears(1));
  }

  /** 受講生詳細の更新（受講生＋コース） */
  @Transactional
  public void updateStudent(StudentDetail studentDetail) {
    repository.updateStudent(studentDetail.getStudent());
    studentDetail.getStudentCourseList()
        .forEach(studentsCourses -> repository.updateStudentCourse(studentsCourses));
  }
}

