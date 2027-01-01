package kr.fincompass.api;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

// 모듈 사이의 방향은 Gradle 의존 선언이 막는다. 여기서는 패키지 수준 규칙을 본다 (아키텍처 설계서 11장).
@AnalyzeClasses(packages = "kr.fincompass")
class ArchitectureTest {

    // FF-01: 계산 모듈은 Spring, JPA, 회원, 문구를 모른다
    @ArchTest
    static final ArchRule calculationModulesArePure = noClasses()
            .that().resideInAnyPackage("kr.fincompass.sim..", "kr.fincompass.recommend..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta.persistence..",
                    "kr.fincompass.member..", "kr.fincompass.narrative..")
            .allowEmptyShould(true);

    // FF-02: 모듈 사이에 순환이 없다
    @ArchTest
    static final ArchRule modulesAreFreeOfCycles = slices()
            .matching("kr.fincompass.(*)..")
            .should().beFreeOfCycles()
            .allowEmptyShould(true);

    // 상세설계서 2.1: domain은 application과 infra를 모른다
    @ArchTest
    static final ArchRule domainDoesNotDependOnOuterLayers = noClasses()
            .that().resideInAPackage("kr.fincompass..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "kr.fincompass..application..", "kr.fincompass..infra..")
            .allowEmptyShould(true);
}
