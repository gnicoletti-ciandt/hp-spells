# Harry Potter App

A spell lookup app built on the public [potterapi](https://github.com/fedeperin/potterapi)
(`https://potterapi-fedeperin.vercel.app`).

| Module | Tech | Port | Purpose |
|---|---|---|---|
| [potter-consumer-service](./potter-consumer-service) | Java 17, Spring Boot 3, Maven (controller → service → client) | 4100 | Wraps potterapi and exposes a simplified spell endpoint |
| [potter-frontend](./potter-frontend) | Node.js (no dependencies) | 5100 | Static page that displays a spell |

## Prerequisites

- JDK 17+
- Maven 3.x
- Node.js 18+ (uses the built-in test runner)
- Internet access (the backend calls potterapi)

## Install and run

### Backend

```bash
cd potter-consumer-service
mvn -s settings-local.xml clean package      # compiles, runs unit tests, builds target/potter-consumer-service.jar
java -jar target/potter-consumer-service.jar
```

Environment variables:

| Variable | Default | Description |
|---|---|---|
| `PORT` | `4100` | Port the service listens on |
| `POTTER_API_BASE_URL` | `http://localhost:4200` | Upstream API base URL |

### Local Potter API stub

The backend uses the local stub by default. Start it in a separate terminal:

```bash
cd potter-stub-server
npm start
```

The stub listens on `http://localhost:4200` and implements the Potter API routes used by the backend:

- `GET /en/spells`
- `GET /en/spells?search=<name>`

The port can be changed with `PORT`, for example:

```bash
cd potter-stub-server
PORT=4300 npm start
POTTER_API_BASE_URL=http://localhost:4300 java -jar target/potter-consumer-service.jar
```

To keep using a real third-party Potter API instead of the stub, set the environment variable explicitly:

```bash
POTTER_API_BASE_URL=https://potterapi-fedeperin.vercel.app java -jar target/potter-consumer-service.jar
```

### Frontend

No install step is needed (there are no npm dependencies).

```bash
cd potter-frontend
npm start        # http://localhost:5100
```

`PORT` overrides the port. The backend URL can be overridden per page load with
`http://localhost:5100/?apiBase=http://localhost:9999`. It defaults to `http://localhost:4100`.

Open http://localhost:5100 once both are running.

### Unit tests

```bash
cd potter-consumer-service && mvn -s settings-local.xml test
cd potter-frontend && npm test
```

## API

`GET /api/spell?name=<spell name>`

| Status | Body |
|---|---|
| 200 | `{"name":"Expelliarmus","description":"Disarming Charm","forbidden":false,"warning":null}` |
| 400 | `{"error":"missing required query parameter 'name'"}` |
| 404 | `{"error":"no spell found for name 'xyz'"}` |
| 405 | `{"error":"method not allowed"}` (any method other than GET) |
| 502 | `{"error":"upstream potterapi error: ..."}` |

`GET /api/spells`

| Status | Body |
|---|---|
| 200 | `[{"name":"Accio","description":"Summoning Charm","forbidden":false,"warning":null}, ...]` (sorted A-Z) |
| 405 | `{"error":"method not allowed"}` |
| 502 | `{"error":"upstream potterapi error: ..."}` |

`POST /api/spell/perform` (`Content-Type: application/json`)

Request: `{"name":"Expelliarmus","description":"Disarming Charm"}`. The backend forwards it to the
third-party "perform spell" service, which does not exist yet: the client is mocked and always succeeds.

| Status | Body |
|---|---|
| 200 | `{"status":"SUCCESS","message":"Spell 'Expelliarmus' performed successfully"}` |
| 400 | `{"error":"missing required field 'name'"}` or `{"error":"request body must be valid JSON"}` |
| 403 | `{"error":"THIS IS A FORBIDDEN CURSE. YOU CANNOT PERFORM IT"}` (Avada Kedavra, Crucio, Imperio) |
| 405 | `{"error":"method not allowed"}` |

`GET /health` returns `{"status":"UP"}`. CORS is open (`Access-Control-Allow-Origin: *`).

## Acceptance criteria

### Spell list

- When I open the page, I see the spell "Expelliarmus" and its description without doing anything.
- I see a list called "Valid spells" on the left side, sorted from A to Z.
- Each spell appears only once in the list, no matter how it is capitalized.
- When I hover over a spell in the list, I see its description.
- If the list cannot be loaded, I see the message "Could not load the spell list."
  and I can still search for spells by typing.

### Selecting a spell

- When I click a spell in the list, its name appears in the search box.
- The spell's name and description are shown right away.
- The spell I am reading about is highlighted in the list.

### Searching for a spell

- When I type a spell name and submit, I see that spell's name (with a ✨ before it) and its description.
- Capital letters and extra spaces around my words do not matter ("  lumos " finds "Lumos").
- If several spells match what I typed, I get the one that matches exactly.
  Typing "Lumos" shows "Lumos", even though "Lumos Maxima" also exists.
- If nothing matches exactly, I get the first similar spell. Typing "Lum" shows the first spell starting that way.
- Only one spell is ever shown at a time.
- While a new search is running, the previous result and any previous error disappear.

### Performing a spell

- Once a spell is shown (chosen from the list or searched), I see a "Perform Spell" button.
- When there is no spell shown, the button is not available.
- When I click the button, the spell's name and description are sent to the spell service.
- If the spell is performed, I see a confirmation message such as "Spell 'Lumos' performed successfully".
- If the spell service cannot be reached, I see "Could not reach the spell service. Please try again."
- Choosing or searching for another spell hides the previous confirmation.
- If the spell is one of the unforgivable curses (Avada Kedavra, Crucio, Imperio, in any capitalization),
  the button is disabled and I see, in red, "THIS IS A FORBIDDEN CURSE. YOU CANNOT PERFORM IT".
- The backend decides which spells are forbidden; the screen only shows what the backend says.
- For now the service that performs spells is simulated and always answers with success.

### Error handling

- If I submit an empty search, I am told that a spell name is required.
- If the spell does not exist, I am told that no spell was found for what I typed (for example "xyz").
- If the spell information source is down, slow or sends something unreadable,
  I am told there was a problem getting spells from it.
- If the app cannot reach the spell service at all, I see
  "Could not reach the spell service. Please try again."
- In every case I see no spell, only the message.

### Spell information

- Every spell has a name and a description, with no stray spaces around them.
- A spell with a missing description is shown with an empty description, never as an error.
- Spells without a name never appear in the list.
- Nothing can be changed by users: the app only lets people read spells and ask to perform them.
- Spell information is provided in English only.

## Scope and challenge

This app currently has unit tests only. It is used as an interview challenge: the
challenger is expected to implement the missing test layers for the acceptance criteria above.

1. **End-to-end tests:** drive the real frontend in a browser against the backend, covering the frontend scenarios.
2. **Integration tests:** exercise the backend HTTP API (and the frontend server) with potterapi stubbed, covering the backend scenarios, including upstream failures.
3. **Contract tests:** verify the contract between the frontend and the backend (`/api/spell`, `/api/spells`), and between the backend and potterapi.
