# Ads Management Service

A microservice for managing advertisements built with Spring Boot 3.3.x, MongoDB 7.x, and Redis 7.x.

## Technology Stack

- **Java**: 17
- **Spring Boot**: 3.3.5
- **Maven**: 3.9.9
- **MongoDB**: 7.0
- **Redis**: 7.2
- **Docker**: 27.x

## Features

- RESTful API for ad management
- MongoDB for data persistence
- Redis for caching
- Docker containerization
- Health checks and monitoring
- Input validation
- Comprehensive logging

## Prerequisites

- Java 17 or higher
- Maven 3.9.x
- Docker and Docker Compose (optional)
- MongoDB 7.x (if running locally)
- Redis 7.x (if running locally)

## Quick Start

### Using Docker Compose (Recommended)

1. Clone the repository
2. Run the following command to start all services:

```bash
docker-compose up -d
```

This will start:
- MongoDB on port 27017
- Redis on port 6379
- Ads Management Service on port 8080

### Manual Setup

1. **Start MongoDB and Redis**:
   - MongoDB: `mongod --port 27017`
   - Redis: `redis-server --port 6379`

2. **Build and run the application**:
   ```bash
   ./mvnw clean package
   ./mvnw spring-boot:run
   ```

## API Endpoints

### Ads Management

- `GET /api/v1/ads` - Get all ads
- `GET /api/v1/ads/{id}` - Get ad by ID
- `POST /api/v1/ads` - Create new ad
- `PUT /api/v1/ads/{id}` - Update ad
- `DELETE /api/v1/ads/{id}` - Delete ad
- `GET /api/v1/ads/status/{status}` - Get ads by status
- `GET /api/v1/ads/category/{category}` - Get ads by category
- `GET /api/v1/ads/search?title={title}` - Search ads by title

### Health and Monitoring

- `GET /api/v1/actuator/health` - Health check
- `GET /api/v1/actuator/info` - Application info
- `GET /api/v1/actuator/metrics` - Application metrics

## Configuration

The application uses `application.yml` for configuration. Key settings:

- **Server Port**: 8080
- **MongoDB**: localhost:27017/ads_management
- **Redis**: localhost:6379
- **Logging**: Console and file logging enabled

### Environment Variables

- `MONGODB_USERNAME`: MongoDB username (default: admin)
- `MONGODB_PASSWORD`: MongoDB password (default: password)
- `REDIS_PASSWORD`: Redis password (default: empty)
- `ADMIN_USERNAME`: Admin username (default: admin)
- `ADMIN_PASSWORD`: Admin password (default: admin123)

## Development

### Project Structure

```
src/
├── main/
│   ├── java/com/adsmanagement/service/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── model/          # Entity models
│   │   ├── repository/     # Data repositories
│   │   ├── service/        # Business logic
│   │   └── AdsManagementServiceApplication.java
│   └── resources/
│       └── application.yml
└── test/
    └── java/com/adsmanagement/service/
```

### Building

```bash
# Clean and compile
./mvnw clean compile

# Run tests
./mvnw test

# Package application
./mvnw package

# Run application
./mvnw spring-boot:run
```

### Docker Commands

```bash
# Build Docker image
docker build -t ads-management-service .

# Run container
docker run -p 8080:8080 ads-management-service

# View logs
docker-compose logs -f ads-service
```

## Testing

The application includes comprehensive tests:

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=AdServiceTest
```

## Monitoring

The service includes Spring Boot Actuator for monitoring:

- Health checks: `/api/v1/actuator/health`
- Application metrics: `/api/v1/actuator/metrics`
- Application info: `/api/v1/actuator/info`

## Logging

Logs are written to both console and file (`logs/ads-management-service.log`). Log levels can be configured in `application.yml`.

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License.
