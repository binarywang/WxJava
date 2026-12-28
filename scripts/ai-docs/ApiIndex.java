import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.source.tree.*;
import com.sun.source.util.DocTrees;
import com.sun.source.util.TreePath;

import javax.lang.model.element.Modifier;
import java.io.File;
import java.io.IOException;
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

  /**
   * Generate the method and field index from the same declarations as the standalone catalog.
   *
   * @param args output directory and UTF-8 source manifest
   * @throws IOException if reading sources or writing index entries fails
   * @throws IllegalStateException if the compiler reports a syntax error
   */
  public static void main(String[] args) throws IOException {
    Path output = Paths.get(args[0]);
    ServiceCatalog.scan(Paths.get(args[1]), (source, unit, type, docs) -> {
      String pkg = unit.getPackageName() + ".";
      boolean bean = type.getKind() == Tree.Kind.CLASS && pkg.contains(".bean.");
      boolean config = (type.getKind() == Tree.Kind.CLASS || type.getKind() == Tree.Kind.INTERFACE)
        && pkg.contains(".config.");
      if ((bean || config) && source.getFileName().toString().equals(type.getSimpleName() + ".java")) {
        Map<String, Object> beans = new TreeMap<>();
        collectBeans(type, unit.getPackageName().toString(), beans);
        String name = pkg + type.getSimpleName();
        Path folder = Files.createDirectories(output.resolve(source.getName(0)).resolve("fields"));
        Files.write(folder.resolve(name + ".json"), JSON.toJson(beans).getBytes(UTF_8));
      }
      if (ServiceCatalog.isService(source, type)) {
        Map<String, Object> data = describe(unit, type, docs);
        data.put("source", source.toString().replace(File.separatorChar, '/'));
        Path folder = Files.createDirectories(output.resolve(source.getName(0)));
        Files.write(folder.resolve(data.get("service") + ".json"), (JSON.toJson(data) + "\n").getBytes(UTF_8));
      }
    });
  }
}
