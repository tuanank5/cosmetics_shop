import java.nio.file.*;
import java.util.*;
import javax.tools.*;
import com.sun.source.tree.*;
import com.sun.source.util.*;

/** Read-only Java 21 syntax inventory. Run from the repository root. */
class JavaInventory {
    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        boolean clones = Arrays.asList(args).contains("--duplicates");
        var bodies = new LinkedHashMap<String,List<String>>();
        try (var files = compiler.getStandardFileManager(null, Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8);
             var paths = Files.walk(Path.of("src"))) {
            var sources = paths.filter(p -> p.toString().endsWith(".java")).sorted().toList();
            var diagnostics = new DiagnosticCollector<JavaFileObject>();
            var task = (JavacTask) compiler.getTask(null, files, diagnostics, List.of("-proc:none"), null,
                    files.getJavaFileObjectsFromPaths(sources));
            var positions = Trees.instance(task).getSourcePositions();
            for (var unit : task.parse()) {
                var file = Path.of("").toAbsolutePath().relativize(Path.of(unit.getSourceFile().toUri()));
                new TreeScanner<Void,Void>() {
                    void emit(Tree tree, String kind, String name, String details) {
                        if (clones) return;
                        long line = unit.getLineMap().getLineNumber(positions.getStartPosition(unit, tree));
                        System.out.printf("%s\t%d\t%s\t%s\t%s%n", file.toString().replace('\\','/'), line, kind, name, details);
                    }
                    public Void visitClass(ClassTree c, Void v) {
                        emit(c, c.getKind().name(), c.getSimpleName().toString(), "");
                        return super.visitClass(c, v);
                    }
                    public Void visitMethod(MethodTree m, Void v) {
                        if (clones && file.startsWith(Path.of("src/main")) && m.getBody()!=null) {
                            String body=m.getBody().toString();
                            if (body.length()>=100) {
                                long line=unit.getLineMap().getLineNumber(positions.getStartPosition(unit,m));
                                bodies.computeIfAbsent(body,k->new ArrayList<>()).add(file.toString().replace('\\','/')+":"+line+" "+m.getName());
                            }
                        }
                        emit(m, m.getReturnType()==null ? "CTOR" : "METHOD", m.getName().toString(),
                            m.getModifiers().getFlags() + " " + m.getModifiers().getAnnotations().stream()
                              .map(a -> a.getAnnotationType().toString()).toList());
                        return super.visitMethod(m, v);
                    }
                }.scan(unit,null);
            }
            for (var d : diagnostics.getDiagnostics())
                if (d.getKind()==Diagnostic.Kind.ERROR) throw new IllegalStateException(d.toString());
            if (clones) bodies.values().stream().filter(group -> group.size()>1)
                    .forEach(group -> System.out.println(String.join(" | ",group)));
        }
    }
}
