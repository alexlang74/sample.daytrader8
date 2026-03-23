# DayTrader 8 — Codebase Visualization

DayTrader 8 is an IBM/Apache-licensed Java EE 8 benchmark application simulating an online stock brokerage. It runs on Open Liberty (and is portable to WildFly/Payara). The sections below visualize every major architectural concern.

---

## 1. High-Level Layered Architecture

```mermaid
graph TB
    subgraph BROWSER["Browser / Client"]
        B1[HTML Frameset<br/>index.html]
        B2[JSF Facelets<br/>*.xhtml]
        B3[WebSocket Client<br/>JS]
        B4[REST Client]
    end

    subgraph VIEW["View Layer  (src/main/webapp)"]
        V1[JSP Pages<br/>tradehome.jsp, quote.jsp …]
        V2[JSF Facelets<br/>tradehome.xhtml, portfolio.xhtml …]
        V3[Static HTML<br/>PingWebSocket*.html]
    end

    subgraph CONTROLLER["Controller / Action Layer"]
        C1[TradeAppServlet<br/>/app]
        C2[TradeServletAction<br/>session-scoped CDI]
        C3[JSF Backing Beans<br/>TradeAppJSF, MarketSummaryJSF …]
        C4[JAX-RS Resources<br/>QuoteResource, BroadcastResource]
        C5[WebSocket Endpoint<br/>MarketSummaryWebSocket]
        C6[TradeConfigServlet<br/>/config]
        C7[TradeScenarioServlet<br/>/TradeScenario]
        C8[Ping Servlets<br/>~73 benchmark primitives]
    end

    subgraph SERVICE["Service Layer"]
        S0([TradeServices<br/>interface])
        S1[TradeSLSBBean<br/>EJB3 + JPA]
        S2[TradeDirect<br/>CDI + JDBC]
        S3[DirectSLSBBean<br/>EJB façade → Direct]
        S4[DTBroker3MDB<br/>JMS Queue listener]
        S5[DTStreamer3MDB<br/>JMS Topic listener]
        S6[MarketSummarySingleton<br/>Singleton EJB cache]
    end

    subgraph DATA["Data Layer"]
        D1[(Derby RDBMS<br/>jdbc/TradeDataSource)]
        D2[JPA EntityManager]
        D3[JDBC DataSource]
        D4[JMS Queue<br/>jms/TradeBrokerQueue]
        D5[JMS Topic<br/>jms/TradeStreamerTopic]
    end

    subgraph ENTITIES["JPA Entities"]
        E1[AccountDataBean]
        E2[AccountProfileDataBean]
        E3[HoldingDataBean]
        E4[OrderDataBean]
        E5[QuoteDataBean]
    end

    B1 --> C1
    B2 --> C3
    B3 <-->|ws://| C5
    B4 --> C4

    C1 --> C2
    C2 --> S0
    C3 --> S0
    C4 --> S0
    C6 --> S0
    C7 --> S0

    C2 --> V1
    C3 --> V2

    S0 --> S1
    S0 --> S2
    S0 --> S3

    S1 --> D2
    S2 --> D3
    S3 --> S2

    D2 --> D1
    D3 --> D1

    S1 --> D4
    S2 --> D4
    D4 --> S4
    S4 --> D2

    S1 --> D5
    S5 -.->|CDI Event| C5
    D5 --> S5

    S1 --> S6
    S6 -.->|CDI Event| C5

    D2 --> ENTITIES
    D3 --> ENTITIES
```

---

## 2. Package / Module Structure

```mermaid
graph LR
    subgraph root["com.ibm.websphere.samples.daytrader"]
        direction TB
        PKG_IF["interfaces/\n─ TradeServices\n─ @TradeEJB, @TradeDB, @TradeJDBC\n─ @RuntimeMode\n─ @Trace, @MarketSummaryUpdate\n─ @QuotePriceChange"]
        PKG_ENT["entities/\n─ AccountDataBean\n─ AccountProfileDataBean\n─ HoldingDataBean\n─ OrderDataBean\n─ QuoteDataBean"]
        PKG_BEANS["beans/\n─ MarketSummaryDataBean\n─ RunStatsDataBean"]
        PKG_DIRECT["impl/direct/\n─ TradeDirect (JDBC)\n─ AsyncOrderSubmitter\n─ AsyncOrder\n─ KeySequenceDirect\n─ TradeDirectDBUtils"]
        PKG_EJB["impl/ejb3/\n─ TradeSLSBBean (JPA)\n─ MarketSummarySingleton\n─ AsyncScheduledOrderSubmitter\n─ AsyncScheduledOrder"]
        PKG_S2D["impl/session2direct/\n─ DirectSLSBBean"]
        PKG_MDB["mdb/\n─ DTBroker3MDB\n─ DTStreamer3MDB"]
        PKG_JAXRS["jaxrs/\n─ JAXRSApplication\n─ QuoteResource\n─ BroadcastResource"]
        PKG_SERVLET["web/servlet/\n─ TradeAppServlet\n─ TradeServletAction\n─ TradeScenarioServlet\n─ TradeConfigServlet\n─ TradeWebContextListener\n─ OrdersAlertFilter\n─ PrimFilter"]
        PKG_JSF["web/jsf/\n─ TradeAppJSF\n─ TradeConfigJSF\n─ MarketSummaryJSF\n─ PortfolioJSF\n─ QuoteJSF\n─ AccountDataJSF …"]
        PKG_WS["web/websocket/\n─ MarketSummaryWebSocket\n─ JsonEncoder/Decoder\n─ ActionDecoder\n─ ActionMessage"]
        PKG_PRIM["web/prims/  (~73 Ping servlets)\n─ JDBC, EJB, CDI, JMS\n─ WebSocket, JAX-RS\n─ HTTP/2, Bean Validation\n─ Servlet async/upgrade"]
        PKG_UTIL["util/\n─ TradeConfig (runtime config)\n─ Log\n─ FinancialUtils\n─ TraceInterceptor\n─ MDBStats\n─ Diagnostics …"]
    end

    PKG_IF --> PKG_DIRECT
    PKG_IF --> PKG_EJB
    PKG_IF --> PKG_S2D
    PKG_DIRECT --> PKG_ENT
    PKG_EJB --> PKG_ENT
    PKG_S2D --> PKG_DIRECT
    PKG_MDB --> PKG_IF
    PKG_SERVLET --> PKG_IF
    PKG_JSF --> PKG_IF
    PKG_JAXRS --> PKG_IF
    PKG_WS --> PKG_BEANS
    PKG_UTIL --> PKG_IF
    PKG_BEANS --> PKG_ENT
```

---

## 3. JPA Entity Relationships

```mermaid
erDiagram
    ACCOUNTPROFILE {
        string userid PK
        string passwd
        string fullname
        string address
        string email
        string creditcard
    }
    ACCOUNT {
        int accountid PK
        timestamp creationDate
        decimal openBalance
        decimal balance
        timestamp lastLogin
        timestamp loginCount
        int logoutCount
        string profile_userid FK
    }
    HOLDING {
        int holdingid PK
        double quantity
        decimal purchasePrice
        timestamp purchaseDate
        string quoteSymbol FK
        int account_accountid FK
    }
    ORDER {
        int orderid PK
        string orderType
        string orderStatus
        timestamp openDate
        timestamp completionDate
        double quantity
        decimal price
        decimal orderFee
        string account_accountid FK
        string holding_holdingid FK
        string quote_symbol FK
    }
    QUOTE {
        string symbol PK
        string companyName
        decimal price
        decimal open
        decimal high
        decimal low
        double volume
        double change
    }

    ACCOUNTPROFILE ||--|| ACCOUNT : "has"
    ACCOUNT ||--o{ HOLDING : "owns"
    ACCOUNT ||--o{ ORDER : "places"
    HOLDING }o--|| QUOTE : "references"
    ORDER }o--|| QUOTE : "references"
    ORDER }o--o| HOLDING : "affects"
```

---

## 4. TradeServices Strategy Pattern (Runtime-Mode CDI Injection)

```mermaid
classDiagram
    class TradeServices {
        <<interface>>
        +login(userId, password) AccountDataBean
        +logout(userId)
        +register(userId, password, ...) AccountDataBean
        +buy(userId, symbol, quantity, mode) OrderDataBean
        +sell(userId, holdingId, mode) OrderDataBean
        +getQuote(symbol) QuoteDataBean
        +getHoldings(userId) Collection~HoldingDataBean~
        +getOrders(userId) Collection~OrderDataBean~
        +getMarketSummary() MarketSummaryDataBean
        +updateQuotePriceVolume(symbol, price, volume) QuoteDataBean
        +createHolding(...) HoldingDataBean
        +resetTrade(deleteAll) RunStatsDataBean
        +getAccountData(userId) AccountDataBean
        +getAccountProfileData(userId) AccountProfileDataBean
    }

    class TradeSLSBBean {
        <<Stateless EJB>>
        -EntityManager em
        -UserTransaction ut
        -SessionContext sc
        +«@TradeEJB»
    }

    class TradeDirect {
        <<CDI ApplicationScoped>>
        -DataSource datasource
        -UserTransaction ut
        +«@TradeDB»
        +«@TradeJDBC»
    }

    class DirectSLSBBean {
        <<Stateless EJB>>
        -TradeDirect tradeDirect
        +«@TradeEJB» (session2direct mode)
        +delegates all calls to TradeDirect
    }

    class TradeConfig {
        <<Singleton Utility>>
        +RUNMODE_EJB3 = 0
        +RUNMODE_DIRECT = 1
        +RUNMODE_SESSION2DIRECT = 2
        +getRunTimeMode() int
    }

    class TradeServletAction {
        <<CDI SessionScoped>>
        -Instance~TradeServices~ tradeServicesEJB
        -Instance~TradeServices~ tradeServicesDirect
        +resolves impl via TradeConfig at runtime
    }

    TradeServices <|.. TradeSLSBBean : implements
    TradeServices <|.. TradeDirect : implements
    TradeServices <|.. DirectSLSBBean : implements
    DirectSLSBBean --> TradeDirect : delegates
    TradeServletAction --> TradeServices : injects via CDI
    TradeServletAction --> TradeConfig : reads mode
    TradeConfig --> TradeServices : determines impl
```

---

## 5. Servlet Request Flow

```mermaid
sequenceDiagram
    actor User
    participant Browser
    participant TradeAppServlet
    participant TradeServletAction
    participant TradeServices
    participant DB as Derby DB

    User->>Browser: Navigate to /daytrader/app?action=login
    Browser->>TradeAppServlet: GET /app?action=login&uid=…&passwd=…
    TradeAppServlet->>TradeServletAction: doLogin(uid, passwd, ctx)
    TradeServletAction->>TradeServices: login(uid, passwd)
    TradeServices->>DB: SELECT * FROM account WHERE userid=?
    DB-->>TradeServices: AccountDataBean
    TradeServices-->>TradeServletAction: AccountDataBean
    TradeServletAction->>TradeServletAction: Store in HttpSession
    TradeServletAction-->>TradeAppServlet: RequestDispatcher → tradehome.jsp
    TradeAppServlet-->>Browser: 200 OK — tradehome.jsp rendered

    User->>Browser: Click "Buy" on quote
    Browser->>TradeAppServlet: POST /app?action=buy&symbol=IBM&quantity=10
    TradeAppServlet->>TradeServletAction: doBuy(uid, symbol, qty)
    TradeServletAction->>TradeServices: buy(uid, "IBM", 10.0, mode)
    TradeServices->>DB: INSERT INTO orders …
    TradeServices->>DB: UPDATE holding …
    TradeServices->>DB: UPDATE account (debit balance)
    DB-->>TradeServices: OrderDataBean
    TradeServices-->>TradeServletAction: OrderDataBean
    TradeServletAction-->>TradeAppServlet: RequestDispatcher → order.jsp
    TradeAppServlet-->>Browser: 200 OK — order confirmation
```

---

## 6. Asynchronous Order Processing Flow

```mermaid
flowchart TD
    A([buy / sell called]) --> B{orderProcessingMode?}
    B -->|SYNCH| C[Process order synchronously\nin same transaction]
    B -->|ASYNCH_CDI| D[ManagedExecutorService\nAsyncOrderSubmitter]
    B -->|ASYNCH_EJB_TIMER| E[EJB @Asynchronous\nAsyncScheduledOrderSubmitter]
    B -->|ASYNCH_2PHASE| F[Publish to JMS Queue\njms/TradeBrokerQueue]

    C --> Z([Order complete\nHolding updated\nBalance adjusted])
    D --> Z
    E --> Z

    F --> G[DTBroker3MDB\n@MessageDriven\nlistens on TradeBrokerQueue]
    G --> H[EntityManager / JDBC\nProcess order in new TX]
    H --> Z

    Z --> I[Publish to JMS Topic\njms/TradeStreamerTopic\nquote price change]
    I --> J[DTStreamer3MDB\n@MessageDriven\nlistens on TradeStreamerTopic]
    J --> K[Fire CDI Event\n@QuotePriceChange]
    K --> L[MarketSummaryWebSocket\nonQuotePriceChange]
    L --> M([Push update to\nall browser WebSocket clients])
```

---

## 7. WebSocket Real-Time Market Update Architecture

```mermaid
graph LR
    subgraph SERVER
        SVC[TradeServices\nimpl]
        MS[MarketSummarySingleton\nEJB @Singleton]
        MDB[DTStreamer3MDB\nJMS Topic MDB]
        WSE[MarketSummaryWebSocket\n@ServerEndpoint]
        ENC[QuotePriceChangeListEncoder\nJsonEncoder]
    end

    subgraph JMS_INFRA["JMS Infrastructure (Liberty wasJms)"]
        QUEUE[TradeBrokerQueue]
        TOPIC[TradeStreamerTopic]
    end

    subgraph BROWSER["Browser Clients"]
        WS1[WebSocket Client 1]
        WS2[WebSocket Client 2]
        WSN[WebSocket Client N]
    end

    SVC -->|updateQuotePriceVolume| MS
    SVC -->|send JMS msg| TOPIC
    TOPIC --> MDB
    MDB -->|fire CDI @QuotePriceChange event| WSE
    MS -->|fire CDI @MarketSummaryUpdate event| WSE
    WSE --> ENC
    ENC -->|JSON frame| WS1
    ENC -->|JSON frame| WS2
    ENC -->|JSON frame| WSN
```

---

## 8. JAX-RS REST API Map

```mermaid
graph TD
    APP[JAXRSApplication\n@ApplicationPath /rest] --> QR
    APP --> BR

    subgraph QR["QuoteResource  /rest/quotes"]
        Q1["GET /rest/quotes/{symbol}\ngetQuote()"]
        Q2["GET /rest/quotes\ngetQuotes() — all symbols"]
        Q3["PUT /rest/quotes/{symbol}\nupdateQuote()"]
    end

    subgraph BR["BroadcastResource  /rest/broadcast"]
        B1["GET /rest/broadcast\nbroadcastMarketSummary()"]
    end

    QR --> TS([TradeServices])
    BR --> TS
```

---

## 9. Benchmark Primitive Servlets Taxonomy (~73 Ping servlets)

```mermaid
mindmap
  root((Ping Primitives\nweb/prims))
    Servlet
      PingServlet
      PingServlet30Async
      PingServlet31Async
      PingManagedThread
      PingManagedExecutor
      PingSession1 / 2 / 3
      PingUpgradeServlet
    JDBC
      PingJDBCRead
      PingJDBCRead2JSP
      PingJDBCWrite
      PingServlet2DB
    EJB
      PingServlet2Session
      PingServlet2Session2Entity
      PingServlet2TwoPhase
      PingServlet2SessionLocal
    CDI
      PingServletCDI
      PingServletCDIEvent
      PingEJBLocal
    JMS / MDB
      PingServlet2MDBQueue
      PingServlet2MDBTopic
    WebSocket
      PingWebSocketTextSync
      PingWebSocketTextAsync
      PingWebSocketBinary
      PingWebSocketJson
    JAX-RS
      JAXRSSyncService
    HTTP/2
      PingServletPush
      PingServletSimple
    Bean Validation
      PingServletBeanValSimple1
      PingServletBeanValCDI
      PingServletBeanValEJB
```

---

## 10. Build & Deployment Pipeline

```mermaid
flowchart LR
    SRC[Java Sources\nJSP / JSF / HTML\nserver.xml] -->|mvn package| WAR[daytrader8.war]
    WAR -->|Liberty Maven Plugin\nliberty:run| OL[Open Liberty Server\n:9080 / :9443]
    WAR -->|switchToWF.sh\nmvn package| WF[WildFly Server]
    WAR -->|switchToPayara.sh\nmvn package| PA[Payara / GlassFish]

    OL -->|jdbc/TradeDataSource| DERBY[(Apache Derby\nEmbedded DB)]
    OL -->|wasJmsServer-1.0| JMS[Liberty JMS\nQueue + Topic]

    subgraph CONFIG["Configuration (server.xml)"]
        F1[ejb-3.2]
        F2[servlet-4.0]
        F3[jsf-2.3]
        F4[jpa-2.2]
        F5[cdi-2.0]
        F6[websocket-1.1]
        F7[jaxrs-2.1]
        F8[mdb-3.2]
        F9[wasJmsServer-1.0\nwasJmsClient-2.0]
        F10[beanValidation-2.0]
        F11[concurrent-1.0]
        F12[jsonp-1.1 / jsonb-1.0]
    end

    OL --- CONFIG
```

---

## Summary

| Concern | Key Classes / Files |
|---|---|
| **Service contract** | `interfaces/TradeServices.java` |
| **EJB3 + JPA impl** | `impl/ejb3/TradeSLSBBean.java` |
| **JDBC Direct impl** | `impl/direct/TradeDirect.java` (~1800 lines) |
| **EJB façade impl** | `impl/session2direct/DirectSLSBBean.java` |
| **Async order processing** | `mdb/DTBroker3MDB.java`, `AsyncOrderSubmitter`, `AsyncScheduledOrderSubmitter` |
| **Live market push** | `mdb/DTStreamer3MDB.java` → `web/websocket/MarketSummaryWebSocket.java` |
| **Servlet UI** | `web/servlet/TradeAppServlet.java` + `TradeServletAction.java` |
| **JSF UI** | `web/jsf/TradeAppJSF.java` and sibling backing beans |
| **REST API** | `jaxrs/QuoteResource.java`, `BroadcastResource.java` |
| **JPA Entities** | `entities/` — 5 entities (Account, AccountProfile, Holding, Order, Quote) |
| **Runtime config** | `util/TradeConfig.java`, `liberty/config/server.xml` |
| **Benchmark prims** | `web/prims/` — ~73 Ping servlets |
