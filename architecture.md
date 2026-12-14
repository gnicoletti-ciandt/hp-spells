# Architecture

```mermaid
flowchart LR
    User([User / Browser])

    subgraph FE["potter-frontend (Node.js, :5100)"]
        Server["server.js<br/>static file server"]
        Page["public/index.html + style.css"]
        App["app.js<br/>UI + fetch calls"]
        Logic["spellLogic.js<br/>URL building / helpers"]
        Page --> App --> Logic
    end

    subgraph BE["potter-consumer-service (Spring Boot 3, Java 17, :4100)"]
        direction TB
        Web["WebConfig<br/>(CORS)"]
        Ctrl["SpellController<br/>GET /api/spell?name=<br/>GET /api/spells<br/>POST /api/spell/perform"]
        EH["ApiExceptionHandler<br/>→ ErrorDto"]
        Svc["SpellService"]
        Sel["SpellSelector"]
        Map["SpellDtoMapper<br/>→ SpellDto"]
        Client["PotterApiClient<br/>→ SpellResponse"]
        Perf["SpellPerformerClient<br/>(mocked, always SUCCESS)"]
        Health["Actuator /health"]

        Web -.-> Ctrl
        Ctrl --> Svc
        Svc --> Sel
        Svc --> Map
        Svc --> Client
        Svc --> Perf
        Ctrl -.errors.-> EH
        Svc -.Invalid/NotFound.-> EH
        Client -.PotterApiException.-> EH
    end

    Ext[("potterapi<br/>potterapi-fedeperin.vercel.app")]

    User -->|"GET / (HTML, JS, CSS)"| Server
    Server --> Page
    App -->|"HTTP JSON<br/>apiBase default :4100"| Ctrl
    Perf -.->|"future HTTPS call (not existing yet)"| Perf3[("Perform-spell service<br/>third party, mocked")]
    Client -->|"HTTPS<br/>POTTER_API_BASE_URL"| Ext
```
