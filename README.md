# Tax Agent Portal - Backend API

## Overview
Spring Boot REST API for the Rwanda Revenue Authority Tax Agent Portal. This backend supports three user roles:
- **Admin**: Manage tax agents, approve/reject license applications
- **Tax Agent**: Manage client relationships and access taxpayer records
- **Taxpayer**: Grant/revoke access to tax agents

## Technology Stack
- **Framework**: Spring Boot 4.0.1
- **Database**: PostgreSQL
- **Security**: Spring Security + JWT
- **ORM**: JPA/Hibernate
- **Build Tool**: Maven

## Prerequisites
- Java 17 or higher
- PostgreSQL 12 or higher
- Maven 3.6+

## Database Setup

1. Create PostgreSQL database:
```sql
CREATE DATABASE tax_agent_portal;
```

2. Update `src/main/resources/application.properties` with your database credentials:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tax_agent_portal
spring.datasource.username=your_username
spring.datasource.password=your_password
```

## Running the Application

1. **Clone and navigate to the project**:
```bash
cd TAP_backend
```

2. **Build the project**:
```bash
mvnw clean install
```

3. **Run the application**:
```bash
mvnw spring-boot:run
```

The API will start on `http://localhost:8080`

## Sample Users

The application initializes with the following test users:

| Role | Email | Password | License ID |
|------|-------|----------|------------|
| Admin | admin@rra.gov.rw | admin123 | - |
| Agent | j.uwimana@taxagent.rw | agent123 | RRA-TAL-2024-1247 |
| Taxpayer | taxpayer@example.com | taxpayer123 | - |

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration

### Admin Endpoints
- `GET /api/admin/agents` - Get all agents
- `GET /api/admin/agents/active` - Get active agents
- `GET /api/admin/dashboard/stats` - Get dashboard statistics
- `PUT /api/admin/agents/{id}/suspend` - Suspend agent
- `PUT /api/admin/agents/{id}/activate` - Activate agent
- `PUT /api/admin/agents/{id}/revoke` - Revoke agent license

### License Applications
- `POST /api/license-applications` - Submit new application
- `GET /api/license-applications/pending` - Get pending applications
- `POST /api/license-applications/{id}/approve` - Approve application
- `POST /api/license-applications/{id}/reject` - Reject application

### Agent Endpoints
- `GET /api/agent/{agentId}/clients` - Get agent's clients
- `GET /api/agent/{agentId}/activities` - Get agent activities
- `GET /api/agent/{agentId}/dashboard/stats` - Get agent dashboard stats

### Taxpayer Endpoints
- `GET /api/taxpayer/{taxpayerId}/agents` - Get authorized agents
- `POST /api/taxpayer/{taxpayerId}/grant-access` - Grant access to agent
- `DELETE /api/taxpayer/{taxpayerId}/revoke-access/{agentClientId}` - Revoke agent access
- `GET /api/taxpayer/{taxpayerId}/activities` - Get activity logs

### User Management
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/email/{email}` - Get user by email
- `GET /api/users/license/{licenseId}` - Get agent by license ID
- `PUT /api/users/{id}` - Update user

## Project Structure

```
src/main/java/com/rra/tap/demo/
├── config/              # Security and configuration
├── controller/          # REST controllers
├── dto/                 # Data Transfer Objects
├── model/              # JPA entities
├── repository/         # Data repositories
└── service/            # Business logic
```

## Key Features

1. **Role-Based Access Control**: Three distinct user roles with specific permissions
2. **JWT Authentication**: Secure token-based authentication
3. **License Management**: Complete workflow for agent license applications
4. **Agent-Client Relationships**: Taxpayers can grant/revoke agent access
5. **Activity Logging**: Track all agent activities for audit purposes
6. **Dashboard Statistics**: Real-time metrics for admins and agents

## Development Notes

- CORS is configured for `http://localhost:5173` and `http://localhost:3000`
- All endpoints currently permit access for development (should be secured in production)
- Database schema is auto-created/updated via Hibernate
- Sample data is automatically loaded on first run

## Security Considerations

⚠️ **For Production**:
1. Enable proper JWT authentication filters
2. Implement role-based endpoint security
3. Use environment variables for sensitive data
4. Enable HTTPS
5. Implement rate limiting
6. Add comprehensive input validation
7. Use secure password policies

## License
Rwanda Revenue Authority - Tax Agent Portal
