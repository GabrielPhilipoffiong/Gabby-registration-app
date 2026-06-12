# ════════════════════════════════════════════════════════════════════════════
#  STAGE 1 — BUILD
#  Uses the official Maven + JDK 17 image to compile and package the WAR.
#  Nothing from this stage leaks into the final image.
# ════════════════════════════════════════════════════════════════════════════
FROM maven:3.9-eclipse-temurin-17 AS build

# Set working directory inside the builder container
WORKDIR /app

# ── Dependency caching trick ──────────────────────────────────────────────
# Copy pom.xml first and download dependencies before copying source code.
# Docker layer cache means 'mvn dependency:go-offline' only re-runs when
# pom.xml changes, making rebuilds much faster.
COPY pom.xml .
RUN mvn dependency:go-offline -B

# ── Copy full source and build ────────────────────────────────────────────
COPY src ./src
RUN mvn clean package -DskipTests -B

# The finalName in pom.xml is set to "ROOT", so the output is:
#   /app/target/ROOT.war


# ════════════════════════════════════════════════════════════════════════════
#  STAGE 2 — RUNTIME
#  Starts from a clean Tomcat 10.1 image (Jakarta EE 10, JDK 17).
#  Only the compiled WAR is copied over — no Maven, no source code.
# ════════════════════════════════════════════════════════════════════════════
FROM tomcat:10.1-jdk17

# Remove Tomcat's default ROOT webapp so our WAR takes its place
RUN rm -rf /usr/local/tomcat/webapps/ROOT

# Copy the WAR built in Stage 1
# Deploying as ROOT.war makes the app available at http://localhost:8080/
COPY --from=build /app/target/ROOT.war /usr/local/tomcat/webapps/ROOT.war

# Expose Tomcat's default HTTP port
EXPOSE 8080

# Start Tomcat in the foreground (required for Docker / Kubernetes)
CMD ["catalina.sh", "run"]
