<div align="center">

# 🔐 PQ-JWS

### Quantum-resistant JWTs with **ML-DSA** signatures

JWT authentication in Spring Boot that signs tokens with the post-quantum **ML-DSA-65** algorithm (FIPS 204) instead of RSA or ECDSA.

![Java](https://img.shields.io/badge/Java-25-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-Stateless-6DB33F?logo=springsecurity&logoColor=white)
![Nimbus JOSE](https://img.shields.io/badge/Nimbus%20JOSE%2BJWT-10.11.1-blue)
![PQC](https://img.shields.io/badge/PQC-ML--DSA--65%20(FIPS%20204)-purple)

</div>

---

## 📖 About the Project

Common JWT signature algorithms such as `RS256` and `ES256` rely on mathematical problems (integer factorization and discrete logarithms) that a sufficiently large quantum computer could solve using Shor's algorithm.

**PQ-JWS** demonstrates how to integrate **ML-DSA** (the NIST-standardized algorithm based on CRYSTALS-Dilithium) with Nimbus JOSE+JWT and Spring Security using only Java's built-in API (`java.security`), without an additional cryptography library, to implement a complete login flow and access to protected APIs.

## ✨ Features

- 🛡️ **Post-quantum signatures:** Sign tokens with `ML-DSA-65` (NIST security category 3)
- ☕ **No Bouncy Castle required:** Use the JDK's native ML-DSA implementation directly (available since JDK 24, JEP 497)
- 🔌 **Nimbus integration:** Custom `JWSSigner` and `JWSVerifier` implementations and an `ML-DSA-65` extension to `JWSAlgorithm`
- 🚦 **Stateless Spring Security:** A dedicated JWT filter and `SessionCreationPolicy.STATELESS`
- 📑 **Swagger UI:** API documentation and testing with Bearer Token support

## 🧭 Authentication Flow

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant A as AuthController
    participant J as JwtService
    participant F as JwtAuthenticationFilter
    participant S as SecuredController

    C->>A: POST /auth/authenticate {username, password}
    A->>A: AuthenticationManager.authenticate()
    A->>J: generateToken(authorities, username)
    J->>J: Sign with the ML-DSA-65 private key
    J-->>C: { "token": "eyJhbGciOiJNTC1EU0EtNjUi..." }

    C->>F: GET /secure/helloWorld<br/>Authorization: Bearer <token>
    F->>J: Verify signature with public key + check expiration
    F->>F: Populate SecurityContext
    F->>S: Forward the request
    S-->>C: { "msg": "Hello PQC!", ... }
```

## 🏗️ Project Structure

```text
src/main/java
├── com/jws/pqjws
│   ├── PqJwsApplication.java              # Application entry point
│   ├── controller
│   │   ├── AuthController.java            # POST /auth/authenticate → issue a token
│   │   └── SecuredController.java         # GET  /secure/helloWorld → protected endpoint
│   ├── security
│   │   ├── configuration
│   │   │   └── AuthConfiguration.java     # SecurityFilterChain, in-memory user, BCrypt
│   │   ├── filter
│   │   │   └── JwtAuthenticationFilter.java  # Read the Bearer token and authenticate the request
│   │   └── jwt
│   │       ├── JwtService.java            # Create and validate tokens, extract claims
│   │       ├── pqc
│   │       │   ├── MlDsaKeyPairService.java  # Generate an ML-DSA-65 key pair
│   │       │   ├── Signer.java            # Raw signing with java.security.Signature
│   │       │   └── Verifier.java          # Verify raw signatures
│   │       └── util
│   │           ├── JwtUtil.java           # Builder for creating and parsing SignedJWT
│   │           ├── PqcJWSSigner.java      # Nimbus JWSSigner implementation
│   │           └── PqcJWSVerifier.java    # Nimbus JWSVerifier implementation
│   └── swagger
│       └── SpringDocConfig.java           # Define bearerAuth in OpenAPI
└── com/nimbusds/jose
    └── JWSAlgorithm.java                  # Extended version with ML-DSA-65 and the ML family
```

> [!NOTE]
> `com/nimbusds/jose/JWSAlgorithm.java` replaces the class of the same name in Nimbus to add the `ML-DSA-65` algorithm and `Family.ML`. When upgrading Nimbus, this file must be kept in sync with the new version.

## 🚀 Getting Started

### Prerequisites

- **JDK 25** (native ML-DSA support is available from JDK 24)
- No separate Maven installation is required; the project includes the Maven Wrapper

### Run the Application

```powershell
./mvnw spring-boot:run
```

The application starts at `http://localhost:8080`.

### Build the JAR

```powershell
./mvnw clean package
```

```powershell
java -jar target/PQ-JWS-0.0.1-SNAPSHOT.jar
```

## 🧪 Usage

### 1. Obtain a Token

The default test user is defined in `AuthConfiguration`:

| Username | Password | Role |
|:---:|:---:|:---:|
| `admin` | `123456` | `ROLE_USER` |

```bash
curl -X POST http://localhost:8080/auth/authenticate \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456"}'
```

```json
{
  "token": "eyJhbGciOiJNTC1EU0EtNjUifQ.eyJ1c2VybmFtZSI6ImFkbWluIi..."
}
```

The generated token header:

```json
{ "alg": "ML-DSA-65" }
```

And its claims:

```json
{
  "authority": "ROLE_USER",
  "username": "admin",
  "iat": 1765612800,
  "exp": 1765616400
}
```

### 2. Call a Protected Endpoint

```bash
curl http://localhost:8080/secure/helloWorld \
  -H "Authorization: Bearer <TOKEN>"
```

```json
{
  "msg": "Hello PQC!",
  "username": "admin",
  "grantedAuthorities": [ { "authority": "ROLE_USER" } ]
}
```

### 3. Swagger UI

<http://localhost:8080/swagger-ui/index.html>

Obtain a token from `/auth/authenticate`, click **Authorize**, and enter the token.

## 📡 API Endpoints

| Method | Path | Access | Description |
|:---:|---|:---:|---|
| `POST` | `/auth/authenticate` | 🌐 Public | Obtain a JWT signed with ML-DSA-65 |
| `GET` | `/secure/helloWorld` | 🔒 Token required | Return the username and roles |
| `GET` | `/swagger-ui/**` | 🌐 Public | Swagger interface |
| `GET` | `/v3/api-docs/**` | 🌐 Public | OpenAPI document |

## ⚖️ ML-DSA-65 vs. Classical Algorithms

| Algorithm | Public Key Size | Signature Size | Quantum Resistant |
|---|---:|---:|:---:|
| `ES256` (ECDSA P-256) | 64 bytes | 64 bytes | ❌ |
| `RS256` (RSA-2048) | 256 bytes | 256 bytes | ❌ |
| **`ML-DSA-65`** | **1952 bytes** | **3309 bytes** | ✅ |

> [!TIP]
> An ML-DSA signature is approximately 3.3 KB, resulting in tokens of around 4.5 KB. Account for this size when using the `Authorization` header, cookies, and reverse proxy header size limits (for example, `large_client_header_buffers` in Nginx).

## ⚠️ Limitations

This project is an **educational example**. Consider the following before using it in production:

- 🔑 **In-memory keys only:** A new key pair is generated on each startup, so restarting the server invalidates all previously issued tokens. Multiple service instances also cannot verify each other's tokens.
- 👤 **In-memory user:** The username and password are hardcoded.
- ⏱️ **Fixed token lifetime:** One hour, with no refresh tokens.
- 🧾 **Error handling:** Invalid or expired tokens currently raise a `RuntimeException`, returning `500` instead of `401`.

<div align="center">

Built with ☕ and 🔐 for a post-quantum future

</div>
