package com.lcx.campus.ai.architecture;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

class AiArchitectureTest {

    private final JavaClasses aiClasses = new ClassFileImporter()
            .importPackages("com.lcx.campus.ai");

    @Test
    void domainAndPortsDoNotDependOnFrameworkAdapters() {
        noClasses()
                .that().resideInAnyPackage("..ai.domain..", "..ai.port..")
                .should().dependOnClassesThat().resideInAnyPackage(
                        "dev.langchain4j..",
                        "org.springframework.ai..",
                        "org.springframework.data.redis..",
                        "com.baomidou.mybatisplus..",
                        "org.apache.ibatis..")
                .check(aiClasses);
    }

    @Test
    void applicationDoesNotDependOnInfrastructureOrControllers() {
        noClasses()
                .that().resideInAPackage("..ai.application..")
                .should().dependOnClassesThat().resideInAnyPackage("..ai.infrastructure..", "..ai.api..")
                .allowEmptyShould(true)
                .check(aiClasses);
    }
}
