# Tax Agent Portal API Documentation

## Base URL
```
http://localhost:8080/api
```

## Authentication

### Login
**Endpoint**: `POST /auth/login`

**Request Body**:
```json
{
  "email": "admin@rra.gov.rw",
  "password": "admin123",
  "role": "admin",
  "mfaEnabled": false
}
```

**Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "email": "admin@rra.gov.rw",
    "fullName": "Admin User",
    "role": "admin",
    "active": true
  }
}
```

## Admin APIs

### Get Dashboard Statistics
**Endpoint**: `GET /admin/dashboard/stats`

**Response**:
```json
{
  "totalAgents": 50,
  "activeAgents": 45,
  "pendingApplications": 5,
  "complianceIssues": 2
}
```

### Get All Agents
**Endpoint**: `GET /admin/agents`

**Response**:
```json
[
  {
    "id": 2,
    "email": "j.uwimana@taxagent.rw",
    "fullName": "Jean Uwimana",
    "licenseId": "RRA-TAL-2024-1247",
    "licenseExpiry": "2025-12-31",
    "region": "Kigali",
    "licenseStatus": "active",
    "violations": 0,
    "active": true
  }
]
```

### Update Agent License Status
**Endpoint**: `PUT /admin/agents/{id}/suspend`
**Endpoint**: `PUT /admin/agents/{id}/activate`
**Endpoint**: `PUT /admin/agents/{id}/revoke`

**Response**: 200 OK

## License Application APIs

### Submit License Application
**Endpoint**: `POST /license-applications`

**Request Body**:
```json
{
  "fullName": "John Doe",
  "nationalId": "1199080012345678",
  "email": "john.doe@example.com",
  "phone": "+250788123456",
  "qualifications": "Bachelor's degree in Accounting",
  "experience": "5 years in tax consulting",
  "feePaid": true
}
```

### Get Pending Applications
**Endpoint**: `GET /license-applications/pending`

**Response**:
```json
[
  {
    "id": 1,
    "fullName": "John Doe",
    "email": "john.doe@example.com",
    "status": "pending",
    "submittedAt": "2024-12-26T10:00:00"
  }
]
```

### Approve Application
**Endpoint**: `POST /license-applications/{id}/approve?adminId={adminId}`

**Response**:
```json
{
  "id": 1,
  "status": "approved",
  "generatedLicenseId": "RRA-TAL-2024-1248",
  "reviewedAt": "2024-12-26T11:00:00"
}
```

## Agent APIs

### Get Agent Clients
**Endpoint**: `GET /agent/{agentId}/clients`

**Response**:
```json
[
  {
    "id": 1,
    "taxpayer": {
      "id": 4,
      "fullName": "ABC Corporation",
      "tin": "100234567"
    },
    "accessLevel": "view only",
    "grantedDate": "2024-10-15",
    "privileges": ["View Records"],
    "active": true
  }
]
```

### Get Agent Activities
**Endpoint**: `GET /agent/{agentId}/activities?limit=10`

**Response**:
```json
[
  {
    "id": 1,
    "agentName": "Jean Uwimana",
    "taxpayerName": "ABC Corporation",
    "action": "Viewed tax records",
    "timestamp": "2024-12-26T10:30:00",
    "details": "Accessed VAT return"
  }
]
```

### Get Agent Dashboard Stats
**Endpoint**: `GET /agent/{agentId}/dashboard/stats`

**Response**:
```json
{
  "totalClients": 23,
  "upcomingDeadlines": 3,
  "complianceRate": 98
}
```

## Taxpayer APIs

### Get Authorized Agents
**Endpoint**: `GET /taxpayer/{taxpayerId}/agents`

**Response**:
```json
[
  {
    "id": 1,
    "agent": {
      "id": 2,
      "fullName": "Jean Uwimana",
      "licenseId": "RRA-TAL-2024-1247",
      "email": "j.uwimana@taxagent.rw",
      "phone": "+250788123456"
    },
    "accessLevel": "edit imports",
    "grantedDate": "2024-10-15",
    "privileges": ["View Records", "Edit Imports"],
    "active": true
  }
]
```

### Grant Access to Agent
**Endpoint**: `POST /taxpayer/{taxpayerId}/grant-access`

**Request Body**:
```json
{
  "agentLicenseId": "RRA-TAL-2024-1247",
  "accessLevel": "VIEW_ONLY",
  "privileges": ["View Records"]
}
```

**Response**:
```json
{
  "id": 2,
  "accessLevel": "view only",
  "grantedDate": "2024-12-26",
  "active": true
}
```

### Revoke Agent Access
**Endpoint**: `DELETE /taxpayer/{taxpayerId}/revoke-access/{agentClientId}`

**Response**: 200 OK

### Get Taxpayer Activities
**Endpoint**: `GET /taxpayer/{taxpayerId}/activities?limit=10`

**Response**:
```json
[
  {
    "id": 1,
    "agentName": "Jean Uwimana",
    "action": "Access granted",
    "timestamp": "2024-12-26T09:00:00",
    "details": "Taxpayer granted view only access"
  }
]
```

## User Management APIs

### Get User by ID
**Endpoint**: `GET /users/{id}`

### Get User by Email
**Endpoint**: `GET /users/email/{email}`

### Get Agent by License ID
**Endpoint**: `GET /users/license/{licenseId}`

### Update User
**Endpoint**: `PUT /users/{id}`

**Request Body**:
```json
{
  "fullName": "Updated Name",
  "phone": "+250788999999",
  "region": "Northern"
}
```

## Error Responses

All endpoints may return the following error responses:

**400 Bad Request**:
```json
{
  "error": "Invalid request data"
}
```

**404 Not Found**:
```json
{
  "error": "Resource not found"
}
```

**500 Internal Server Error**:
```json
{
  "error": "Internal server error"
}
```

## Access Levels

- `VIEW_ONLY`: Can only view taxpayer records
- `EDIT_IMPORTS`: Can view and edit import declarations
- `FULL_ACCESS`: Complete access to all taxpayer records

## License Status

- `PENDING`: Application submitted, awaiting review
- `ACTIVE`: License is active and valid
- `SUSPENDED`: Temporarily suspended
- `REVOKED`: Permanently revoked
