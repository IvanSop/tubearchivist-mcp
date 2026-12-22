# tubearchivist-mcp

MCP server that exposes a curated TubeArchivist toolset to LLM clients.

- Java 25 (Gradle toolchain)
- Gradle 9.9.4 (wrapper included)
- Spring Boot 4.2.1
- Spring AI 2.1.1 (MCP server, WebMVC, streamable HTTP)

## Status

36 tools are implemented (18 read-only, 18 mutating) (MCP endpoint -> tool ->
TubeArchivist REST API):

| Tool | Endpoint(s) | Purpose |
| --- | --- | --- |
| `ta_system_status` | `GET /api/health/`, `GET /api/ping/` | Connectivity and token diagnostics |
| `ta_search` | `GET /api/search/?query=...` | Search videos, channels, playlists |
| `ta_get_video` | `GET /api/video/{video_id}/` | Video metadata |
| `ta_list_videos` | `GET /api/video/` | List videos with filters and pagination |
| `ta_get_video_comments` | `GET /api/video/{video_id}/comment/` | Comments with reply threads |
| `ta_get_video_similar` | `GET /api/video/{video_id}/similar/` | Up to 6 similar videos |
| `ta_list_channels` | `GET /api/channel/` | List channels |
| `ta_get_channel` | `GET /api/channel/{channel_id}/` | Channel detail |
| `ta_find_channel` | `GET /api/channel/search/` | Resolve channel URL/ID to a local record |
| `ta_list_playlists` | `GET /api/playlist/` | List playlists |
| `ta_get_playlist` | `GET /api/playlist/{playlist_id}/` | Playlist with entries |
| `ta_list_tasks` | `GET /api/task/by-name/` | Stored task results (admin token) |
| `ta_get_task` | `GET /api/task/by-name/{task_name}/` | Task history by name (admin token) |
| `ta_get_schedule` | `GET /api/task/schedule/`, `GET /api/task/schedule/{task_name}/` | Schedules (admin token) |
| `ta_get_stats` | `GET /api/stats/{metric}/` | Archive statistics by metric |
| `ta_list_notifications` | `GET /api/notification/` | Current in-app notifications |
| `ta_delete_video` | `DELETE /api/video/{video_id}/` | Permanently delete a video; requires user confirmation |
| `ta_delete_channel` | `DELETE /api/channel/{channel_id}/` | Delete channel and all its videos; requires confirmation (admin token) |
| `ta_delete_playlist` | `DELETE /api/playlist/{playlist_id}/` | Delete playlist; `deleteVideos=true` also deletes its videos; requires confirmation (admin token) |
| `ta_subscribe_channels` | `POST /api/channel/` | Bulk subscribe/unsubscribe channels (admin token) |
| `ta_update_channel` | `POST /api/channel/{channel_id}/` | Update channel subscription/overwrites (admin token) |
| `ta_subscribe_playlists` | `POST /api/playlist/` | Bulk subscribe playlists (admin token) |
| `ta_update_playlist` | `POST /api/playlist/{playlist_id}/` | Update playlist subscription/sort order (admin token) |
| `ta_create_custom_playlist` | `POST /api/playlist/custom/` | Create a custom playlist (admin token) |
| `ta_modify_custom_playlist` | `POST /api/playlist/custom/{playlist_id}/` | Add/remove/reorder videos in a custom playlist (admin token) |
| `ta_set_watched` | `POST /api/watched/` | Mark video, channel or playlist watched/unwatched |
| `ta_refresh` | `POST /api/refresh/` | Queue reindexing for videos/channels/playlists (admin token) |
| `ta_run_task` | `POST /api/task/by-name/{task_name}/` | Start a background task (admin token) |
| `ta_control_task` | `POST /api/task/by-id/{task_id}/` | Stop/kill a task (admin token) |
| `ta_upsert_schedule` | `POST /api/task/schedule/{task_name}/` | Create/update a task schedule (admin token) |
| `ta_delete_schedule` | `DELETE /api/task/schedule/{task_name}/` | Delete a task schedule (admin token) |
| `ta_add_downloads` | `POST /api/download/` | Queue YouTube videos, optional autostart |
| `ta_list_downloads` | `GET /api/download/` | List the download queue with filters |
| `ta_get_download` | `GET /api/download/{video_id}/` | One download queue item |
| `ta_update_download_item` | `POST /api/download/{video_id}/` | Set queue status: pending, ignore, priority |
| `ta_delete_download_item` | `DELETE /api/download/{video_id}/` | Remove one item from the queue |

Tools that delete archive data enforce confirmation server-side. `ta_delete_video`,
`ta_delete_channel` and `ta_delete_playlist` ask the user through MCP
elicitation (a confirmation form with a `confirm` checkbox) before calling
TubeArchivist. If the MCP client does not support elicitation, the tool refuses
and nothing is deleted. `ta_delete_channel` deletes the channel and all its
videos. `ta_delete_playlist` keeps the videos unless `deleteVideos=true`.
Tool annotations such as `destructiveHint` are only hints and are not relied on
for enforcement. Other destructive-hinted tools (`ta_delete_download_item`,
`ta_delete_schedule`, `ta_run_task`) are not elicitation-gated.

There are two model layers:

- `api`: typed DTOs mirroring the TubeArchivist OpenAPI schema (snake_case JSON
  via `@JsonProperty`, unknown fields ignored). The HTTP client deserializes
  responses and serializes request bodies directly into these types.
- `model`: client-facing MCP responses, serialized as camelCase JSON. Each maps
  from its API DTO with a static `from(...)` method. Search and list tools
  return compact projections instead of full TubeArchivist documents.

## Configure

Set environment variables:

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `MCP_AUTH_TOKEN` | HTTP only | none | Bearer token that HTTP MCP clients must send; not needed for STDIO |
| `TUBEARCHIVIST_URL` | no | `http://localhost:8000` | Base URL of the TubeArchivist instance |
| `TUBEARCHIVIST_TOKEN` | yes | none | API token, sent as `Authorization: Token <token>` |
| `SERVER_PORT` | no | `8080` | HTTP port for the MCP server |

These are two separate secrets:

- `MCP_AUTH_TOKEN` protects this server: every inbound HTTP request must send
  `Authorization: Bearer <MCP_AUTH_TOKEN>`. Requests without it get 401.
- `TUBEARCHIVIST_TOKEN` is the upstream TubeArchivist API token. It stays on
  the server, is never accepted as a tool argument, and never appears in tool
  output or errors. In TubeArchivist, create/read it under Settings -> API
  Token (`GET /api/appsettings/token/`).

Startup fails with a validation error when `TUBEARCHIVIST_TOKEN` is empty, or
when `MCP_AUTH_TOKEN` is empty in HTTP mode. The STDIO profile does not require
`MCP_AUTH_TOKEN` because it does not open a network port.

## Run over streamable HTTP

```bash
export TUBEARCHIVIST_URL=https://tubearchivist.example.com
export TUBEARCHIVIST_TOKEN=...
export MCP_AUTH_TOKEN=...
./gradlew bootRun
```

The MCP endpoint is streamable HTTP at `http://localhost:8080/mcp`.
All requests require the `Authorization: Bearer <MCP_AUTH_TOKEN>` header.

Connect a client, for example Claude Code:

```bash
claude mcp add --transport http tubearchivist http://localhost:8080/mcp \
  --header "Authorization: Bearer $MCP_AUTH_TOKEN"
```

Or in an MCP client config file:

```json
{
  "mcpServers": {
    "tubearchivist": {
      "type": "http",
      "url": "http://localhost:8080/mcp",
      "headers": {
        "Authorization": "Bearer <MCP_AUTH_TOKEN>"
      }
    }
  }
}
```

Build and test:

```bash
./gradlew test
./gradlew build
java -jar build/libs/tubearchivist-mcp-0.0.0-dev.jar
```

## Run over STDIO

Build the jar first, then let the MCP host spawn it with the `stdio` profile.
That profile disables the web server and the banner, and routes logs to stderr,
so stdout carries only MCP JSON-RPC messages. `MCP_AUTH_TOKEN` is not required.

```bash
export TUBEARCHIVIST_URL=https://tubearchivist.example.com
export TUBEARCHIVIST_TOKEN=...
java -jar build/libs/tubearchivist-mcp-0.0.0-dev.jar --spring.profiles.active=stdio
```

MCP client config (use the absolute jar path):

```json
{
  "mcpServers": {
    "tubearchivist": {
      "command": "java",
      "args": [
        "-jar",
        "/absolute/path/to/tubearchivist-mcp/build/libs/tubearchivist-mcp-0.0.0-dev.jar",
        "--spring.profiles.active=stdio"
      ],
      "env": {
        "TUBEARCHIVIST_URL": "https://tubearchivist.example.com",
        "TUBEARCHIVIST_TOKEN": "<TUBEARCHIVIST_TOKEN>"
      }
    }
  }
}
```

Use the packaged jar, not `bootRun`, for STDIO: Gradle writes its own output to
stdout.

## Docker

Build the image (multi-stage, Java 25):

```bash
docker build -t tubearchivist-mcp:latest .
```

### HTTP

```bash
docker run -d --rm --name tubearchivist-mcp \
  -p 8080:8080 \
  -e TUBEARCHIVIST_URL=https://tubearchivist.example.com \
  -e TUBEARCHIVIST_TOKEN=... \
  -e MCP_AUTH_TOKEN=... \
  tubearchivist-mcp:latest
```

Clients connect to `http://localhost:8080/mcp` with
`Authorization: Bearer <MCP_AUTH_TOKEN>`. Inside the container, `localhost` is
the container itself; if TubeArchivist runs on the Docker host, use
`TUBEARCHIVIST_URL=http://host.docker.internal:8000` (Docker Desktop, or the
`extra_hosts` entry already present in `compose.yaml`).

### Compose

```bash
cp .env.example .env
# edit .env with the real tokens
docker compose up --build -d
```

`.env` is ignored by git. `MCP_PORT` in `.env` changes the published host port.

### STDIO via Docker

The same image runs as a STDIO MCP server. `-i` keeps stdin open; do not add
`-t` (a TTY would corrupt the JSON-RPC stream). `MCP_AUTH_TOKEN` is not needed.

```bash
docker run -i --rm \
  -e TUBEARCHIVIST_URL=https://tubearchivist.example.com \
  -e TUBEARCHIVIST_TOKEN=... \
  tubearchivist-mcp:latest --spring.profiles.active=stdio
```

MCP client config:

```json
{
  "mcpServers": {
    "tubearchivist": {
      "command": "docker",
      "args": [
        "run", "-i", "--rm",
        "-e", "TUBEARCHIVIST_URL",
        "-e", "TUBEARCHIVIST_TOKEN",
        "tubearchivist-mcp:latest",
        "--spring.profiles.active=stdio"
      ],
      "env": {
        "TUBEARCHIVIST_URL": "https://tubearchivist.example.com",
        "TUBEARCHIVIST_TOKEN": "<TUBEARCHIVIST_TOKEN>"
      }
    }
  }
}
```

## Versioning and published images

The Gradle project version defaults to `0.0.0-dev`; override it with
`-Pversion=...` (for example `./gradlew bootJar -Pversion=1.2.3`). The Docker
image accepts the same value as build arg `APP_VERSION`, which sets both the
jar version and the `org.opencontainers.image.version` label.

[The Docker workflow](.github/workflows/docker.yml) builds and pushes
multi-platform (`linux/amd64`, `linux/arm64`) images to GitHub Container
Registry when:

- **`main` is pushed**: version `main-<sha7>`; tags
  `ghcr.io/ivansop/tubearchivist-mcp:main`,
  `:main-<sha7>` and `:sha-<sha7>`.
- **A tag `vX.Y.Z` is pushed**: version `X.Y.Z`; tags
  `:X.Y.Z`, `:X.Y` and `:latest`. Pre-release tags such as `v1.2.3-rc1` get
  only the exact pre-release tag and do not move `latest`.

Release example:

```bash
git tag v1.2.3
git push origin v1.2.3
```

## Project layout

```
src/main/java/stream/happyhobo/tubearchivistmcp/
  TubeArchivistMcpApplication.java
  client/TubeArchivistClient.java        HTTP client: auth, timeouts, JSON, errors
  client/TubeArchivistException.java     tool-safe error (no token)
  config/McpAuthProperties.java          inbound MCP bearer token
  config/TubeArchivistProperties.java    env/property binding and validation
  security/McpAuthFilter.java            requires Bearer token on inbound requests
  api/                                   TubeArchivist API DTOs (OpenAPI shapes)
  model/                                 MCP response models returned to clients
                                         (VideoSummary, VideoDetail, SearchResponse,
                                         DownloadQueueItem, Pagination, ...)
  tools/SystemTools.java                 ta_system_status
  tools/SearchTools.java                 ta_search
  tools/VideoTools.java                  ta_list_videos, ta_get_video,
                                         ta_get_video_comments, ta_get_video_similar,
                                         ta_delete_video, ta_set_watched
  tools/ChannelTools.java                ta_list_channels, ta_get_channel, ta_find_channel,
                                         ta_delete_channel, ta_subscribe_channels,
                                         ta_update_channel
  tools/PlaylistTools.java               ta_list_playlists, ta_get_playlist, ta_delete_playlist,
                                         ta_subscribe_playlists, ta_update_playlist,
                                         ta_create_custom_playlist, ta_modify_custom_playlist
  tools/TaskTools.java                   ta_list_tasks, ta_get_task, ta_get_schedule,
                                         ta_refresh, ta_run_task, ta_control_task,
                                         ta_upsert_schedule, ta_delete_schedule
  tools/StatsTools.java                  ta_get_stats
  tools/NotificationTools.java           ta_list_notifications
  tools/DownloadTools.java               ta_add_downloads, ta_list_downloads,
                                         ta_get_download, ta_update_download_item,
                                         ta_delete_download_item
```

Add a tool by creating a `@Component` with `@McpTool` methods, like the
existing classes. Spring AI's annotation scanner registers it automatically.
Use `TubeArchivistClient` for all HTTP calls.

Tool annotations (`readOnlyHint`, `destructiveHint`, `idempotentHint`,
`openWorldHint`) matter: Spring AI defaults `destructiveHint` to `true` and
`openWorldHint` to `true`, so set them explicitly on every tool.
