# gRPC Stock Trading Application

A distributed stock trading system built with **Java**, **Spring Boot**, and **gRPC**. This project demonstrates modern microservices architecture with real-time bidirectional streaming capabilities.

## 📋 Project Overview

This application consists of two main components:
- **Stock Trading Server**: Provides gRPC services for stock price queries and trading operations
- **Stock Trading Client**: Consumes gRPC services from the server

The application showcases various gRPC communication patterns:
- **Unary RPC**: Simple request-response (get stock price)
- **Server Streaming**: Real-time stock price updates
- **Client Streaming**: Bulk order placement
- **Bidirectional Streaming**: Live stock trading with real-time updates

## 🏗️ Architecture

```
┌─────────────────────────────────────┐
│   Stock Trading Client              │
│  (Spring Boot + gRPC Stubs)        │
│                                     │
│  - GrpcClientConfig (Manual setup) │
│  - StockClientService (Service)    │
└──────────────┬──────────────────────┘
               │
        gRPC Channel (PLAINTEXT)
               │
               ▼
┌─────────────────────────────────────┐
│   Stock Trading Server              │
│  (Spring Boot + gRPC Services)     │
│                                     │
│  - StockTradingServiceImpl           │
│  - Database Integration             │
│  - Real-time Updates                │
└─────────────────────────────────────┘
```

## 📦 Project Structure

```
Java/
├── grpc-stock-trading-client/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/javatechie/
│   │   │   │   ├── StockTradingClientApplication.java
│   │   │   │   ├── config/
│   │   │   │   │   └── GrpcClientConfig.java
│   │   │   │   └── service/
│   │   │   │       └── StockClientService.java
│   │   │   ├── proto/
│   │   │   │   └── stock_trading.proto
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
├── grpc-stock-trading-server/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/javatechie/
│   │   │   │   ├── StockTradingServerApplication.java
│   │   │   │   ├── entity/
│   │   │   │   │   └── Stock.java
│   │   │   │   ├── repository/
│   │   │   │   │   └── StockRepository.java
│   │   │   │   └── service/
│   │   │   │       └── StockTradingServiceImpl.java
│   │   │   ├── proto/
│   │   │   │   └── stock_trading.proto
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── application.properties
│   │   └── test/
│   └── pom.xml
│
└── README.md
```

## 🛠️ Prerequisites

- **Java 21** or higher
- **Maven 3.6+**
- **Spring Boot 3.4.4**
- **gRPC 1.70.0**

## 📥 Installation

### 1. Clone the Repository
```bash
git clone https://github.com/MrunalHedau4102/grpc.git
cd Java
```

### 2. Build the Project
```bash
# Build server
cd grpc-stock-trading-server
mvn clean install

# Build client (in a new terminal)
cd grpc-stock-trading-client
mvn clean install
```

## 🚀 Running the Application

### Step 1: Start the gRPC Server
```bash
cd grpc-stock-trading-server
mvn spring-boot:run
```
**Expected Output:**
```
Started StockTradingServerApplication in X.XXX seconds (JVM running for X.XXX)
Server running on port 9090...
```

### Step 2: Run the gRPC Client
In a new terminal:
```bash
cd grpc-stock-trading-client
mvn spring-boot:run
```

## 📡 API Endpoints / gRPC Services

### 1. **Get Stock Price** (Unary RPC)
```proto
service StockTradingService {
  rpc GetStockPrice(StockRequest) returns (StockResponse) {}
}
```
**Example:**
```java
StockResponse response = stockClientService.getStockPrice("AAPL");
System.out.println("Price: " + response.getPrice());
```

### 2. **Subscribe Stock Price** (Server Streaming)
Real-time stock price updates for a given symbol.
```proto
rpc SubscribeStockPrice(StockRequest) returns (stream StockResponse) {}
```

### 3. **Bulk Stock Order** (Client Streaming)
Place multiple stock orders and receive a summary.
```proto
rpc BulkStockOrder(stream StockOrder) returns (OrderSummary) {}
```

### 4. **Live Stock Trading** (Bidirectional Streaming)
Real-time bidirectional communication for live trading.
```proto
rpc LiveStockTrading(stream StockOrder) returns (stream TradeStatusUpdate) {}
```

## ⚙️ Configuration

### Server Configuration (application.yml)
```yaml
server:
  port: 9090

grpc:
  server:
    port: 9090
    enable-keep-alive: true
```

### Client Configuration (application.yml)
```yaml
grpc:
  client:
    stockService:
      address: "static://localhost:9090"
      negotiationType: PLAINTEXT
```

## 📝 Protocol Buffer Definition

The gRPC services are defined in `stock_trading.proto`:

```proto
message StockRequest {
  string stockSymbol = 1;
}

message StockResponse {
  string stockSymbol = 1;
  double price = 2;
  string timestamp = 3;
}

message StockOrder {
  string orderId = 1;
  string stockSymbol = 2;
  string orderType = 3;  // BUY or SELL
  int32 quantity = 4;
  double price = 5;
}

message OrderSummary {
  int32 totalOrders = 1;
  double totalAmount = 2;
  int32 successfulOrders = 3;
}

message TradeStatusUpdate {
  string orderId = 1;
  string status = 2;
  string message = 3;
}
```

## 🔄 Key Implementation Details

### Client-Side Improvements
- **Manual gRPC Channel**: No dependency on `grpc-client-spring-boot-starter`
- **Dependency Injection**: Channel is created via Spring configuration
- **Flexible Configuration**: Server address read from `application.yml`

### Server-Side Features
- **Database Integration**: JPA/Hibernate for persistent storage
- **Real-time Processing**: Async streaming responses
- **Error Handling**: Comprehensive error handling in all RPC methods

## 📊 Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 21 | Programming Language |
| Spring Boot | 3.4.4 | Framework |
| gRPC | 1.70.0 | RPC Framework |
| Protocol Buffers | 3.25.6 | Serialization |
| Maven | 3.6+ | Build Tool |
| JPA/Hibernate | Latest | ORM |

## 🧪 Testing

Run unit tests:
```bash
# For server
cd grpc-stock-trading-server
mvn test

# For client
cd grpc-stock-trading-client
mvn test
```

## 🐛 Troubleshooting

### Issue: Client cannot connect to server
**Solution:** Ensure the server is running on port 9090 and the client's `application.yml` has the correct server address.

### Issue: Protocol Buffer compilation error
**Solution:** Run `mvn clean compile` to regenerate gRPC stubs.

### Issue: Port 9090 already in use
**Solution:** Change the port in server's `application.yml` and update the client's configuration accordingly.

## 📚 Resources

- [gRPC Java Documentation](https://grpc.io/docs/languages/java/)
- [Spring Boot gRPC Integration](https://spring.io/projects/spring-grpc)
- [Protocol Buffers Guide](https://developers.google.com/protocol-buffers)

## 👨‍💻 Author

**Mrunal Hedau**

## 📄 License

This project is open source and available under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📮 Contact

For questions or support, please open an issue in the repository.

---

**Last Updated:** May 27, 2026
**Version:** 1.0.0
