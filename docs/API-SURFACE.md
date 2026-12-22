# TubeArchivist API surface and MCP tool design

Source of truth: the target instance's OpenAPI schema, committed verbatim at
[docs/tubearchivist-openapi.yaml](tubearchivist-openapi.yaml) (**v0.6.2-unstable**,
**61 paths / 96 operations**). No need to call the instance's `/api/docs/` or
`/api/schema/` (both require the API token anyway). Refresh this file when
TubeArchivist is upgraded; API shapes change between releases (for example
channel videos moved to `GET /api/video/?channel=...`).

Instance schema details worth knowing for tool work:

- `GET /api/video/{video_id}/` now includes `chapters` in video metadata, so
  `ta_get_video` exposes them without a separate tool.
- `DELETE /api/video/` is a new bulk-delete endpoint (`ignore` query param,
  default false). `DELETE /api/video/{video_id}/` also gained `ignore`.
- `GET /api/video/{video_id}/storyboard/` and
  `GET /api/video/{video_id}/storyboard.vtt` are new (media/UI, see Tier D).
- `DownloadQueueItemUpdateStatusEnum` and `AddDownloadItemStatusEnum` in this
  schema no longer contain `ignore-force`; check the schema before coding
  download tools.

## Current status

36 tools implemented, covering 44 of the 96 endpoints: the full Tier A read
surface (18 read-only tools) and the full Tier B write surface (18 mutating
tools). Archive-deleting tools (`ta_delete_video`, `ta_delete_channel`,
`ta_delete_playlist`) enforce MCP elicitation confirmation; other destructive-
hinted writes rely on client-side approval.

## Recommendation: do NOT map 1:1

Expose a curated, task-oriented toolset (18 read tools and 18 write tools,
plus optional admin tools), not 96 tools.

Reasons:

1. **Tool selection degrades.** 96 tools with overlapping names and huge JSON
   schemas make it hard for a model to pick the right call, and consume context
   before any work starts.
2. **Many endpoints are not useful agent operations.** UI plumbing (`nav`,
   `aggs`), binary media, login/logout and raw config are not what an agent
   should call directly.
3. **Some endpoints leak secrets or cause catastrophic changes.**
   `GET /api/appsettings/token/` returns the API token. Backup restore,
   snapshot restore, bulk queue deletion and config updates are admin actions.
   A blind "one tool per endpoint" mapping (or a generic GET proxy) would hand
   those to a model.
4. **Agent workflows combine calls.** "Find this video and mark it watched"
   should be one or two intent-level tools, not a chain of raw API mirrors.
   One tool can also absorb a small family of endpoints (`ta_get_stats` with a
   `metric` argument instead of 7 tools).
5. **A tool can do more than one endpoint.** `ta_system_status` already calls
   both `/api/health/` and `/api/ping/`.

Where 1:1 mapping is still right: each tool wraps exactly one endpoint when
the semantics are already task-shaped (for example `ta_get_video`).

## Tool tiers

### Tier A - read-only tools (default)

Annotation preset: `readOnlyHint=true`, `destructiveHint=false`,
`idempotentHint=true`, `openWorldHint=false`.

Implemented read-only tools:

| Tool | Endpoint(s) |
| --- | --- |
| `ta_system_status` | `GET /api/health/`, `GET /api/ping/` |
| `ta_search` | `GET /api/search/?query=...` |
| `ta_get_video` | `GET /api/video/{video_id}/` |
| `ta_list_downloads` | `GET /api/download/` |
| `ta_get_download` | `GET /api/download/{video_id}/` |
| `ta_list_videos` | `GET /api/video/` |
| `ta_get_video_comments` | `GET /api/video/{video_id}/comment/` |
| `ta_get_video_similar` | `GET /api/video/{video_id}/similar/` |
| `ta_list_channels` | `GET /api/channel/` |
| `ta_get_channel` | `GET /api/channel/{channel_id}/` |
| `ta_find_channel` | `GET /api/channel/search/` |
| `ta_list_playlists` | `GET /api/playlist/` |
| `ta_get_playlist` | `GET /api/playlist/{playlist_id}/` |
| `ta_list_tasks` | `GET /api/task/by-name/` |
| `ta_get_task` | `GET /api/task/by-name/{task_name}/` |
| `ta_get_schedule` | `GET /api/task/schedule/`, `GET /api/task/schedule/{task_name}/` |
| `ta_get_stats` | `GET /api/stats/{channel,video,playlist,download,downloadhist,watch,biggestchannels}/` |
| `ta_list_notifications` | `GET /api/notification/` |

The Tier A read surface is complete. Remaining work is Tier B writes, Tier C
admin tools, and optional Tier D MCP resources. Note that `ta_list_tasks`,
`ta_get_task` and `ta_get_schedule` call TubeArchivist endpoints that require
an admin API token.

### Tier B - mutating tools (explicitly annotated)

Annotation preset: `readOnlyHint=false`, `openWorldHint=false`. Set
`destructiveHint=true` for deletes/destructive operations and
`idempotentHint` only when repeating the call is actually safe. These can be
enabled by default in a later phase, but the tool descriptions must say what
changes; destructive tools should be confirmed by the user in the client.

Implemented mutating tools:

| Tool | Endpoint(s) |
| --- | --- |
| `ta_add_downloads` | `POST /api/download/` (`autostart` defaults true, `flat`, `force`) |
| `ta_update_download_item` | `POST /api/download/{video_id}/` |
| `ta_delete_download_item` | `DELETE /api/download/{video_id}/` |
| `ta_delete_video` | `DELETE /api/video/{video_id}/` (`ignore` optional; refuses without user confirmation via MCP elicitation) |
| `ta_delete_channel` | `DELETE /api/channel/{channel_id}/` (deletes channel and all videos; refuses without user confirmation via MCP elicitation; admin token) |
| `ta_delete_playlist` | `DELETE /api/playlist/{playlist_id}/` (`deleteVideos` default false; refuses without user confirmation via MCP elicitation; admin token) |
| `ta_subscribe_channels` | `POST /api/channel/` (bulk subscribe/unsubscribe; admin token) |
| `ta_update_channel` | `POST /api/channel/{channel_id}/` (subscription/overwrites; admin token) |
| `ta_subscribe_playlists` | `POST /api/playlist/` (bulk subscribe; admin token) |
| `ta_update_playlist` | `POST /api/playlist/{playlist_id}/` (subscription/sort order; admin token) |
| `ta_create_custom_playlist` | `POST /api/playlist/custom/` (admin token) |
| `ta_modify_custom_playlist` | `POST /api/playlist/custom/{playlist_id}/` (admin token) |
| `ta_set_watched` | `POST /api/watched/` |
| `ta_refresh` | `POST /api/refresh/` (admin token) |
| `ta_run_task` | `POST /api/task/by-name/{task_name}/` (admin token) |
| `ta_control_task` | `POST /api/task/by-id/{task_id}/` (admin token) |
| `ta_upsert_schedule` | `POST /api/task/schedule/{task_name}/` (admin token) |
| `ta_delete_schedule` | `DELETE /api/task/schedule/{task_name}/` (admin token) |

The planned Tier B write surface is complete.

`ta_add_downloads` is asynchronous. A successful call only confirms that the
extraction/queue task started (`taskId`), not that the video was downloaded or
is already visible in the queue. Downloads can take a long time even with
`autostart=true`; clients should report the task ID instead of polling for
download completion.

Deliberately left out of Tier B for now:

- `PATCH /api/download/` and `DELETE /api/download/` (bulk queue edit/delete).
  Easy to wipe many queued items by accident with a broad filter. Add later
  only with a mandatory narrow filter and a preview/count step.
- `DELETE /api/video/` (bulk video delete). Same risk as bulk queue delete;
  defer until a mandatory narrow filter and preview/count step exist. The
  single-video tool `ta_delete_video` exposes the schema's `ignore` argument
  explicitly (default false) and refuses to run without live user confirmation
  through MCP elicitation.
- `POST/DELETE /api/video/{video_id}/progress/`. Player-resume state, little
  value for an agent.
- `GET /api/download/aggs/`, `GET /api/channel/{id}/aggs/`,
  `GET /api/channel/{id}/nav/`, `GET /api/video/{id}/nav/`,
  `GET /api/refresh/` (status polling). UI plumbing; skip.
- `GET/POST /api/user/me/`, `GET /api/user/account/`. UI preferences/account
  data; auth is handled by the configured token.

### Tier C - admin/config (off by default, later behind a config flag)

Suggested flag: `tubearchivist.tools.admin-enabled=false`. Even when enabled,
never expose credential/token endpoints.

- `GET/POST /api/appsettings/config/` (config read/update)
- `GET/POST/DELETE /api/appsettings/backup/` and
  `/api/appsettings/backup/{filename}/` (backup and **restore**)
- `GET/POST /api/appsettings/snapshot/` and
  `/api/appsettings/snapshot/{snapshot_id}/` (snapshot and **restore**)
- `POST /api/appsettings/rescan-filesystem/`
- `POST /api/appsettings/manual-import/`
- `POST /api/appsettings/membership/sync/`
- `GET/POST/DELETE /api/task/notification/`,
  `POST /api/task/notification/test/` (webhook configuration)

### Tier D - never expose as tools

- `GET/DELETE /api/appsettings/token/` - returns/rotates the API token.
- `GET/POST/DELETE /api/appsettings/membership/token/`,
  `GET /api/appsettings/membership/profile/` - secrets/account data.
- `GET/POST/PUT/DELETE /api/appsettings/cookie/` - browser cookie credentials.
- `POST /api/user/login/`, `POST /api/user/logout/` - the server already
  authenticates with the configured token; tools must not accept passwords.
- `GET /media/stream/...`, `GET /media/subtitle/...`,
  `GET /media/thumb/...`, `GET /api/video/{video_id}/storyboard/`,
  `GET /api/video/{video_id}/storyboard.vtt` - binary/large media responses
  are poor tool output. Thumbnails, subtitles and storyboard VTT could become
  MCP resources later; video streams never.

## Avoid a generic "call any API" tool

A `ta_api_get(path, params)` escape hatch sounds convenient, but a plain read
proxy would expose `GET /api/appsettings/token/` and other secret/admin GETs.
If an escape hatch is added later, hard-allowlist path prefixes (content
endpoints only: `/api/video/`, `/api/channel/`, `/api/playlist/`,
`/api/search/`, `/api/download/`, `/api/task/`, `/api/stats/`, `/api/refresh/`)
and deny everything under `/api/appsettings/` and `/api/user/`. Prefer adding a
named tool over an unrestricted proxy.

## Response shaping

Implemented as two typed layers:

- `api` package: TubeArchivist API DTOs matching the OpenAPI schema, including
  nested types (`ApiVideo`, `ApiChannel`, `ApiPlayer`, `ApiStats`, `ApiChapter`,
  `ApiDownloadItem`, `ApiPagination`, ...). `TubeArchivistClient` deserializes
  responses into these DTOs and serializes request bodies from request DTOs
  (`ApiAddDownloadRequest`, `ApiDownloadUpdateRequest`). JSON field names are
  mapped with `@JsonProperty`; unknown fields are ignored.
- `model` package: MCP-facing response records (camelCase JSON). Each maps from
  its API DTO with a static `from(...)` method. There is no `JsonNode` mapping
  layer.

- `ta_search` returns `SearchResponse`, grouping compact `VideoSummary`,
  `ChannelSummary`, `PlaylistSummary` and `SubtitleHit` lists.
- `ta_get_video` returns `VideoDetail` (curated detail, not the full raw
  document; streams/subtitles remain available via dedicated endpoints later).
- Download tools return `AsyncTaskResult`, `DownloadQueueItem`,
  `DownloadListResponse` with `Pagination`, `DownloadUpdateResult` and
  `DeleteDownloadResult`.
- Delete video returns `DeleteVideoResult`, and `ta_system_status` returns
  `SystemStatusResponse`.

TubeArchivist list responses contain full metadata objects and can be large.
Keep list/search projections compact and default to small pages. Keep
pagination arguments in the tool schema so the model can ask for more.

## Suggested order of work

1. Implement the remaining Tier A read tools and their tests.
2. Add Tier B writes with strict argument validation and annotations; test
   request bodies against a real instance.
3. Re-check shapes against [docs/tubearchivist-openapi.yaml](tubearchivist-openapi.yaml)
   after every TubeArchivist upgrade and update this mapping.
4. Optionally add Tier C behind the admin flag.
