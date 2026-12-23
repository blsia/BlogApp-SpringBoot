package com.example.Blog;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleBoundaryTest {

    private static final Path ROOT = Path.of("src/main/java/com/example/Blog");
    private static final Set<String> MODULES = Set.of("common", "security", "user", "category", "post", "tag");
    private static final Pattern IMPORT = Pattern.compile(
            "^\\s*import\\s+(?:static\\s+)?com\\.example\\.Blog\\.([a-z]+)\\.([a-z]+)\\..*;");

    @Test
    void setiapModulMemilikiPackageApiDanInternal() {
        for (String module : Set.of("security", "user", "category", "post", "tag")) {
            assertTrue(Files.isDirectory(ROOT.resolve(module).resolve("api")),
                    module + " harus punya package api/");
            assertTrue(Files.isDirectory(ROOT.resolve(module).resolve("internal")),
                    module + " harus punya package internal/");
        }
        assertTrue(Files.isDirectory(ROOT.resolve("common").resolve("api")),
                "common harus punya package api/ (shared kernel port)");
    }

    @Test
    void tidakAdaAksesInternalLintasModul() throws IOException {
        List<String> violations;
        try (Stream<Path> files = Files.walk(ROOT)) {
            violations = files.filter(path -> path.toString().endsWith(".java"))
                    .flatMap(this::checkFile)
                    .toList();
        }
        assertTrue(violations.isEmpty(), "Pelanggaran batas modul:\n" + String.join("\n", violations));
    }

    private Stream<String> checkFile(Path file) {
        String sourceModule = moduleOf(file);
        if (sourceModule.isEmpty()) {
            return Stream.empty();
        }
        try {
            return Files.readAllLines(file).stream()
                    .map(IMPORT::matcher)
                    .filter(Matcher::matches)
                    .filter(m -> !sourceModule.equals(m.group(1)) && "internal".equals(m.group(2)))
                    .map(m -> file + " -> " + m.group(0));
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca " + file, e);
        }
    }

    private String moduleOf(Path file) {
        Path relative = ROOT.relativize(file);
        return relative.getNameCount() > 1 ? relative.getName(0).toString() : "";
    }
}
