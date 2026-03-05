#  CurrencyApp — Spring Boot RestTemplate

A Spring Boot application that fetches real-time currency exchange rates using **RestTemplate** and the [ExchangeRate API](https://open.er-api.com).

---

## Tech Stack

| Technology | Version | Purpose |
|---|---|---|
| Java | 21 | Language |
| Spring Boot | 4.0.3 | Framework |
| spring-boot-starter-webmvc | 4.0.3 | RestTemplate + MVC |
| Apache HttpClient5 | BOM managed | Timeout configuration |
| Lombok | Latest | Reduces boilerplate |

---

## Project Structure

```
currencyApp/
├── src/main/java/com/naveenmandal/currencyApp/
│   ├── CurrencyAppApplication.java       # Main entry point
│   ├── config/
│   │   └── AppConfig.java                # RestTemplate bean with timeout
│   ├── model/
│   │   ├── ExchangeRateResponse.java     # Maps API JSON response
│   │   └── ConversionResult.java         # Our own response shape
│   ├── service/
│   │   └── CurrencyService.java          # All RestTemplate calls
│   ├── controller/
│   │   └── CurrencyController.java       # REST endpoints
│   └── exception/
│       └── GlobalExceptionHandler.java   # Centralized error handling
└── src/main/resources/
    └── application.properties            # API URL + timeout config
```

---

## Configuration — `application.properties`

```properties
currency.api.base-url=https://open.er-api.com/v6/latest
currency.api.connect-timeout=3000
currency.api.read-timeout=5000
```

---

## Dependencies — `pom.xml`

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-webmvc</artifactId>
    </dependency>
    <dependency>
        <groupId>org.apache.httpcomponents.client5</groupId>
        <artifactId>httpclient5</artifactId>
    </dependency>
    <dependency>
        <groupId>org.projectlombok</groupId>
        <artifactId>lombok</artifactId>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-devtools</artifactId>
        <scope>runtime</scope>
        <optional>true</optional>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

---

## External API

**Base URL:** `https://open.er-api.com/v6/latest/{currency}`

**Example:** `https://open.er-api.com/v6/latest/USD`

**Sample Response:**
```json
{
  "result": "success",
  "base_code": "USD",
  "time_last_update_utc": "Tue, 03 Mar 2026 00:02:32 +0000",
  "rates": {
    "INR": 91.632632,
    "EUR": 0.854186,
    "JPY": 157.245455
  }
}
```

---

## API Endpoints

### 1. Get All Rates
```
GET /api/currency/rates/{currency}
```
Returns all exchange rates for the given base currency.

**Example:**
```
GET http://localhost:8080/api/currency/rates/USD
```

---

### 2. Get All Rates (with status logging)
```
GET /api/currency/rates/{currency}/status
```
Same as above but also logs HTTP status code and headers to the console.

**Example:**
```
GET http://localhost:8080/api/currency/rates/USD/status
```

---

### 3. Get Specific Rate
```
GET /api/currency/rate?from={from}&to={to}
```
Returns the exchange rate between two currencies.

**Example:**
```
GET http://localhost:8080/api/currency/rate?from=USD&to=INR
```
**Response:**
```json
91.632632
```

---

### 4. Convert Currency 
```
GET /api/currency/convert?from={from}&to={to}&amount={amount}
```
Converts an amount from one currency to another.

**Example:**
```
GET http://localhost:8080/api/currency/convert?from=USD&to=INR&amount=100
```
**Response:**
```json
{
  "from": "USD",
  "to": "INR",
  "amount": 100.0,
  "rate": 91.632632,
  "convertedAmount": 9163.26,
  "lastUpdated": "Tue, 03 Mar 2026 00:02:32 +0000"
}
```

---

### 5. Get Rates (with error handling)
```
GET /api/currency/safe/{currency}
```
Same as Get All Rates but with full error handling for 4xx, 5xx, and network errors.

**Example:**
```
GET http://localhost:8080/api/currency/safe/GBP
```

---

## Error Response

If an invalid currency or error occurs:
```json
{
  "error": "Currency not found: XYZ"
}
```

---

## 🔧 RestTemplate Methods Used

| Method | Used In | Purpose |
|---|---|---|
| `getForObject()` | `getRates()` | Simplest GET, returns body directly |
| `getForEntity()` | `getRatesWithStatus()` | GET with status code + headers |
| `exchange()` with headers | `getRatesWithHeaders()` | GET with custom headers |
| `exchange()` with URI vars | `getRatesWithUriVar()` | GET with `{placeholder}` in URL |

---

## How to Run

```bash
# 1. Clone the project
git clone https://github.com/naveenmandal/currencyApp.git

# 2. Navigate into the project
cd currencyApp

# 3. Run with Maven
./mvnw spring-boot:run
```

App starts at: `http://localhost:8080`

---

## How to Test

**Option 1 — Browser** (GET only)
```
http://localhost:8080/api/currency/convert?from=USD&to=INR&amount=100
```

**Option 2 — Postman**
- Open Postman → New Request → Select `GET` → Paste URL → Send

**Option 3 — IntelliJ HTTP Client**

Create `requests.http` file:
```http
### Get all rates
GET http://localhost:8080/api/currency/rates/USD

### Get specific rate
GET http://localhost:8080/api/currency/rate?from=USD&to=INR

### Convert currency
GET http://localhost:8080/api/currency/convert?from=USD&to=INR&amount=100

### Safe endpoint
GET http://localhost:8080/api/currency/safe/GBP
```

**Option 4 — curl**
```bash
curl "http://localhost:8080/api/currency/convert?from=USD&to=INR&amount=100"
```

---

## 📝 Key Concepts Learned

- **RestTemplate** — Spring's synchronous HTTP client for calling external APIs
- **`@Value`** — Injects values from `application.properties` into Java fields
- **`@JsonProperty`** — Maps JSON field names (like `base_code`) to Java field names (like `baseCode`)
- **`@JsonIgnoreProperties(ignoreUnknown = true)`** — Ignores extra JSON fields not mapped in your model
- **`@Data`** — Lombok annotation that auto-generates getters, setters, toString, equals, hashCode
- **`HttpComponentsClientHttpRequestFactory`** — Configures connect and read timeouts on RestTemplate
- **`@RestControllerAdvice`** — Global exception handler for all controllers

---

## Author

**Naveen Mandal**
