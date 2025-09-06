# ShopSphere E-commerce Backend

A comprehensive microservices-based e-commerce platform built with Spring Boot, featuring JWT authentication, Redis caching, and AWS deployment.

## 🚀 Features

- **Microservices Architecture**: Scalable and maintainable service-oriented design
- **JWT Authentication**: Secure token-based authentication and authorization
- **Redis Caching**: High-performance caching for improved response times
- **RESTful APIs**: Well-documented APIs following REST principles
- **Role-based Access Control**: Granular permission system
- **Database Transaction Management**: ACID compliant operations
- **Comprehensive Testing**: Unit, integration, and end-to-end tests
- **AWS Cloud Deployment**: Production-ready cloud infrastructure
- **Container Orchestration**: Kubernetes deployment configuration
- **API Documentation**: Interactive Swagger/OpenAPI documentation

## 🛠 Technology Stack

- **Java 17**: Latest LTS version with modern language features
- **Spring Boot 3.2**: Rapid application development framework
- **Spring Security 6**: Comprehensive security framework
- **Spring Data JPA**: Data persistence abstraction
- **MySQL 8.0**: Reliable relational database
- **Redis**: In-memory caching and session storage
- **Docker**: Containerization platform
- **AWS**: Cloud infrastructure (EC2, RDS, S3)
- **JUnit 5 & Mockito**: Testing frameworks
- **Maven**: Dependency management and build tool
- **Swagger/OpenAPI 3**: API documentation

## 🏗 Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Web Client    │    │   Mobile App    │    │   Admin Panel   │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │      API Gateway          │
                    │  (Authentication & Routing)│
                    └─────────────┬─────────────┘
                                 │
        ┌────────────────────────┼────────────────────────┐
        │                       │                        │
┌───────┴────────┐    ┌─────────┴────────┐    ┌─────────┴────────┐
│ User Service   │    │ Product Service  │    │  Order Service   │
│                │    │                  │    │                  │
│ - Authentication│    │ - Product CRUD   │    │ - Order Management│
│ - Authorization │    │ - Inventory      │    │ - Payment Processing│
│ - User Profile  │    │ - Categories     │    │ - Order Tracking │
└────────┬───────┘    └─────────┬────────┘    └─────────┬────────┘
         │                      │                       │
         └──────────────────────┼───────────────────────┘
                                │
                    ┌─────────────┴─────────────┐
                    │      Redis Cache          │
                    │   (Session & Data Cache)  │
                    └─────────────┬─────────────┘
                                 │
                    ┌─────────────┴─────────────┐
                    │     MySQL Database        │
                    │  (Persistent Data Store)  │
                    └───────────────────────────┘
```

## 📋 Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+
- Redis 6.0+
- Docker (optional)
- AWS CLI (for deployment)

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone https://github.com/sandeepdave30/ShopSphere.git
cd shopsphere-backend
```

### 2. Setup Database
```bash
# Create MySQL database
mysql -u root -p
CREATE DATABASE shopsphere;
CREATE USER 'shopsphere_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON shopsphere.* TO 'shopsphere_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Configure Application
```bash
# Copy and modify configuration
cp src/main/resources/application.properties.example src/main/resources/application.properties
# Edit the database and Redis configuration
```

### 4. Run the Application
```bash
# Install dependencies and run
mvn clean install
mvn spring-boot:run
```

The application will be available at `http://localhost:8080`

### 5. API Documentation
Access the interactive API documentation at: `http://localhost:8080/swagger-ui.html`

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Categories
```bash
# Unit tests only
mvn test -Dtest="**/*Test"

# Integration tests only
mvn test -Dtest="**/*IntegrationTest"

# End-to-end tests
mvn test -Dtest="**/*E2ETest"
```

### Test Coverage
```bash
mvn jacoco:report
# View coverage report at target/site/jacoco/index.html
```

## 📦 Docker Deployment

### Build and Run with Docker Compose
```bash
docker-compose up --build
```

This will start:
- ShopSphere Backend (Port 8080)
- MySQL Database (Port 3306)
- Redis Cache (Port 6379)
- phpMyAdmin (Port 8081) - Database management

## ☁️ AWS Deployment

### Prerequisites
- AWS CLI configured with appropriate permissions
- Terraform installed (optional)

### Manual Deployment
1. Create RDS MySQL instance
2. Create ElastiCache Redis cluster
3. Launch EC2 instance
4. Deploy application JAR

### Automated Deployment with Terraform
```bash
cd terraform
terraform init
terraform plan
terraform apply
```

## 🔧 Configuration

### Environment Variables
```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=3306
DB_NAME=shopsphere
DB_USERNAME=shopsphere_user
DB_PASSWORD=your_password

# Redis Configuration
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT Configuration
JWT_SECRET=your_jwt_secret_key
JWT_EXPIRATION=86400000

# AWS Configuration (for production)
AWS_REGION=us-east-1
AWS_ACCESS_KEY_ID=your_access_key
AWS_SECRET_ACCESS_KEY=your_secret_key
```

## 📊 Monitoring and Logging

### Application Metrics
- Health checks: `/actuator/health`
- Metrics: `/actuator/metrics`
- Application info: `/actuator/info`

### Logging
Logs are configured with Logback and can be found in:
- Console output (development)
- `/var/log/shopsphere/` (production)
- CloudWatch (AWS deployment)

## 🔒 Security Features

- **JWT Authentication**: Stateless authentication mechanism
- **Role-based Authorization**: ADMIN, USER, MODERATOR roles
- **Password Encryption**: BCrypt hashing
- **CORS Configuration**: Cross-origin request handling
- **CSRF Protection**: Cross-site request forgery prevention
- **Rate Limiting**: API request throttling
- **Input Validation**: Request payload validation

## 🚀 Performance Optimizations

- **Redis Caching**: Frequently accessed data caching
- **Database Indexing**: Optimized query performance
- **Connection Pooling**: Efficient database connections
- **Lazy Loading**: JPA entity loading optimization
- **Query Optimization**: N+1 problem prevention
- **Compression**: Response gzip compression

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👥 Team

- **Sandeep Dave** - Backend Developer - [sandeepdave30@gmail.com](mailto:sandeepdave30@gmail.com)

## 📞 Support

For support and questions, please contact [sandeepdave30@gmail.com](mailto:sandeepdave30@gmail.com)

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Redis team for the high-performance caching solution
- AWS for reliable cloud infrastructure
- Open source community for the amazing tools and libraries

---

**Note**: This project was developed as part of the Scaler Neovarsity Backend Specialization capstone project (November 2024 - September 2025).
