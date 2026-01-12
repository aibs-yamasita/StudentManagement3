
package raisetech.StudentManagement.service;

import static org.junit.jupiter.api.Assertions.*;                 // ← assert 系
import static org.mockito.ArgumentMatchers.*;                    // ← any(...) 等
import static org.mockito.Mockito.*;                             // ← when, verify, verifyNoInteractions, times

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import raisetech.StudentManagement.controller.converter.StudentConverter;
import raisetech.StudentManagement.data.Student;
import raisetech.StudentManagement.data.StudentCourse;
import raisetech.StudentManagement.domain.StudentDetail;
import raisetech.StudentManagement.repository.StudentRepository;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

  @Mock
  private StudentRepository repository;

  @Mock
  private StudentConverter converter;

  private StudentService sut;

  @BeforeEach
  void setUp() {
    sut = new StudentService(repository, converter);
  }

  /** 受講生一覧検索：Repository と Converter が呼ばれることを確認 */
  @Test
  void 受講生一覧検索_repositoryとconverterが1回ずつ呼ばれること() {
    // Arrange
    List<Student> studentList = new ArrayList<>();
    List<StudentCourse> studentCourseList = new ArrayList<>();
    List<StudentDetail> expected = new ArrayList<>();

    when(repository.search()).thenReturn(studentList);
    when(repository.searchAllStudentCourses()).thenReturn(studentCourseList);
    when(converter.convertStudentDetails(studentList, studentCourseList)).thenReturn(expected);

    // Act
    List<StudentDetail> actual = sut.searchStudentList();

    // Assert
    verify(repository, times(1)).search();
    verify(repository, times(1)).searchAllStudentCourses();
    verify(converter, times(1)).convertStudentDetails(studentList, studentCourseList);
    assertEquals(expected, actual); // 戻り値の一致も確認
  }

  /** searchStudent：指定IDの受講生詳細が返ること */
  @Test
  void searchStudent_指定IDの受講生詳細が返ること() {
    // Arrange
    String id = "S-001";
    Student student = new Student();
    student.setId("123");

    List<StudentCourse> courses = new ArrayList<>();
    StudentCourse c1 = new StudentCourse();
    c1.setCourseName("Java基礎");
    courses.add(c1);

    when(repository.searchStudent(id)).thenReturn(student);
    when(repository.searchStudentCoursesList(student.getId())).thenReturn(courses);

    // Act
    StudentDetail actual = sut.searchStudent(id);

    // Assert
    assertNotNull(actual);
    assertEquals(student, actual.getStudent());
    assertEquals(courses, actual.getStudentCourseList());

    verify(repository, times(1)).searchStudent(id);
    verify(repository, times(1)).searchStudentCoursesList(student.getId());
    verifyNoInteractions(converter); // Converter は使われない
  }

  /** registerStudent：受講生とコースが登録され、初期値が設定されること */
  @Test
  void registerStudent_受講生とコースが登録され初期値が設定されること() {
    // Arrange
    Student student = new Student();
    student.setId("234");

    StudentCourse c1 = new StudentCourse();
    c1.setCourseName("SQL");
    StudentCourse c2 = new StudentCourse();
    c2.setCourseName("Spring入門");

    StudentDetail input = new StudentDetail();
    input.setStudent(student);
    input.setStudentCourseList(List.of(c1, c2));

    // Act
    StudentDetail actual = sut.registerStudent(input);

    // Assert（戻り値）
    assertSame(input, actual); // 同じインスタンスが返る設計
    assertEquals(2, actual.getStudentCourseList().size());

    // 初期化（studentId / start / end）
    for (StudentCourse sc : actual.getStudentCourseList()) {
      assertEquals(student.getId(), sc.getStudentId(), "studentId がセットされる");
      assertNotNull(sc.getCourseStartAt(), "courseStartAt がセットされる");
      assertNotNull(sc.getCourseEndAt(), "courseEndAt がセットされる");
    }

    // 呼び出し検証
    verify(repository, times(1)).registerStudent(student);
    verify(repository, times(2)).registerStudentCourse(any(StudentCourse.class));
    verifyNoInteractions(converter);
  }

  /** updateStudent：受講生とコースが更新されること（void） */
  @Test
  void updateStudent_受講生とコースが更新されること() {
    // Arrange
    Student student = new Student();
    student.setId("345");

    StudentCourse c1 = new StudentCourse();
    c1.setStudentId(student.getId());
    c1.setCourseName("ネットワーク");

    StudentCourse c2 = new StudentCourse();
    c2.setStudentId(student.getId());
    c2.setCourseName("セキュリティ");

    StudentDetail input = new StudentDetail();
    input.setStudent(student);
    input.setStudentCourseList(List.of(c1, c2));

    // Act
    sut.updateStudent(input); // void

    // Assert（呼び出し検証）
    verify(repository, times(1)).updateStudent(student);
    verify(repository, times(2)).updateStudentCourse(any(StudentCourse.class));
    verifyNoInteractions(converter);
  }
}

