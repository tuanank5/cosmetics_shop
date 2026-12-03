package com.beautyshop.integration;

import java.nio.charset.StandardCharsets;
import java.util.*;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.internal.resolver.ChecksumCalculator;
import org.flywaydb.core.internal.resource.StringResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import static org.assertj.core.api.Assertions.assertThat;

/** Verify every distributed SQL version/checksum, including non-contiguous versions. */
public final class MigrationManifest {
    private MigrationManifest() {}
    public static void assertComplete(Flyway flyway) throws Exception {
        var expected=new TreeMap<String,Integer>();
        for(var resource:new PathMatchingResourcePatternResolver().getResources("classpath*:db/migration/V*__*.sql")) {
            String version=resource.getFilename().split("__")[0].substring(1);
            int checksum=ChecksumCalculator.calculate(new StringResource(resource.getContentAsString(StandardCharsets.UTF_8)));
            assertThat(expected.put(version,checksum)).as("No duplicate migration version %s",version).isNull();
        }
        var actual=new TreeMap<String,Integer>();
        for(var applied:flyway.info().applied()) {
            assertThat(applied.getState().isApplied()).isTrue();
            actual.put(applied.getVersion().toString(),applied.getChecksum());
        }
        assertThat(actual).containsExactlyInAnyOrderEntriesOf(expected);
        assertThat(flyway.info().pending()).isEmpty();
        flyway.validate();
    }
}
