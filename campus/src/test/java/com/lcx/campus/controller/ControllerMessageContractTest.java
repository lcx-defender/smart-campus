package com.lcx.campus.controller;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.fail;

class ControllerMessageContractTest {

    private static final Pattern DEFAULT_SUCCESS_MUTATION = Pattern.compile(
            "@(?:PostMapping|PutMapping|DeleteMapping)[\\s\\S]*?Result\\.success\\(\\)");
    private static final Pattern SINGLE_ARGUMENT_SUCCESS = Pattern.compile("Result\\.success\\(([^,\"]+)\\)");

    @Test
    void mutationEndpointsDoNotReturnDefaultSuccessMessage() throws IOException {
        Path controllerDir = Path.of("src/main/java/com/lcx/campus/controller");
        try (var paths = Files.walk(controllerDir)) {
            List<Path> offenders = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith("Controller.java"))
                    .filter(ControllerMessageContractTest::containsDefaultSuccessMutation)
                    .map(controllerDir::relativize)
                    .toList();

            if (!offenders.isEmpty()) {
                fail("Mutation endpoints should return business messages instead of default success: " + offenders);
            }
        }
    }

    @Test
    void controllerSuccessWithDataAlsoProvidesMessage() throws IOException {
        Path controllerDir = Path.of("src/main/java/com/lcx/campus/controller");
        List<String> offenders = new ArrayList<>();
        try (var paths = Files.walk(controllerDir)) {
            paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith("Controller.java"))
                    .forEach(path -> collectSingleArgumentDataSuccess(controllerDir, path, offenders));
        }

        if (!offenders.isEmpty()) {
            fail("Controller Result.success(data) must be Result.success(message, data): " + offenders);
        }
    }

    private static boolean containsDefaultSuccessMutation(Path path) {
        try {
            Matcher matcher = DEFAULT_SUCCESS_MUTATION.matcher(Files.readString(path));
            return matcher.find();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }

    private static void collectSingleArgumentDataSuccess(Path controllerDir, Path path, List<String> offenders) {
        try {
            String content = Files.readString(path);
            Matcher matcher = SINGLE_ARGUMENT_SUCCESS.matcher(content);
            while (matcher.find()) {
                String argument = matcher.group(1).trim();
                if (!argument.startsWith("\"")) {
                    offenders.add(controllerDir.relativize(path) + " -> Result.success(" + argument + ")");
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }
}
