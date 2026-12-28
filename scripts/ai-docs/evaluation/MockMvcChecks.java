package example.evaluation;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.method.HandlerMethod;
import org.testng.ITestResult;
import org.testng.Reporter;
import org.testng.TestListenerAdapter;
import org.testng.TestNG;

import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.JavaCompiler;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.nio.file.Files;
import java.util.Collections;
import java.util.Set;
import java.util.TreeSet;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Exercise a temporary copy of a trusted submission. Never include this helper in the public exercise. */
public final class MockMvcChecks {
  private static final String CHANGED = MockMvcChecks.class.getName();
  private static int target;
  private static volatile boolean exercised;

  private MockMvcChecks() {
  }

  private static void prepare(File sourceFile, File output) throws Exception {
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    try (StandardJavaFileManager files = compiler.getStandardFileManager(null, null, UTF_8)) {
      JavacTask task = (JavacTask) compiler.getTask(null, files, null, Collections.singletonList("-proc:none"),
          null, files.getJavaFileObjects(sourceFile));
      CompilationUnitTree unit = task.parse().iterator().next();
      task.analyze();
      Trees trees = Trees.instance(task);
      Set<Integer> ends = new TreeSet<>(Collections.reverseOrder());
      new TreePathScanner<Void, Void>() {
        @Override
        public Void visitMethodInvocation(MethodInvocationTree node, Void unused) {
          Element method = trees.getElement(getCurrentPath());
          if (method != null && method.getSimpleName().contentEquals("perform")
              && method.getEnclosingElement() instanceof TypeElement
              && ((TypeElement) method.getEnclosingElement()).getQualifiedName()
                  .contentEquals("org.springframework.test.web.servlet.MockMvc")) {
            ends.add(Math.toIntExact(trees.getSourcePositions().getEndPosition(unit, node)));
          }
          return super.visitMethodInvocation(node, unused);
        }
      }.scan(unit, null);
      StringBuilder text = new StringBuilder(unit.getSourceFile().getCharContent(true));
      for (int end : ends) {
        text.insert(end, ".andDo(example.evaluation.MockMvcChecks::check)");
      }
      Files.write(output.toPath(), text.toString().getBytes(UTF_8));
    }
  }

  /**
   * Change one response category before the submitted result assertions run.
   *
   * @param result the result of the submitted MockMvc call
   */
  public static void check(MvcResult result) {
    MockHttpServletResponse response = result.getResponse();
    if (target == 0 || response.getStatus() != target || !"POST".equals(result.getRequest().getMethod())
        || !"/wechat/miniapp/login".equals(result.getRequest().getRequestURI())
        || !(result.getHandler() instanceof HandlerMethod)) {
      return;
    }
    HandlerMethod method = (HandlerMethod) result.getHandler();
    if (!"example.wxjava.MiniappLoginController".equals(method.getBeanType().getName())) {
      return;
    }
    ITestResult test = Reporter.getCurrentTestResult();
    if (test == null) {
      return;
    }
    int replacement = target == 200 ? 502 : 200;
    boolean committed = response.isCommitted();
    response.setCommitted(false);
    response.setStatus(replacement);
    response.setCommitted(committed);
    if (response.getStatus() == replacement) {
      test.setAttribute(CHANGED, Boolean.TRUE);
      exercised = true;
    }
  }

  /**
   * Prepare a copy or run one independent TestNG pass in this process.
   *
   * @param args source and destination files, or zero for the control run or the HTTP status to replace
   * @throws Exception if parsing the test or loading its class fails
   */
  public static void main(String[] args) throws Exception {
    if (args.length == 2) {
      prepare(new File(args[0]), new File(args[1]));
      return;
    }
    target = Integer.parseInt(args[0]);
    TestListenerAdapter listener = new TestListenerAdapter();
    TestNG tests = new TestNG();
    tests.setUseDefaultListeners(false);
    tests.setVerbose(0);
    tests.addListener(listener);
    tests.setTestClasses(new Class<?>[]{Class.forName("example.wxjava.MiniappLoginTest")});
    tests.run();
    if (target == 0) {
      System.exit(tests.getStatus() == 0 && !listener.getPassedTests().isEmpty() ? 10 : 1);
    }
    if (tests.getStatus() == 0) {
      System.exit(exercised ? 11 : 12);
    }
    // A timeout, a skipped test or an unrelated failure provides no evidence of an assertion.
    for (ITestResult failed : listener.getFailedTests()) {
      if (!Boolean.TRUE.equals(failed.getAttribute(CHANGED)) || !(failed.getThrowable() instanceof AssertionError)) {
        System.exit(1);
      }
    }
    System.exit(tests.getStatus() == 1 && !listener.getFailedTests().isEmpty() ? 13 : 1);
  }
}
