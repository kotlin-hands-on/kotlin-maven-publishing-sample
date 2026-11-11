# Publishing Kotlin libraries to Maven Central

This guide shows how to configure a Kotlin library for publishing to Maven Central via Sonatype OSSRH.

Start from `initial/`: a working Kotlin library with tests. Do these steps in `initial/` to transform it into what `complete/` shows. Or copy `initial/` to a working directory and apply the changes there.

## Add source and javadoc JARs

Maven Central requires a sources JAR and a javadoc JAR with every published artifact.

### Add maven-source-plugin

In `pom.xml`, add to `<build><pluginManagement><plugins>`:

```xml
<build>
    <pluginManagement>
        <plugins>
            <!-- ... existing plugins ... -->
            <plugin>
                <artifactId>maven-source-plugin</artifactId>
                <version>3.3.1</version>
            </plugin>
        </plugins>
    </pluginManagement>
</build>
```

Then add to `<build><plugins>`:

```xml
<build>
    <plugins>
        <!-- ... kotlin-maven-plugin ... -->
        <plugin>
            <artifactId>maven-source-plugin</artifactId>
            <executions>
                <execution>
                    <id>attach-sources</id>
                    <goals>
                        <goal>jar-no-fork</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
    </plugins>
</build>
```

### Add Dokka for javadoc JAR

Dokka generates API documentation from KDoc comments. Configure it to produce both HTML docs and a javadoc JAR.

Add to `<build><pluginManagement><plugins>`:

```xml
<plugin>
    <groupId>org.jetbrains.dokka</groupId>
    <artifactId>dokka-maven-plugin</artifactId>
    <version>2.0.0</version>
</plugin>
```

Add to `<build><plugins>`:

```xml
<plugin>
    <groupId>org.jetbrains.dokka</groupId>
    <artifactId>dokka-maven-plugin</artifactId>
    <executions>
        <execution>
            <id>dokka-html</id>
            <phase>pre-site</phase>
            <goals>
                <goal>dokka</goal>
            </goals>
        </execution>
        <execution>
            <id>dokka-javadoc-jar</id>
            <phase>package</phase>
            <goals>
                <goal>javadocJar</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

Verify:

```bash
./mvnw package
ls target/*.jar
```

You get three JARs: `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT.jar`, `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT-sources.jar`, and `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT-javadoc.jar`.

View the HTML documentation:

```bash
./mvnw dokka:dokka
```

Open `target/dokka/index.html` in a browser.

## Add Maven Central metadata

Maven Central requires name, description, URL, license, developer, and SCM information.

Add after `<version>` in `pom.xml`:

```xml
<project>
    <!-- ... groupId, artifactId, version ... -->
    
    <name>%PROJECT_NAME%</name>
    <description>%PROJECT_DESCRIPTION%</description>
    <url>%PROJECT_URL%</url>

    <licenses>
        <license>
            <name>Apache License, Version 2.0</name>
            <url>https://www.apache.org/licenses/LICENSE-2.0.txt</url>
            <distribution>repo</distribution>
        </license>
    </licenses>

    <developers>
        <developer>
            <id>%DEVELOPER_ID%</id>
            <name>%DEVELOPER_NAME%</name>
            <organization>%ORGANIZATION%</organization>
            <organizationUrl>%ORGANIZATION_URL%</organizationUrl>
        </developer>
    </developers>

    <scm>
        <connection>scm:git:git://github.com/%YOUR_GITHUB_ORG%/%YOUR_REPO%.git</connection>
        <developerConnection>scm:git:ssh://github.com:%YOUR_GITHUB_ORG%/%YOUR_REPO%.git</developerConnection>
        <url>https://github.com/%YOUR_GITHUB_ORG%/%YOUR_REPO%</url>
    </scm>
    
    <!-- ... properties, dependencies ... -->
</project>
```

Replace the placeholder values with your own project information.

## Configure Sonatype OSSRH repositories

Add `<distributionManagement>` before `<properties>`:

```xml
<project>
    <!-- ... name, description, url, licenses, developers, scm ... -->
    
    <distributionManagement>
        <snapshotRepository>
            <id>ossrh</id>
            <url>https://s01.oss.sonatype.org/content/repositories/snapshots</url>
        </snapshotRepository>
        <repository>
            <id>ossrh</id>
            <url>https://s01.oss.sonatype.org/service/local/staging/deploy/maven2/</url>
        </repository>
    </distributionManagement>
    
    <!-- ... properties ... -->
</project>
```

The `<id>` matches the server entry in your `~/.m2/settings.xml` (see Credentials below).

## Add GPG signing

Maven Central requires all artifacts to be signed with GPG.

Add to `<build><pluginManagement><plugins>`:

```xml
<plugin>
    <artifactId>maven-gpg-plugin</artifactId>
    <version>3.2.7</version>
</plugin>
```

Add a release profile after `</build>`:

```xml
<profiles>
    <profile>
        <id>release</id>
        <build>
            <plugins>
                <plugin>
                    <artifactId>maven-gpg-plugin</artifactId>
                    <executions>
                        <execution>
                            <id>sign-artifacts</id>
                            <phase>verify</phase>
                            <goals>
                                <goal>sign</goal>
                            </goals>
                        </execution>
                    </executions>
                </plugin>
            </plugins>
        </build>
    </profile>
</profiles>
```

Signing is profile-gated: `./mvnw verify` works without GPG keys, and `./mvnw verify -P release` activates signing.

## Verify with Maven Local

Before setting up credentials, verify the publishing setup by installing to your local Maven repository:

```bash
./mvnw install
```

This runs the full build, creates all JARs (main, sources, javadoc), and installs them to `~/.m2/repository/`. Check the installed artifacts:

```bash
ls ~/.m2/repository/org/jetbrains/kotlin/publishing/kotlin-maven-publishing-initial/1.0.0-SNAPSHOT/
```

You should see:
- `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT.jar`
- `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT-sources.jar`
- `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT-javadoc.jar`
- `kotlin-maven-publishing-initial-1.0.0-SNAPSHOT.pom`

If `install` works, your publishing configuration is correct. The only difference between `install` (local) and `deploy` (remote) is the repository URL and credentials.

## Credentials setup

**Never put credentials or GPG keys in your `pom.xml` or commit them to git.**

### Sonatype OSSRH credentials

Create or edit `~/.m2/settings.xml`:

```xml
<settings>
    <servers>
        <server>
            <id>ossrh</id>
            <username>YOUR_SONATYPE_USERNAME</username>
            <password>YOUR_SONATYPE_PASSWORD</password>
        </server>
    </servers>
</settings>
```

The `<id>` matches the repository IDs in `<distributionManagement>`.

Get your Sonatype OSSRH account at [https://issues.sonatype.org/](https://issues.sonatype.org/).

### GPG configuration

Generate a GPG key pair if you don't have one:

```bash
gpg --gen-key
```

List your keys:

```bash
gpg --list-keys
```

Add GPG settings to `~/.m2/settings.xml`:

```xml
<settings>
    <profiles>
        <profile>
            <id>gpg</id>
            <properties>
                <gpg.keyname>YOUR_GPG_KEY_ID</gpg.keyname>
                <gpg.passphrase>YOUR_GPG_PASSPHRASE</gpg.passphrase>
            </properties>
        </profile>
    </profiles>
    <activeProfiles>
        <activeProfile>gpg</activeProfile>
    </activeProfiles>
</settings>
```

Or set environment variables:

```bash
export GPG_KEYNAME=YOUR_GPG_KEY_ID
export GPG_PASSPHRASE=YOUR_GPG_PASSPHRASE
```

## Publishing commands

**Prerequisites:** You must complete the "Credentials setup" section above before running `deploy`. Without credentials, you'll get a `405 Not Allowed` error from Sonatype OSSRH.

**For tutorial purposes:** Use `./mvnw install` (covered in "Verify with Maven Local") to verify your publishing configuration works without needing credentials.

### Deploy snapshots

For snapshot versions (version ends with `-SNAPSHOT`):

```bash
./mvnw deploy
```

Uploads to `https://s01.oss.sonatype.org/content/repositories/snapshots`.

### Deploy releases

For release versions (no `-SNAPSHOT` suffix):

```bash
./mvnw deploy -P release
```

Activates GPG signing and uploads to the staging repository. After upload, log in to [https://s01.oss.sonatype.org/](https://s01.oss.sonatype.org/) to release the staged artifacts to Maven Central.

## Optional: GitHub Pages documentation

Deploy Dokka HTML documentation to GitHub Pages:

1. Generate the documentation:

```bash
./mvnw dokka:dokka
```

2. Copy `target/dokka/` to your GitHub Pages branch or directory.

3. Commit and push to GitHub.

GitHub Pages setup varies by repository configuration. See [GitHub Pages documentation](https://pages.github.com/) for details.
