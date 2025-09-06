FROM openjdk:17-jdk-slim

LABEL maintainer="Sandeep Dave <sandeepdave30@gmail.com>"
LABEL description="ShopSphere E-commerce Backend Application"

# Install necessary packages
RUN apt-get update && apt-get install -y \
    curl \
    && rm -rf /var/lib/apt/lists/*

# Create application directory
WORKDIR /app

# Copy Maven wrapper and pom.xml
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./

# Download dependencies
RUN ./mvnw dependency:resolve

# Copy source code
COPY src/ src/

# Build application
RUN ./mvnw clean package -DskipTests

# Create user for running the application
RUN useradd -r -u 1001 appuser
USER appuser

# Expose port
EXPOSE 8080

# Add health check
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Run application
ENTRYPOINT ["java", "-jar", "/app/target/shopsphere-backend-1.0.0.jar"]
