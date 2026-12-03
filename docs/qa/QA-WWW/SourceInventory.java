import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.Pattern;
import javax.tools.ToolProvider;

/** Emits a UTF-8 TSV of mapped Java handlers and JUnit declarations from the current source. */
class SourceInventory {
    private static final Set<String> MAPPINGS = Set.of("RequestMapping", "GetMapping", "PostMapping",
        "PutMapping", "PatchMapping", "DeleteMapping");
    private static final Set<String> TESTS = Set.of("Test", "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate");
    private static final Pattern QUOTED = Pattern.compile("\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Pattern DEPENDENCY = Pattern.compile("\\b(\\w+)\\.(\\w+)\\(");
    private static final Pattern LOCAL_CALL = Pattern.compile("(?<![.\\w])(\\w+)\\(");
    private static final Pattern RESPONSE = Pattern.compile(
        "(?:ResponseEntity\\.(\\w+)\\(|HttpStatus\\.(\\w+)|\\breturn \"([^\"]+)\")");
    private static final Pattern SENSITIVE_ASSERTION = Pattern.compile(
        "password|matKhau|secret|token|signature|authorization|api.?key|[^\\s]+@[^\\s]+\\.[a-z]{2,}",
        Pattern.CASE_INSENSITIVE);

    public static void main(String[] args) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        try (var files = compiler.getStandardFileManager(null, Locale.ROOT, StandardCharsets.UTF_8);
             var paths = Files.walk(Path.of("src"));
             var out = Files.newBufferedWriter(Path.of(args[0]), StandardCharsets.UTF_8)) {
            var sources = paths.filter(p -> p.toString().endsWith(".java")).sorted().toList();
            var task = (JavacTask) compiler.getTask(null, files, null, List.of("-proc:none"), null,
                files.getJavaFileObjectsFromPaths(sources));
            var positions = Trees.instance(task).getSourcePositions();
            for (var unit : task.parse()) {
                String file = Path.of("").toAbsolutePath().relativize(Path.of(unit.getSourceFile().toUri()))
                    .toString().replace('\\', '/');
                new TreePathScanner<Void, Void>() {
                    @Override public Void visitMethod(MethodTree method, Void unused) {
                        if (!(getCurrentPath().getParentPath().getLeaf() instanceof ClassTree type)) {
                            return super.visitMethod(method, unused);
                        }
                        String body = Objects.toString(method.getBody(), "");
                        String name = method.getName().toString();
                        String owner = type.getSimpleName().toString();
                        String line = Long.toString(unit.getLineMap().getLineNumber(positions.getStartPosition(unit, method)));
                        for (var annotation : method.getModifiers().getAnnotations()) {
                            String kind = simple(annotation);
                            if (file.startsWith("src/test") && TESTS.contains(kind)) {
                                emit("test", file, line, owner, name, kind, type.getModifiers().getAnnotations().toString(),
                                    method.getModifiers().getAnnotations().toString(), testEvidence(body));
                            } else if (file.startsWith("src/main") && MAPPINGS.contains(kind)) {
                                List<String> prefixes = type.getModifiers().getAnnotations().stream()
                                    .filter(a -> simple(a).equals("RequestMapping")).findFirst()
                                    .map(a -> routes(a, type)).orElse(List.of(""));
                                String typeAnnotations = type.getModifiers().getAnnotations().toString();
                                String methodAnnotations = method.getModifiers().getAnnotations().toString();
                                var fields = new LinkedHashMap<String, String>();
                                var methods = new LinkedHashMap<String, String>();
                                for (var member : type.getMembers()) {
                                    if (member instanceof VariableTree variable) {
                                        fields.put(variable.getName().toString(), variable.getType().toString());
                                    } else if (member instanceof MethodTree local && local.getBody() != null) {
                                        methods.put(local.getName().toString(), local.getBody().toString());
                                    }
                                }
                                String handlerCode = withHelpers(body, methods, new HashSet<>(Set.of(name)));
                                var prefix = kind.equals("RequestMapping") ? attr(annotation, "method")
                                    : kind.replace("Mapping", "").toUpperCase(Locale.ROOT);
                                for (String base : prefixes) for (String route : routes(annotation, type)) {
                                    emit("api", file, line, owner, name, prefix, (base + route).isEmpty() ? "/" : base + route,
                                        typeAnnotations + " " + methodAnnotations, method.getReturnType().toString(),
                                        String.join("; ", method.getParameters().stream().map(Object::toString).toList()),
                                        calls(handlerCode, fields), hints(handlerCode), attr(annotation, "consumes"),
                                        attr(annotation, "produces"), attr(annotation, "headers"), attr(annotation, "params"));
                                }
                            }
                        }
                        return super.visitMethod(method, unused);
                    }

                    void emit(String... fields) {
                        try {
                            out.write(String.join("\t", Arrays.stream(fields)
                                .map(s -> s.replaceAll("\\s+", " ").strip()).toList()));
                            out.newLine();
                        } catch (java.io.IOException exception) {
                            throw new java.io.UncheckedIOException(exception);
                        }
                    }
                }.scan(unit, null);
            }
        }
    }

    private static String simple(AnnotationTree annotation) {
        String type = annotation.getAnnotationType().toString();
        return type.substring(type.lastIndexOf('.') + 1);
    }

    private static String attr(AnnotationTree annotation, String name) {
        for (var expression : annotation.getArguments()) {
            if (expression instanceof AssignmentTree assign) {
                if (assign.getVariable().toString().equals(name)) return assign.getExpression().toString();
            } else if (name.equals("value")) {
                return expression.toString();
            }
        }
        return "";
    }

    private static List<String> routes(AnnotationTree annotation, ClassTree type) {
        String value = attr(annotation, "path");
        if (value.isEmpty()) value = attr(annotation, "value");
        value = value.replace("AnhBienTheSanPham_Service.URL_PREFIX + \"", "\"/uploads/sku/")
            .replace("ThuVienAnhSanPham_Service.URL_PREFIX + \"", "\"/uploads/product/");
        var result = QUOTED.matcher(value).results().map(match -> match.group(1)).toList();
        if (!value.isEmpty() && result.isEmpty()) {
            String constant = value.substring(value.lastIndexOf('.') + 1);
            for (var member : type.getMembers()) {
                if (member instanceof VariableTree variable && variable.getName().contentEquals(constant)
                    && variable.getInitializer() instanceof LiteralTree literal && literal.getValue() instanceof String path) {
                    return List.of(path);
                }
            }
            throw new IllegalStateException("Resolve mapping " + annotation);
        }
        return result.isEmpty() ? List.of("") : result;
    }

    private static String calls(String body, Map<String,String> fields) {
        var calls = new LinkedHashSet<String>();
        DEPENDENCY.matcher(body).results().forEach(match -> {
            var type = fields.get(match.group(1));
            if (type != null) calls.add(type + "." + match.group(2));
        });
        return String.join(", ", calls);
    }

    private static String withHelpers(String body, Map<String, String> methods, Set<String> visited) {
        var code = new StringBuilder(body);
        LOCAL_CALL.matcher(body).results().forEach(match -> {
            String name = match.group(1);
            String helper = methods.get(name);
            if (helper != null && visited.add(name)) {
                code.append('\n').append(withHelpers(helper, methods, visited));
            }
        });
        return code.toString();
    }

    private static String hints(String body) {
        var values = new LinkedHashSet<String>();
        RESPONSE.matcher(body).results().forEach(match -> {
            if (match.group(1) != null) values.add("ResponseEntity." + match.group(1));
            if (match.group(2) != null) values.add(match.group(2));
            if (match.group(3) != null) values.add(match.group(3));
        });
        return String.join(", ", values);
    }

    private static String testEvidence(String body) {
        return body.lines().map(String::strip).filter(line -> line.contains("andExpect(")
            || line.startsWith("assert") || line.startsWith("verify(") || line.startsWith("verifyNo"))
            .filter(line -> !SENSITIVE_ASSERTION.matcher(line).find())
            .limit(3).map(line -> line.length() > 160 ? line.substring(0, 157) + "..." : line)
            .reduce((left, right) -> left + " " + right).orElse("");
    }
}
