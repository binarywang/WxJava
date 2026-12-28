import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.DocTrees;
import com.sun.source.util.JavacTask;

import javax.lang.model.element.Modifier;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Shared declaration parser for the JDK-only catalog and the full API index. */
public final class ServiceCatalog {
  private ServiceCatalog() {
  }

  interface Visitor {
    void visit(Path source, CompilationUnitTree unit, ClassTree type, DocTrees docs) throws IOException;
  }

  static boolean isService(Path source, ClassTree type) {
    return source.toString().endsWith("Service.java") && type.getKind() == Tree.Kind.INTERFACE
      && type.getModifiers().getFlags().contains(Modifier.PUBLIC);
  }

  static void scan(Path manifest, Visitor visitor) throws IOException {
    List<File> sources = new ArrayList<>();
    for (String file : Files.readAllLines(manifest, UTF_8)) {
      sources.add(new File(file));
    }
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    DiagnosticCollector<JavaFileObject> errors = new DiagnosticCollector<>();
    try (StandardJavaFileManager files = compiler.getStandardFileManager(errors, Locale.ROOT, UTF_8)) {
      JavacTask task = (JavacTask) compiler.getTask(null, files, errors, Collections.singletonList("-proc:none"),
          null, files.getJavaFileObjectsFromFiles(sources));
      DocTrees docs = DocTrees.instance(task);
      for (CompilationUnitTree unit : task.parse()) {
        Path source = Paths.get("").toAbsolutePath().relativize(Paths.get(unit.getSourceFile().toUri()));
        for (Tree tree : unit.getTypeDecls()) {
          if (tree instanceof ClassTree) {
            visitor.visit(source, unit, (ClassTree) tree, docs);
          }
        }
      }
    }
    for (Diagnostic<?> diagnostic : errors.getDiagnostics()) {
      if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
        throw new IllegalStateException(diagnostic.toString());
      }
    }
  }

  /**
   * Write a temporary source path per service, without resolving any SDK dependencies.
   *
   * @param args output directory and UTF-8 source manifest
   * @throws IOException if a source or output cannot be accessed
   * @throws IllegalStateException if the compiler reports a syntax error
   */
  public static void main(String[] args) throws IOException {
    Path output = Paths.get(args[0]);
    scan(Paths.get(args[1]), (source, unit, type, docs) -> {
      if (isService(source, type)) {
        String name = unit.getPackageName() + "." + type.getSimpleName();
        Path folder = Files.createDirectories(output.resolve(source.getName(0)));
        Files.write(folder.resolve(name + ".txt"), source.toString().replace(File.separatorChar, '/').getBytes(UTF_8));
      }
    });
  }
}
