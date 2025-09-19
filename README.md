# 🎰 Jackpot Betting System

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-7.4.0-blue.svg)](https://kafka.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-blue.svg)](https://www.docker.com/)
[![H2 Database](https://img.shields.io/badge/H2-Database-yellow.svg)](https://www.h2database.com/)
[![MapStruct](https://img.shields.io/badge/MapStruct-1.5.5-purple.svg)](https://mapstruct.org/)

A modern, enterprise-grade jackpot betting system built with Spring Boot, Apache Kafka, and microservices architecture. The system allows users to place bets that contribute to jackpots and evaluate jackpot rewards with configurable contribution and reward mechanisms using **Strategy Pattern** and **SOLID principles**.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   REST API      │    │   Kafka Queue   │    │   Database      │
│   Controllers   │───▶│  jackpot-bets   │───▶│   H2 Memory     │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Structured    │    │   Message       │    │   Jackpot       │
│   JSON DTOs     │    │   Processing    │    │   Strategies    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Validation    │    │   Idempotency   │    │   Concurrency   │
│   Error Handling│    │   Protection    │    │   Protection    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## ✨ Features

- 🎯 **Bet Publishing**: REST API with structured JSON responses
- 🔄 **Async Processing**: Kafka-based message processing with idempotency protection
- 💰 **Smart Contributions**: Strategy pattern for configurable contribution types:
  - **Fixed**: Constant percentage contribution
  - **Variable**: Dynamic percentage that decreases as pool grows
- 🎲 **Intelligent Rewards**: Strategy pattern for configurable reward chances:
  - **Fixed**: Constant win percentage
  - **Variable**: Dynamic percentage that increases with pool size
- 📊 **Complete Audit Trail**: Full tracking of bets, contributions, and rewards
- 🛡️ **Enterprise Security**: Request validation, global exception handling, concurrency protection
- 🔁 **Idempotency**: Prevents duplicate processing from Kafka message retries
- 📖 **Swagger Documentation**: Interactive API documentation
- 🧪 **Unit Testing**: Comprehensive test coverage with mocking
- 🐳 **Production Ready**: Complete containerization with Docker Compose

## 🚀 Quick Start

### Prerequisites
- **Docker & Docker Compose** (Required for containerized deployment)
- **Java 21** (Required for local development)
- **Gradle 8.x** (Included via wrapper)

### Option 1: Docker Deployment (Recommended)

```bash
# Clone the repository
git clone <repository-url>
cd homework

# Start all services with Docker Compose
docker-compose up -d --build

# Verify all services are running
docker-compose ps

# Check application logs
docker-compose logs homework-app -f
```

### Option 2: Local Development Setup

#### Step 1: Start Infrastructure Services
```bash
# Start only Kafka and Zookeeper in Docker
docker-compose up kafka zookeeper kafka-ui -d

# Verify Kafka is running
docker-compose logs kafka
```

#### Step 2: Build and Run Application Locally
```bash
# Build the application
./gradlew clean build

# Run with local profile
./gradlew bootRun --args='--spring.profiles.active=local'

# Or run the JAR directly
java -jar build/libs/homework-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

#### Step 3: Verify Local Setup
```bash
# Test application health
curl http://localhost:8080/actuator/health

# Access Swagger UI
open http://localhost:8080/swagger-ui/index.html

# Access H2 Console
open http://localhost:8080/h2-console
```

### Local Development Configuration

Create `src/main/resources/application-local.properties`:
```properties
# Local development configuration
spring.application.name=homework-local

# H2 Database for local development
spring.datasource.url=jdbc:h2:mem:localdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
spring.datasource.username=sa
spring.datasource.password=password
spring.h2.console.enabled=true
spring.jpa.hibernate.ddl-auto=create-drop
spring.jpa.show-sql=true

# Kafka configuration (connects to Docker Kafka)
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=jackpot-group-local
spring.kafka.consumer.auto-offset-reset=earliest

# Logging for development
logging.level.com.mytest.homework=DEBUG
logging.level.org.springframework.kafka=INFO
```

## 📋 API Endpoints

### 🎯 Bet Management

#### POST `/bets/publish`
Publishes a new bet to the Kafka messaging system for processing.

**Request:**
```json
{
  "betId": "123e4567-e89b-12d3-a456-426614174000",
  "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
  "jackpotId": "456b7890-c123-4def-9012-345678901234",
  "amount": 50.00
}
```

**Response:**
```json
{
  "betId": "123e4567-e89b-12d3-a456-426614174000",
  "success": true,
  "message": "Bet published successfully"
}
```

### 🎰 Jackpot Management

#### POST `/jackpots/evaluate/{betId}`
Evaluates if a specific bet wins the jackpot reward.

**Response (Winner):**
```json
{
  "betId": "123e4567-e89b-12d3-a456-426614174000",
  "jackpotId": "456b7890-c123-4def-9012-345678901234",
  "won": true,
  "rewardAmount": 1200.50,
  "message": "Congratulations! You won the jackpot!"
}
```

**Response (No Win):**
```json
{
  "betId": "123e4567-e89b-12d3-a456-426614174000",
  "jackpotId": "456b7890-c123-4def-9012-345678901234",
  "won": false,
  "rewardAmount": null,
  "message": "No jackpot reward for this bet"
}
```

## 🧪 Testing

### Quick Test with cURL

```bash
# 1. Publish a bet
curl -X POST http://localhost:8080/bets/publish \
  -H "Content-Type: application/json" \
  -d '{
    "betId": "123e4567-e89b-12d3-a456-426614174000",
    "userId": "987fcdeb-51a2-43d7-8f9e-123456789abc",
    "jackpotId": "456b7890-c123-4def-9012-345678901234",
    "amount": 100.00
  }'

# 2. Wait 2-3 seconds for Kafka processing

# 3. Evaluate jackpot
curl -X POST http://localhost:8080/jackpots/evaluate/123e4567-e89b-12d3-a456-426614174000
```

### Postman Collection

Import the provided Postman collection: `postman/Jackpot_Betting_System.postman_collection.json`

- Pre-configured requests with automatic UUID generation
- Built-in test assertions
- Variable management for bet tracking

### Unit Testing

```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests BetServiceImplTest

# Run tests with coverage
./gradlew test jacocoTestReport
```

## 🗄️ Database Schema

### Pre-configured Jackpots for Testing

The system automatically creates two jackpots on startup:

1. **Default Jackpot** - `456b7890-c123-4def-9012-345678901234`
   - Win Chance: **15%** (1 in 6-7 bets)
   - Initial Pool: $1000
   - Contribution: 10% of bet amount

2. **High-Frequency Jackpot** - `789e1234-f567-89ab-cdef-012345678901`
   - Win Chance: **25%** (1 in 4 bets) 
   - Initial Pool: $500
   - Contribution: 15% of bet amount

### Database Tables

#### Core Tables
- **`bets`** - All placed bets with timestamps
- **`jackpots`** - Jackpot configurations and current pools
- **`jackpot_contributions`** - Audit trail of all contributions
- **`jackpot_rewards`** - Records of all jackpot wins

### H2 Console Access

**URL**: http://localhost:8080/h2-console

**Connection Settings**:
- **JDBC URL**: `jdbc:h2:mem:testdb`
- **Username**: `sa`
- **Password**: `password`

**Useful Queries**:
```sql
-- Check available jackpots
SELECT jackpot_id, reward_chance_percentage, current_pool_value FROM JACKPOTS;

-- View all bets
SELECT * FROM BETS ORDER BY CREATED_AT DESC;

-- Check contributions
SELECT bet_id, contribution_amount, current_jackpot_amount FROM JACKPOT_CONTRIBUTIONS ORDER BY CREATED_AT DESC;

-- See jackpot wins
SELECT * FROM JACKPOT_REWARDS ORDER BY CREATED_AT DESC;
```

## ⚙️ Configuration Profiles

### Docker Profile (default)
Used when running in Docker containers
- Connects to Kafka container
- Uses Docker network for service discovery

### Local Profile
Used for local development
- Connects to Kafka running in Docker
- Uses local H2 database
- Enhanced logging for debugging

### Test Profile
Used for unit testing
- Disables Kafka autoconfiguration
- Uses mocked beans
- In-memory database

## 🔧 Development Workflow

### 1. Setting Up Local Development

```bash
# Start infrastructure services
docker-compose up kafka zookeeper kafka-ui -d

# Verify Kafka is ready
curl http://localhost:8081 # Kafka UI

# Run application locally
./gradlew bootRun --args='--spring.profiles.active=local'
```

### 2. Making Changes

```bash
# Stop local application (Ctrl+C)
# Make your code changes
# Rebuild and restart
./gradlew clean build
./gradlew bootRun --args='--spring.profiles.active=local'
```

### 3. Testing Changes

```bash
# Run unit tests
./gradlew test

# Test API endpoints
curl -X POST http://localhost:8080/bets/publish -H "Content-Type: application/json" -d '...'

# Check database
# Visit: http://localhost:8080/h2-console
```

### 4. Docker Deployment

```bash
# Build and deploy with Docker
docker-compose down
docker-compose up -d --build

# Check logs
docker-compose logs homework-app -f
```

## 🏗️ Enterprise Architecture Features

### Strategy Pattern Implementation
- **Contribution Strategies**: Fixed vs Variable contribution calculations
- **Reward Strategies**: Fixed vs Variable reward chance calculations
- **Factory Pattern**: Automatic strategy selection based on jackpot configuration
- **Extensible**: Add new strategies without modifying existing code

### SOLID Principles Applied
- **Single Responsibility**: Each class has one clear purpose
- **Open/Closed**: Extensible via strategy pattern without modification
- **Liskov Substitution**: All strategies implement common interfaces
- **Interface Segregation**: Separate interfaces for different concerns
- **Dependency Inversion**: Dependencies on abstractions, not concrete classes

### Production-Ready Features
- **Idempotency**: Prevents duplicate processing from Kafka retries
- **Concurrency Protection**: Optimistic locking prevents race conditions
- **Structured APIs**: JSON DTOs instead of plain text responses
- **Global Exception Handling**: Centralized error management
- **Request Validation**: Input validation with meaningful error messages
- **Comprehensive Logging**: Detailed logging for monitoring and debugging

## 🔍 Monitoring & Debugging

### Application Health
```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info
```

### Kafka Monitoring
```bash
# Kafka UI (when running with Docker)
open http://localhost:8081

# List topics
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list

# Check consumer groups
docker exec -it kafka kafka-consumer-groups --bootstrap-server localhost:9092 --list
```

### Database Monitoring
- **H2 Console**: http://localhost:8080/h2-console
- **Real-time SQL Logging**: Enabled in local profile
- **Connection Pool Metrics**: Available via actuator endpoints

### Application Logs
```bash
# Docker deployment
docker-compose logs homework-app -f

# Local development
tail -f logs/application.log

# Filter specific components
docker-compose logs homework-app | grep "Processing bet"
```

## 🎯 Business Logic Flow

### 1. Bet Publishing Flow
```
Client → BetController → BetMessageProducer → Kafka Topic "jackpot-bets"
```

### 2. Bet Processing Flow (Async)
```
Kafka Consumer → BetService → Jackpot Validation → Strategy Selection → 
Database Transaction (Bet + Contribution + Pool Update)
```

### 3. Reward Evaluation Flow
```
Client → JackpotController → JackpotService → RewardEvaluator → 
Strategy Calculation → Random Evaluation → Database Update (if winner)
```

## 🛠️ Local Development Tips

### IDE Setup
1. **Import as Gradle project**
2. **Enable annotation processing** for Lombok and MapStruct
3. **Set Java 21** as project SDK
4. **Configure Spring Boot run configuration** with `local` profile

### Hot Reload Development
```bash
# Use Spring Boot DevTools for hot reload
./gradlew bootRun --continuous

# Or use IDE's built-in Spring Boot support
# Run HomeworkApplication.main() with VM options: -Dspring.profiles.active=local
```

### Database Schema Evolution
```bash
# View generated DDL (when ddl-auto=create)
# Check logs for schema creation statements

# Export schema for documentation
# H2 Console → Script → Show → Copy to clipboard
```

### Kafka Message Debugging
```bash
# Monitor Kafka messages in real-time
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic jackpot-bets \
  --from-beginning
```

## 🧪 Testing Strategies

### Integration Testing Flow
1. **Start infrastructure**: `docker-compose up kafka zookeeper -d`
2. **Run application**: `./gradlew bootRun --args='--spring.profiles.active=local'`
3. **Execute tests**: Use Postman collection or cURL commands
4. **Verify results**: Check H2 console and application logs

### Load Testing
```bash
# Use the Postman collection with iterations
# Collection Runner → Set iterations: 50 → Set delay: 100ms

# Monitor performance
# Check response times in Postman
# Monitor application logs for performance metrics
```

### Debugging Common Issues

#### Issue: Application won't start locally
```bash
# Check Java version
java --version

# Check if ports are available
lsof -i :8080
lsof -i :9092

# Start infrastructure first
docker-compose up kafka zookeeper -d
```

#### Issue: Kafka connection failures
```bash
# Verify Kafka is running
docker-compose logs kafka

# Check network connectivity
telnet localhost 9092
```

#### Issue: Database connection problems
```bash
# Check H2 console access
curl http://localhost:8080/h2-console

# Verify application.properties configuration
cat src/main/resources/application-local.properties
```

## 📈 Performance Optimization

### Local Development Optimizations
- **Use local profile** for faster startup
- **Disable unnecessary logging** in production
- **Configure connection pools** for high load
- **Monitor JVM metrics** via actuator

### Production Considerations
- **Scale Kafka partitions** for higher throughput
- **Configure proper retention policies**
- **Set up monitoring** with Micrometer/Prometheus
- **Implement circuit breakers** for external dependencies

## 🤝 Contributing

### Development Workflow
1. **Fork the repository**
2. **Create feature branch**: `git checkout -b feature/amazing-feature`
3. **Set up local development** environment as described above
4. **Make changes** following SOLID principles and existing patterns
5. **Add unit tests** for new functionality
6. **Test locally** with the provided test scenarios
7. **Commit changes**: `git commit -m 'Add amazing feature'`
8. **Push to branch**: `git push origin feature/amazing-feature`
9. **Open Pull Request** with detailed description

### Code Standards
- Follow **SOLID principles** and **design patterns**
- Add **unit tests** for new features
- Use **strategy pattern** for extensible algorithms
- Implement **proper error handling**
- Document **API changes** in Swagger annotations

## 📝 License

This project is licensed under the Apache License 2.0 - see the [LICENSE](LICENSE) file for details.

---

**Built with ❤️ using Spring Boot, Apache Kafka, Strategy Pattern, and Enterprise Architecture Best Practices**
