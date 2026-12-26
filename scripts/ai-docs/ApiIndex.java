import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.source.tree.*;
import com.sun.source.util.DocTrees;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;

import javax.lang.model.element.Modifier;
import javax.tools.*;
import java.io.File;
import java.nio.file.*;
import java.util.*;

import static java.nio.charset.StandardCharsets.UTF_8;

/** Parse declarations only. No annotation processing or loading application classes. */
public class ApiIndex {
  private static final Gson JSON = new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create();

  private static String summary(String doc) {
    return doc == null ? "" : doc.trim().split("(?m)^\\s*@", 2)[0].replaceAll("\\s+", " ").trim();
  }

  private static boolean deprecated(ModifiersTree modifiers, String doc) {
    return modifiers.getAnnotations().stream()
      .anyMatch(a -> a.getAnnotationType().toString().matches("(java\\.lang\\.)?Deprecated"))
      || (doc != null && doc.contains("@deprecated"));
  }

  private static Map<String, Object> describe(CompilationUnitTree unit, ClassTree type, DocTrees docs) {
    Map<String, Object> service = new LinkedHashMap<>();
    String description = docs.getDocComment(TreePath.getPath(unit, type));
    service.put("service", unit.getPackageName() + "." + type.getSimpleName());
    service.put("description", summary(description));
    service.put("deprecated", deprecated(type.getModifiers(), description));
    service.put("extends", type.getImplementsClause().toString());
    List<String> imports = new ArrayList<>();
    unit.getImports().forEach(i -> imports.add(i.getQualifiedIdentifier().toString()));
    service.put("imports", imports);
    List<Map<String, Object>> methods = new ArrayList<>();
    for (Tree member : type.getMembers()) {
      if (!(member instanceof MethodTree)) {
        continue;
      }
      MethodTree method = (MethodTree) member;
      if (method.getModifiers().getFlags().contains(Modifier.STATIC)) {
        continue;
      }
      String doc = docs.getDocComment(TreePath.getPath(unit, method));
      Map<String, Object> row = new LinkedHashMap<>();
      row.put("name", method.getName().toString());
      row.put("description", summary(doc));
      row.put("deprecated", deprecated(method.getModifiers(), doc));
      row.put("typeParameters", method.getTypeParameters().toString());
      List<String> parameters = new ArrayList<>();
      method.getParameters().forEach(p -> parameters.add(p.toString()));
      row.put("parameters", parameters);
      row.put("returnType", method.getReturnType().toString());
      row.put("throws", method.getThrows().toString());
      long pos = docs.getSourcePositions().getStartPosition(unit, method);
      row.put("line", unit.getLineMap().getLineNumber(pos));
      methods.add(row);
    }
    service.put("methods", methods);
    return service;
  }

  public static void main(String[] args) throws Exception {
    Path output = Paths.get(args[0]);
    List<File> sources = new ArrayList<>();
    for (String file : Files.readAllLines(Paths.get(args[1]), UTF_8)) {
      sources.add(new File(file));
    }
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    DiagnosticCollector<JavaFileObject> errors = new DiagnosticCollector<>();
    try (StandardJavaFileManager files = compiler.getStandardFileManager(errors, Locale.ROOT, UTF_8)) {
      JavacTask task = (JavacTask) compiler.getTask(null, files, errors, Arrays.asList("-proc:none"),
          null, files.getJavaFileObjectsFromFiles(sources));
      DocTrees docs = DocTrees.instance(task);
      for (CompilationUnitTree unit : task.parse()) {
        Path source = Paths.get("").toAbsolutePath().relativize(Paths.get(unit.getSourceFile().toUri()));
        for (Tree tree : unit.getTypeDecls()) {
          if (tree.getKind() != Tree.Kind.INTERFACE) {
            continue;
          }
          ClassTree type = (ClassTree) tree;
          if (!type.getModifiers().getFlags().contains(Modifier.PUBLIC)) {
            continue;
          }
          Map<String, Object> data = describe(unit, type, docs);
          data.put("source", source.toString());
          Path folder = Files.createDirectories(output.resolve(source.getName(0)));
          Files.write(folder.resolve(data.get("service") + ".json"), (JSON.toJson(data) + "\n").getBytes(UTF_8));
        }
      }
    }
    for (Diagnostic<?> diagnostic : errors.getDiagnostics()) {
      if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
        throw new IllegalStateException(diagnostic.toString());
      }
    }
  }
}
