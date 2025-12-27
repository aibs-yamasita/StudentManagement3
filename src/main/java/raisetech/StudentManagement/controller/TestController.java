
package raisetech.StudentManagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import raisetech.StudentManagement.exception.TestException;

@RestController
public class TestController {

  @GetMapping("/test-error")
  public String throwError() {
    // ここで例外を発生させる
    throw new TestException("これはテスト用の例外です");
  }
}
