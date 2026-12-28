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

  private static void collectBeans(ClassTree type, String parent, Map<String, Object> beans) {
    String name = parent + "." + type.getSimpleName();
    Map<String, Object> bean = new LinkedHashMap<>();
    if (type.getExtendsClause() != null) {
      bean.put("extends", type.getExtendsClause().toString());
    }
    List<Map<String, String>> fields = new ArrayList<>();
    for (Tree member : type.getMembers()) {
      if (member instanceof ClassTree && member.getKind() == Tree.Kind.CLASS) {
        collectBeans((ClassTree) member, name, beans);
      }
      if (!(member instanceof VariableTree)) {
        continue;
      }
      VariableTree variable = (VariableTree) member;
      Set<Modifier> flags = variable.getModifiers().getFlags();
      if (flags.contains(Modifier.STATIC) || flags.contains(Modifier.TRANSIENT)) {
        continue;
      }
      Map<String, String> field = new LinkedHashMap<>();
      field.put("name", variable.getName().toString());
      field.put("type", variable.getType().toString());
      for (AnnotationTree annotation : variable.getModifiers().getAnnotations()) {
        String kind = annotation.getAnnotationType().toString();
        kind = kind.substring(kind.lastIndexOf('.') + 1);
        if (kind.equals("SerializedName") || kind.equals("JsonProperty")
          || kind.equals("XStreamAlias") || kind.equals("WxXmlAlias")) {
          field.put(kind, annotation.toString());
        }
      }
      fields.add(field);
    }
    bean.put("fields", fields);
    beans.put(name, bean);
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
          String pkg = unit.getPackageName() + ".";
          boolean bean = tree.getKind() == Tree.Kind.CLASS && pkg.contains(".bean.");
          boolean config = (tree.getKind() == Tree.Kind.CLASS || tree.getKind() == Tree.Kind.INTERFACE)
            && pkg.contains(".config.");
          if ((bean || config)
              && source.getFileName().toString().equals(((ClassTree) tree).getSimpleName() + ".java")) {
            Map<String, Object> beans = new TreeMap<>();
            collectBeans((ClassTree) tree, unit.getPackageName().toString(), beans);
            String name = unit.getPackageName() + "." + ((ClassTree) tree).getSimpleName();
            Path folder = Files.createDirectories(output.resolve(source.getName(0)).resolve("fields"));
            Files.write(folder.resolve(name + ".json"), JSON.toJson(beans).getBytes(UTF_8));
          }
          if (tree.getKind() != Tree.Kind.INTERFACE || !source.toString().endsWith("Service.java")) {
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
