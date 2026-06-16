package com.lcx.campus;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.fail;

class ProjectEncodingTest {

    private static final Set<String> INCLUDED_EXTENSIONS = Set.of(
            ".java", ".xml", ".yml", ".yaml", ".md", ".sql", ".properties", ".json", ".gitattributes", ".gitignore"
    );

    private static final Set<String> INCLUDED_FILENAMES = Set.of(
            "README.md", "pom.xml", ".editorconfig", ".gitattributes"
    );

    private static final Set<String> INCLUDED_TOP_LEVEL_DIRS = Set.of(
            "src", "openspec", "docs", ".github"
    );

    @Test
    void projectTextFilesAreValidUtf8() throws IOException {
        Path root = Path.of("").toAbsolutePath().normalize();

        try (Stream<Path> paths = Files.walk(root)) {
            List<Path> invalidFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> shouldCheck(root, path))
                    .filter(ProjectEncodingTest::isInvalidUtf8)
                    .map(root::relativize)
                    .toList();

            if (!invalidFiles.isEmpty()) {
                fail("Non UTF-8 files found: " + invalidFiles);
            }
        }
    }

    @Test
    void projectTextFilesDoNotContainReplacementOrPrivateUseCharacters() throws IOException {
        Path root = Path.of("").toAbsolutePath().normalize();

        try (Stream<Path> paths = Files.walk(root)) {
            List<Path> suspiciousFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> shouldCheck(root, path))
                    .filter(ProjectEncodingTest::containsSuspiciousCharacters)
                    .map(root::relativize)
                    .toList();

            if (!suspiciousFiles.isEmpty()) {
                fail("Files contain replacement/private-use characters: " + suspiciousFiles);
            }
        }
    }

    private static boolean shouldCheck(Path root, Path path) {
        Path relative = root.relativize(path);
        if (relative.getNameCount() > 1 && !INCLUDED_TOP_LEVEL_DIRS.contains(relative.getName(0).toString())) {
            return false;
        }
        String fileName = path.getFileName().toString();
        return INCLUDED_FILENAMES.contains(fileName) || INCLUDED_EXTENSIONS.stream().anyMatch(fileName::endsWith);
    }

    private static boolean isInvalidUtf8(Path path) {
        try {
            StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(Files.readAllBytes(path)));
            return false;
        } catch (CharacterCodingException e) {
            return true;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }

    private static boolean containsSuspiciousCharacters(Path path) {
        try {
            String content = Files.readString(path, StandardCharsets.UTF_8);
            return content.chars().anyMatch(ch -> ch == 0xFFFD || ch >= 0xE000 && ch <= 0xF8FF);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }
}
