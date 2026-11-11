# From initial to complete: the steps

Do these steps in `initial/` to get the project in `complete/`. [Maven](maven.md) explains each step.

## Add source and javadoc JARs

1. Add `maven-source-plugin` 3.3.1 to `<pluginManagement>` and `<build><plugins>` with `jar-no-fork` goal.
2. Add `dokka-maven-plugin` 2.0.0 to `<pluginManagement>` and `<build><plugins>` with two executions: `dokka` (HTML docs) and `javadocJar`.
3. Run `./mvnw package`. Check that `target/` has three JARs: main, sources, and javadoc.

## Add Maven Central metadata

4. Add `<name>`, `<description>`, and `<url>` after `<version>`.
5. Add `<licenses>` section with Apache License 2.0.
6. Add `<developers>` section with developer info (use placeholders for your project).
7. Add `<scm>` section with GitHub URLs (use your repository).

## Configure Sonatype OSSRH repositories

8. Add `<distributionManagement>` before `<properties>` with `<snapshotRepository>` and `<repository>` for Sonatype OSSRH.

Server ID is `ossrh` for both repositories. Matches the `<server><id>` in `~/.m2/settings.xml`.

## Add GPG signing

9. Add `maven-gpg-plugin` 3.2.7 to `<pluginManagement>`.
10. Add `<profiles>` section after `</build>` with a `release` profile that activates `maven-gpg-plugin`.

Signing runs only with `-P release`. Build and test work without GPG keys.

## Verify with Maven Local

11. Run `./mvnw install` to verify the publishing setup by installing to your local Maven repository (`~/.m2/repository/`).
12. Check that all artifacts (jar, sources, javadoc, pom) are in `~/.m2/repository/org/jetbrains/kotlin/publishing/kotlin-maven-publishing-initial/1.0.0-SNAPSHOT/`.

If `install` works, the publishing configuration is correct.

## Configure credentials

13. Add Sonatype credentials to `~/.m2/settings.xml` under `<servers>`.
14. Configure GPG key in `~/.m2/settings.xml` or environment variables (`GPG_KEYNAME`, `GPG_PASSPHRASE`).

Never commit credentials or GPG keys to git.

## Publish

**Note:** Steps 15-16 require credentials from step 13-14. Without credentials, `deploy` fails with `405 Not Allowed`. Use step 11 (`install`) to verify the publishing setup works.

15. For snapshots: `./mvnw deploy` (version ends with `-SNAPSHOT`).
16. For releases: `./mvnw deploy -P release` (activates GPG signing).

## Optional: Generate and deploy documentation

17. Run `./mvnw dokka:dokka` to generate HTML documentation in `target/dokka/`.
18. Deploy `target/dokka/` to GitHub Pages or another hosting service.
