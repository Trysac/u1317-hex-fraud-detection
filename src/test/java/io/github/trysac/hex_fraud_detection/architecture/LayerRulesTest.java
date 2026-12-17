package io.github.trysac.hex_fraud_detection.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.core.importer.Location;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** ArchUnit tests enforcing the hexagonal layer rules of the main sources. */
@AnalyzeClasses(
    packages = "io.github.trysac.hex_fraud_detection",
    importOptions = LayerRulesTest.WithoutTestClasses.class)
class LayerRulesTest {

  /**
   * Excludes the test classes from the analysis: both Gradle-style {@code /test/} source paths and
   * Maven-style {@code test-classes} build directories, wherever the build output is moved to.
   * {@link ImportOption.DoNotIncludeTests} alone misses a relocated Maven {@code test-classes}
   * directory, which made the layer rules flag the JUnit and jqwik imports of the tests themselves.
   */
  public static final class WithoutTestClasses implements ImportOption {

    @Override
    public boolean includes(Location location) {
      return !location.contains("/test/") && !location.contains("test-classes");
    }
  }

  @ArchTest
  static final ArchRule DOMAIN_IS_FREE_OF_FRAMEWORKS =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage(
              "..application..", "..adapters..", "..bootstrap..", "org.apache.kafka..");

  @ArchTest
  static final ArchRule DOMAIN_ONLY_DEPENDS_ON_THE_JDK =
      classes()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("java..", "..domain..");

  @ArchTest
  static final ArchRule APPLICATION_ONLY_DEPENDS_ON_DOMAIN =
      classes()
          .that()
          .resideInAPackage("..application..")
          .should()
          .onlyDependOnClassesThat()
          .resideInAnyPackage("java..", "..domain..", "..application..");

  @ArchTest
  static final ArchRule CORE_NEVER_CALLS_ADAPTERS =
      noClasses()
          .that()
          .resideInAnyPackage("..domain..", "..application..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapters..");

  @ArchTest
  static final ArchRule PORTS_ARE_INTERFACES =
      classes().that().resideInAPackage("..port..").should().beInterfaces();
}
