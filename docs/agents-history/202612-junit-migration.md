# Modernise jutils tests: JUnit 4 to Junit 6 and AssertJ

I want to modernise the test infrastructure and assertions throughout the jutils codebase.
Mainly, this is about migrating from JUnit 4 to JUnit 6 (Jupiter) and replacing JUnit assertions with AssertJ. Please, proceed as follow.

## 1. Migrate JUnit 4 to JUnit 6 (Jupiter)

- Replace JUnit 4 annotations with their Jupiter equivalents (`@Test`, `@BeforeEach`, `@AfterEach`, `@BeforeAll`, `@AfterAll`, etc.).
- Migrate test lifecycle methods and test fixtures appropriately.
- Replace JUnit 4 Rules and Runners with suitable Jupiter extensions or equivalent mechanisms.
- Review existing dependencies on JUnit 4-specific utilities (in particular, `system-rules`) and migrate them to suitable Jupiter-compatible alternatives.
- Remove JUnit 4 dependencies and compatibility layers (including Vintage) when no longer needed.
- Ensure Maven Surefire is configured to execute Jupiter tests.

## 2. Replace JUnit assertions with AssertJ

Use AssertJ (`assertj-core`) as the standard assertion library throughout the test suite.

**Do not migrate JUnit 4 assertions to Junit 6 assertions.** Replace them directly with AssertJ.

Requirements:

- Use idiomatic AssertJ assertions, not merely mechanical translations of JUnit methods.
- Prefer specialised assertions whenever available. For example:
  - `assertEquals(n, collection.size())` → `assertThat(collection).hasSize(n)`
  - `assertEquals(0, collection.size())` → `assertThat(collection).isEmpty()`
  - `assertTrue(collection.contains(x))` → `assertThat(collection).contains(x)`
  - `assertNotNull(x)` → `assertThat(x).isNotNull()`
  - `assertArrayEquals(expected, actual)` → the appropriate AssertJ array assertion.
- Use fluent assertion chains where they improve readability.
- Prefer AssertJ's specialised assertions for collections, maps, strings, arrays, exceptions, files and other supported types.
- Use AssertJ's exception assertions instead of JUnit's `assertThrows` where appropriate.

## 3. Preserve and improve assertion messages

An important convention in this codebase is that assertions have explicit, meaningful failure messages. Preserve this convention.

- Translate JUnit assertion messages into AssertJ descriptions using `.as()`.
- Use `.as("...", arguments)` for parameterised descriptions where appropriate.
- Do not silently discard existing assertion messages.
- Do not introduce redundant descriptions when the assertion itself already communicates the relevant context.
- Use `.withFailMessage()` only when an explicit failure message is genuinely needed instead of AssertJ's generated diagnostics.

For example, this:

```java
assertEquals("Unexpected number of results", expected, actual);
```

should become:

```java
assertThat(results)
  .as("Search results")
  .hasSize(expectedSize);
```

prefe this to:

```java
assertThat(actual)
  .as("Unexpected number of results")
  .isEqualTo(expected);
```

Only use a mere 1-1 translation if really necessary.


## 4. Preserve test semantics

Pay particular attention to:

- Floating-point comparisons and their tolerances.
- Primitive and object array comparisons.
- Object identity versus equality.
- Exception types, messages and causes.
- Assumptions and conditional test execution.
- Test setup, teardown and resource cleanup.
- Assertions with custom failure messages.

Do not change production code or rewrite test logic unnecessarily.

## 5. Dependencies and build configuration

- Add `org.junit.jupiter:junit-jupiter` as a test-scoped dependency.
- Add `org.assertj:assertj-core` as a test-scoped dependency.
- Use compatible, current stable versions, preferably managed through properties in the POM.
- Configure a compatible Maven Surefire version.
- Remove obsolete JUnit 4 dependencies and imports when safe.

## Test output decorator

The current POM setup `uk.ac.ebi.utils.test.junit.TestOutputDecorator` in surefire, to decorate test output with the test class and method names.

I understand this can be reimplemented as a `org.junit.platform.launcher.TestExecutionListener`, so let's go that way.

**Important**: currently, the POM imports Junit 4 with the compile scope. Switch it to optional and use the approach explained in the POM that I use for optional dependencies (lines 124-onwards in the POM). This means the new package for the new decorator should be `uk.ac.ebi.utils.opt.test.junit`

## `TestEntityMgrProvider`

This is based on JUnit 4's `ExternalResource`, which was based on rules and was supposed to be used with @Rule annotations. Reimplement as a Junit 6 extension.

## 6. Validation

- Run the complete Maven test suite after migration.
- Fix compilation errors and test failures.
- Check that no JUnit 4 annotations or assertion imports remain.
- Check that no JUnit 4 compatibility dependencies remain unless there is a documented reason.
- Review the resulting tests for readability, consistency and idiomatic AssertJ usage.

The objective is a clean Junit 6 + AssertJ test suite, with expressive assertions, meaningful failure descriptions and no unnecessary compatibility layers.

Prefer small, reviewable changes and report any migration issues that cannot be resolved without changing test semantics.

## Target framework: JUnit 6

The target is JUnit 6, not JUnit 5.

- Use the latest compatible stable JUnit 6 release.
- Use JUnit Jupiter for test annotations, lifecycle and extensions.
- Use JUnit Platform APIs for test execution integration.
- Use `org.junit:junit-bom` to align all JUnit dependencies.
- Do not introduce JUnit Vintage or retain JUnit 4 compatibility unnecessarily.
