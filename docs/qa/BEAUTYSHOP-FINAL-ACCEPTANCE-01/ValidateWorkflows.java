import java.nio.file.*;
import java.util.*;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.constructor.SafeConstructor;

class ValidateWorkflows {
    public static void main(String[] args)throws Exception {
        var options=new LoaderOptions();options.setAllowDuplicateKeys(false);
        var yaml=new Yaml(new SafeConstructor(options));
        try(var files=Files.list(Path.of(".github/workflows"))) {
            for(var file:files.filter(p->p.toString().endsWith(".yml")).sorted().toList()) {
                Map<?,?> doc=yaml.load(Files.readString(file));
                if(!(doc.get("jobs") instanceof Map<?,?> jobs) || jobs.isEmpty())throw new AssertionError(file);
                System.out.println("PASS "+file.getFileName()+" jobs="+jobs.keySet());
            }
        }
    }
}
