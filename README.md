# Songs App Backend

REST API for a personal church songs collection and tracker built with **Spring Boot 4**, **Spring AI (Google Gemini)**, **Pinecone**, and **MySQL**. It manages the song catalog, tracks when songs were last sung, logs changes, and provides AI-powered semantic search, natural-language commands, and bulk song parsing.

## Tech Stack

- **Runtime & Framework:** Java 21, Spring Boot 4.1.1 (Web MVC, Data JPA, Validation)
- **Database:** MySQL / TiDB Cloud (`mysql-connector-j`)
- **AI & Embeddings:** Spring AI 2.0.0 with Google Gemini (`gemini-2.5-flash` chat, `gemini-embedding-001` embeddings)
- **Vector Store:** Pinecone (`spring-ai-starter-vector-store-pinecone`)
- **Utilities:** OpenCSV, Lombok, Maven Wrapper

## Project Structure

```text
src/main/java/com/songs/
├── config/         # CORS (WebConfig) and chat memory window (AiConfig)
├── controllers/    # REST endpoints (songs, agent, auth, logs, health)
├── dtos/           # Request/response records (OmnibarResponseDTO, ParsedSongDTO, SongLyricDto)
├── exceptions/     # GlobalExceptionHandler & custom exceptions
├── models/         # JPA entities (Song, ActivityLog)
├── repositories/   # Spring Data JPA repositories
├── security/       # API key request filter (ApiKeyFilter)
└── services/       # Core business logic, AI tools, bulk parser, seeder, audit logs
src/main/resources/
├── application.properties
├── songs_metadata.csv
└── song_lyrics.json
```

## Getting Started

### Prerequisites

- **Java 21** (or use Docker)
- **MySQL** (or TiDB Cloud) database
- **Google Gemini API key**
- **Pinecone** index & API key

### Configuration

1. Copy `.env.example` to `.env` in the project root (`application.properties` automatically imports `.env` if present):

   ```bash
   cp .env.example .env
   ```

2. Set the required environment variables in `.env`:

   | Variable | Description | Default |
   | --- | --- | --- |
   | `DB_URL` | JDBC MySQL/TiDB connection URL | `jdbc:mysql://localhost:3306/songbook?useSSL=false&serverTimezone=UTC` |
   | `DB_USERNAME` | Database username | `root` |
   | `DB_PASSWORD` | Database password | — |
   | `GOOGLE_API_KEY` | Google Gemini API key (chat & embeddings) | — |
   | `PINECONE_API_KEY` | Pinecone API key | — |
   | `PINECONE_INDEX_NAME` | Target Pinecone index name | — |
   | `PINECONE_NAMESPACE` | Pinecone namespace | — |
   | `API_SECRET_KEY` | Shared secret used for API key authentication | — |
   | `APP_CORS_ALLOWED_ORIGINS` | Comma-separated allowed CORS origin patterns | `http://localhost:5173` |
   | `VECTOR_STORE_BACKFILL_ON_STARTUP` | Re-embed all MySQL songs to Pinecone on startup | `false` |

### Run Locally

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
.\mvnw.cmd spring-boot:run
```

The API starts on `http://localhost:8080`.

### Run Tests

```bash
./mvnw test
```

### Run with Docker

```bash
docker build -t songs-app-backend .
docker run -p 8080:8080 --env-file .env songs-app-backend
```

The container listens on `${PORT:-8080}`.

## Data Seeding & Vector Sync

- **First run:** When the `songs` table is empty, `DataSeederService` seeds MySQL from `songs_metadata.csv` and `song_lyrics.json`, then uploads embeddings to Pinecone in batches of 25.
- **Ongoing sync:** Creating, semantically updating (`title`, `category`, `language`, `lyrics`, or `songNumber`), bulk-inserting, or deleting a song automatically updates Pinecone.
- **Manual backfill:** Set `VECTOR_STORE_BACKFILL_ON_STARTUP=true` for one startup to re-embed all existing MySQL songs into Pinecone, then set it back to `false`.

## Features

- **Song Catalog Management:** Create, read, update, delete, and bulk-insert songs with automatic language-prefixed song numbering (`E` → `F`, `H` → `H`, `T` → `T`, `O` → `O`).
- **AI Omnibar Assistant:** Conversational Gemini assistant with a 10-message sliding memory window and tool calling to:
  - Search songs semantically by theme, topic, or lyric meaning via Pinecone.
  - Update `dateLastSung` using natural-language dates (e.g., `"today"` or `"last Sunday"`).
  - Revert the most recent `dateLastSung` update for specified or recently modified songs.
- **AI Bulk Song Parsing:** Extracts structured song metadata and formatted lyrics from raw pasted text using Gemini.
- **Activity Audit Logs:** Tracks song creation, updates, deletions, and bulk imports with paginated retrieval.
- **API Key Protection:** Secures API routes via `ApiKeyFilter` against `API_SECRET_KEY` (while leaving health checks and CORS preflight requests open).
