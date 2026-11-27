package com.primegym;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Verifica las restricciones del SDD (4.10): sin REST, sin Service, sin H2 ni MongoDB. */
class RestriccionesSddTest {
    private static final Path FUENTES = Path.of("src/main/java");

    private List<Path> javas() throws IOException {
        try (Stream<Path> s = Files.walk(FUENTES)) { return s.filter(p -> p.toString().endsWith(".java")).toList(); }
    }

    @Test void noExistenClasesServiceNiRestController() throws IOException {
        for (Path p : javas()) {
            String src = Files.readString(p);
            assertFalse(src.contains("import org.springframework.stereotype.Service;"), "@Service prohibido: " + p);
            assertFalse(src.contains("import org.springframework.web.bind.annotation.RestController;"), "@RestController prohibido: " + p);
            assertFalse(src.contains("import org.springframework.web.bind.annotation.ResponseBody;"), "@ResponseBody prohibido: " + p);
        }
    }

    @Test void noExisteElPaqueteService() throws IOException {
        try (Stream<Path> s = Files.walk(FUENTES)) {
            assertTrue(s.noneMatch(p -> Files.isDirectory(p) && p.getFileName().toString().equals("service")));
        }
    }

    @Test void pomSinH2NiMongo() throws IOException {
        String pom = Files.readString(Path.of("pom.xml")).toLowerCase();
        assertFalse(pom.contains("h2database"));
        assertFalse(pom.contains("mongo"));
    }

    @Test void propiedadesSinCredencialesNiPuertoIncorrecto() throws IOException {
        String props = Files.readString(Path.of("src/main/resources/application.properties"));
        assertTrue(props.contains("server.port=${PORT:8102}") || props.contains("server.port=8102"));
        assertFalse(props.contains("sb_secret_"));
        assertFalse(props.contains("sb_publishable_"));
        assertTrue(props.contains("${SUPABASE_DB_PASSWORD}"));
    }
}
