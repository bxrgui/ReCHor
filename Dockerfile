# --- Stage 1: build ------------------------------------------------------
# Maven + full JDK 21, only needed to compile — discarded from the final image.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build

# Cache dependency resolution in its own layer before copying source.
COPY pom.xml .
RUN mvn -B -q dependency:resolve dependency:resolve-plugins

# Compile the main JPMS module (src/, incl. resources/ merged by Maven).
COPY resources ./resources
COPY src ./src
RUN mvn -B -q compile

# Collect the runtime dependency jars (javafx.controls/web + transitive
# javafx.base/graphics/media — required to resolve the ReCHor module graph,
# even though the API itself never touches the GUI) into target/lib.
RUN mvn -B -q dependency:copy-dependencies -DincludeScope=runtime -DoutputDirectory=target/lib

# Compile api/ separately as classpath (unnamed-module) code that reads the
# ReCHor module's exported packages via --add-modules, per api/README.md.
COPY api ./api
# -J-Xshare:off: this base image's CDS archive doesn't match its own jimage
# (observed as a JNI/IllegalArgumentException crash), so disable class-data
# sharing for this one javac invocation rather than fight the mismatch.
RUN javac -J-Xshare:off -d target/api-classes --release 21 \
      --module-path "target/classes:target/lib" \
      --add-modules ReCHor,jdk.httpserver \
      $(find api -name "*.java")

# --- Stage 2: runtime ------------------------------------------------------
# JRE only (no compiler, no Maven) for a lean final image.
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /build/target/classes ./classes
COPY --from=build /build/target/api-classes ./api-classes
COPY --from=build /build/target/lib ./lib
COPY timetable ./timetable

ENV PORT=8081
EXPOSE 8081

CMD ["sh", "-c", "java --module-path classes:lib --add-modules ReCHor,jdk.httpserver -cp api-classes:classes ch.epfl.rechor.api.ApiServer"]
