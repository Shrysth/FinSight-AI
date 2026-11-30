```markdown
# FinSight AI — Intelligent Personal Finance & Indian Tax Analytics Platform

**FinSight AI** is a cloud-native, microservices-based financial intelligence platform built with **Java 21**, **Spring Boot 4.2.0**, **Spring Cloud 2026.0.0**, and **Spring AI 2.1.0 (Google Gemini)**. It ingests raw PDF bank statements, sanitizes sensitive PII before LLM inference, categorizes transactions using structured AI outputs, compares Indian Income Tax liabilities under the **Old vs. New Tax Regimes (FY 2026–27)**, and generates downloadable executive PDF financial reports.

---

## Architecture Overview

FinSight AI follows a reactive gateway and service-discovery microservices pattern engineered to run reliably within constrained cloud environments (2 vCPU / 8 GB RAM GitHub Codespaces Free Tier) as well as local Windows/Linux workstations.


```

```
                    ┌──────────────────────────────────┐
                    │           Client / cURL          │
                    └────────────────┬─────────────────┘
                                     │ HTTP :8080
                                     ▼
                    ┌──────────────────────────────────┐
                    │           API Gateway            │
                    │  Spring Cloud Gateway (WebFlux)  │
                    │    • Stateful JWT Validation     │
                    │    • X-User-Id Header Injection  │
                    └───────┬──────────────────┬───────┘
                            │                  │
           lb://user-auth-service        lb://finance-ai-service
                            │                  │
                            ▼                  ▼
           ┌────────────────────────┐  ┌───────────────────────────┐
           │   User Auth Service    │  │    Finance AI Service     │
           │      Port :8081        │  │        Port :8082         │
           │                        │  │                           │
           │ • Registration / Login │  │ • PDFBox Text Extraction  │
           │ • HS384 JWT + JTI      │  │ • Regex PII Sanitization  │
           │ • Token Revocation DB  │  │ • Spring AI (Gemini)      │
           │ • H2 File Persistence  │  │ • FY 2026-27 Tax Engine   │
           └───────────┬────────────┘  │ • OpenPDF Report Builder  │
                       │               │ • OpenFeign Auth Client   │
                       │               └─────────────┬─────────────┘
                       │                             │
                       └──────────────┬──────────────┘
                                      │ Service Registration & Discovery
                                      ▼
                    ┌──────────────────────────────────┐
                    │      Netflix Eureka Server       │
                    │            Port :8761            │
                    └──────────────────────────────────┘

```

```

### Core Engineering Highlights

* **Zero-Trust Reactive Edge (`api-gateway`):** A custom reactive `GlobalFilter` validates Bearer JWTs against `user-auth-service` via non-blocking `WebClient`, rejects revoked tokens immediately, and injects trusted `X-User-Id` and `X-User-Role` headers into downstream requests.
* **Stateful JWT Revocation (`user-auth-service`):** Combines stateless HS384 JWT performance with a server-side `jti` (JWT ID) revocation store in H2, enabling true instant logout (`POST /api/users/logout`).
* **Privacy-First AI Pipeline (`finance-ai-service`):** Extracts text locally using **Apache PDFBox**, redacts account numbers, PANs, IFSC codes, emails, and phone numbers via `PiiMasker` before calling **Google Gemini** through Spring AI `ChatClient`, and maps responses directly into strongly typed Java DTOs.
* **Inter-Service Communication:** Uses **OpenFeign** with custom `FeignClientConfig` header propagation so `finance-ai-service` seamlessly fetches user tax preferences and age brackets from `user-auth-service` via Eureka load balancing (`lb://`).
* **Automated PDF Report Generation:** Builds multi-section financial summaries—complete with category breakdowns, regime comparisons, and savings recommendations—using **OpenPDF**.
* **Resource-Tuned JVM Footprint:** Orchestration scripts configure explicit heap limits (`-Xmx256m` to `-Xmx512m`) and `-XX:+UseSerialGC` so all four JVMs run comfortably under 1.5 GB total RAM.

---

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Runtime** | Java 21 (LTS) |
| **Core Frameworks** | Spring Boot 4.2.0, Spring Cloud 2026.0.0, Spring Security |
| **Service Mesh & Routing** | Spring Cloud Gateway (WebFlux), Netflix Eureka, Spring Cloud OpenFeign |
| **Generative AI** | Spring AI 2.1.0, Google Gemini (`gemini-2.5-flash` / `gemini-2.0-flash`) |
| **Document Processing** | Apache PDFBox (Extraction), OpenPDF (Report Generation) |
| **Persistence** | Spring Data JPA, Hibernate, H2 File-Based Database |
| **Security & Auth** | JJWT (HS384), BCrypt Password Hashing, Stateful `jti` Blacklisting |
| **Build & Automation** | Maven Multi-Module Wrapper (`./mvnw`), Bash & PowerShell Orchestration |

---

## Microservices & Ports

| Module | Artifact / Package | Port | JVM Heap Cap | Responsibility |
| :--- | :--- | :---: | :---: | :--- |
| `eureka-server` | `com.shrysth.finsight.eureka_server` | `8761` | `256 MB` | Service registry and health monitoring |
| `api-gateway` | `com.shrysth.finsight.api_gateway` | `8080` | `256 MB` | Single entry point, routing, reactive JWT verification |
| `user-auth-service` | `com.shrysth.finsight.user_auth_service` | `8081` | `384 MB` | User accounts, financial profiles, JWT issuance & logout revocation |
| `finance-ai-service` | `com.shrysth.finsight.finance_ai_service` | `8082` | `512 MB` | PDF parsing, PII masking, Gemini categorization, tax engine, PDF reports |

---

## FY 2026–27 Indian Income Tax Engine

`IndianTaxService` computes and compares exact tax liabilities across both Indian tax regimes, factoring in standard deductions, age-based basic exemption limits, Section 87A rebates, and a 4% Health & Education Cess:

| Feature | New Tax Regime (Default — FY 2026–27) | Old Tax Regime (Optional) |
| :--- | :--- | :--- |
| **Standard Deduction** | ₹75,000 | ₹50,000 |
| **Chapter VI-A & HRA Deductions** | Not applicable | Supported (`80C`, `80D`, `HRA` / other exemptions) |
| **Tax Slabs** | • ₹0 – ₹4,00,000: **Nil**<br>• ₹4,00,001 – ₹8,00,000: **5%**<br>• ₹8,00,001 – ₹12,00,000: **10%**<br>• ₹12,00,001 – ₹16,00,000: **15%**<br>• ₹16,00,001 – ₹20,00,000: **20%**<br>• ₹20,00,001 – ₹24,00,000: **25%**<br>• Above ₹24,00,000: **30%** | Age-tiered (`BELOW_60`, `SENIOR_60_TO_80`, `SUPER_SENIOR_ABOVE_80`):<br>• Up to ₹2.5L / ₹3L / ₹5L: **Nil**<br>• Up to ₹5,00,000: **5%**<br>• ₹5,00,001 – ₹10,00,000: **20%**<br>• Above ₹10,00,000: **30%** |
| **Section 87A Rebate** | Zero tax up to ₹12,00,000 taxable income | Zero tax up to ₹5,00,000 taxable income |
| **Cess** | 4% Health & Education Cess | 4% Health & Education Cess |

---

## API Reference (via API Gateway `:8080`)

### Authentication & User Profile (`/api/users/**`)

| Method | Endpoint | Auth Required | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/users/register` | No | Register a user with salary, age group, and preferred tax regime |
| `POST` | `/api/users/login` | No | Authenticate credentials and receive an HS384 JWT |
| `GET` | `/api/users/profile` | **Yes** | Retrieve the authenticated user's profile (`X-User-Id` injected by Gateway) |
| `PUT` | `/api/users/profile` | **Yes** | Update annual salary, age group, or preferred tax regime |
| `POST` | `/api/users/logout` | **Yes** | Revoke the active JWT `jti` immediately in the database |

### Financial Intelligence & Tax Simulation (`/api/v1/finance/**`)

| Method | Endpoint | Auth Required | Description |
| :--- | :--- | :---: | :--- |
| `POST` | `/api/v1/finance/tax/simulate` | **Yes** | Compare Old vs. New Regime tax liability and optimal savings |
| `POST` | `/api/v1/finance/statements/upload` | **Yes** | Upload a PDF bank statement (`multipart/form-data`) for AI categorization & tax analysis |
| `GET` | `/api/v1/finance/reports` | **Yes** | List all generated financial reports for the authenticated user |
| `GET` | `/api/v1/finance/reports/{reportId}` | **Yes** | Fetch full report details, category summaries, and categorized transactions |
| `GET` | `/api/v1/finance/reports/{reportId}/pdf` | **Yes** | Download the formatted executive PDF report (`application/pdf`) |

---

## Getting Started

### Prerequisites

* **Java 21** (`java -version`)
* **Maven 3.9+** (or the included `./mvnw` / `mvnw.cmd` wrapper)
* **Google Gemini API Key** (from [Google AI Studio](https://aistudio.google.com/))

### Environment Variables

Set the following variables in your shell or a root `.env` file (ignored by Git):

```bash
export JWT_SECRET="your-256-bit-or-384-bit-base64-secret-key-here"
export GEMINI_API_KEY="your-google-gemini-api-key"

```

---

### Option 1: GitHub Codespaces / Linux / macOS (One-Command Startup)

1. **Clone the repository:**
```bash
git clone [https://github.com/Shrysth/FinSight-AI.git](https://github.com/Shrysth/FinSight-AI.git)
cd FinSight-AI

```


2. **Make orchestration scripts executable and start all 4 microservices:**
```bash
chmod +x mvnw scripts/*.sh
./scripts/start-all.sh

```


`start-all.sh` builds all modules (`-DskipTests`), starts Eureka (`8761`), waits until service discovery is healthy, and launches `user-auth-service` (`8081`), `finance-ai-service` (`8082`), and `api-gateway` (`8080`) in the background with logs written to `.run/*.log`.
3. **Verify Eureka Service Registration:**
Open `http://localhost:8761` (or forward port `8761` in Codespaces) to confirm `API-GATEWAY`, `USER-AUTH-SERVICE`, and `FINANCE-AI-SERVICE` are `UP`.
4. **Stop all services cleanly:**
```bash
./scripts/stop-all.sh

```



---

### Option 2: Windows Local Development

1. **Build all modules from the repository root (`cmd` or PowerShell):**
```powershell
.\mvnw.cmd clean package -DskipTests

```


2. **Start each microservice in a dedicated terminal window (in order):**
```powershell
# Terminal 1 — Eureka Discovery Server (:8761)
java -Xmx256m -XX:+UseSerialGC -jar eureka-server\target\eureka-server-0.0.1-SNAPSHOT.jar

# Terminal 2 — User Auth Service (:8081)
java -Xmx384m -XX:+UseSerialGC -jar user-auth-service\target\user-auth-service-0.0.1-SNAPSHOT.jar

# Terminal 3 — Finance AI Service (:8082)
java -Xmx512m -XX:+UseSerialGC -jar finance-ai-service\target\finance-ai-service-0.0.1-SNAPSHOT.jar

# Terminal 4 — API Gateway (:8080)
java -Xmx256m -XX:+UseSerialGC -jar api-gateway\target\api-gateway-0.0.1-SNAPSHOT.jar

```



---

## End-to-End Quick Test (`cURL`)

```bash
# 1. Register a user
curl -s -X POST http://localhost:8080/api/users/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "shrysth",
    "fullName": "Shrysth Shukla",
    "email": "shrysth@example.com",
    "password": "StrongPass123!",
    "annualSalary": 1450000,
    "preferredTaxRegime": "NEW",
    "ageGroup": "BELOW_60"
  }'

# 2. Login and capture JWT
TOKEN=$(curl -s -X POST http://localhost:8080/api/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"shrysth","password":"StrongPass123!"}' | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

# 3. Simulate FY 2026-27 Income Tax (Old vs. New Regime)
curl -s -X POST http://localhost:8080/api/v1/finance/tax/simulate \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "grossAnnualIncome": 1450000,
    "ageGroup": "BELOW_60",
    "section80CDeduction": 150000,
    "section80DDeduction": 25000,
    "hraOrOtherDeductions": 180000
  }'

# 4. Upload a PDF Bank Statement for AI Categorization & Report Generation
curl -s -X POST http://localhost:8080/api/v1/finance/statements/upload \
  -H "Authorization: Bearer $TOKEN" \
  -F "file=@/path/to/bank-statement.pdf"

```

---

## Project Structure

```text
FinSight-AI/
├── pom.xml                     # Root Maven multi-module parent POM
├── mvnw / mvnw.cmd             # Maven Wrapper scripts
├── scripts/
│   ├── start-all.sh            # Sequential build & memory-capped startup script
│   └── stop-all.sh             # Graceful PID-based shutdown script
├── eureka-server/              # Netflix Eureka discovery server (:8761)
├── api-gateway/                # Spring Cloud Gateway WebFlux + JWT filter (:8080)
├── user-auth-service/          # Auth, profiles, HS384 JWT & revocation (:8081)
└── finance-ai-service/         # PDFBox, PII masker, Gemini AI, Tax Engine & OpenPDF (:8082)

```

---

## Author

**Shrysth Shukla**

Backend & Cloud Microservices Engineer — Java | Spring Boot | Spring Cloud | Generative AI

```