# Implementation Plan: Option B (Adapting Java Models to SportAPI.ai Native Structure)

Adapt `ApiFootballModels.java`, `FixtureMapper.java`, and GitHub Actions workflow (`update-fixtures.yml`) to natively parse SportAPI.ai responses (`success`, `date`, `data`, `home_team`, `away_team`, `home_score`, `away_score`, `league_name`, `status`, etc.).

## User Review Required

> [!IMPORTANT]
> We will update `ApiFootballModels.java` and `FixtureMapper.java` to map SportAPI.ai's native fields directly, and update `.github/workflows/update-fixtures.yml` to use official endpoints (`/api/fixtures/date/{date}` and `/api/fixtures/live`).

## Proposed Changes

### GitHub Actions Workflow

#### [MODIFY] [.github/workflows/update-fixtures.yml](file:///D:/live%20score/.github/workflows/update-fixtures.yml)
- Update endpoints to official SportAPI.ai documentation paths:
  - Today: `/api/fixtures/date/$TODAY`
  - Tomorrow: `/api/fixtures/date/$TOMORROW`
  - Live: `/api/fixtures/live`

### Android Models & Mapper

#### [MODIFY] [ApiFootballModels.java](file:///D:/live%20score/app/src/main/java/com/livescore/app/api/ApiFootballModels.java)
- Update models to match SportAPI.ai response:
  - `SportApiResponse`: `success`, `date`, `data` (list of `SportApiFixture`).
  - `SportApiFixture`: `id`, `league_name`, `home_team`, `away_team`, `home_score`, `away_score`, `status`, `time`, etc.

#### [MODIFY] [FixtureMapper.java](file:///D:/live%20score/app/src/main/java/com/livescore/app/mapping/FixtureMapper.java)
- Update mapping logic to convert `SportApiFixture` into `FixtureEntity`, `TeamEntity`, `LeagueEntity`, and `EventEntity`.

## Verification Plan

### Automated Tests
- Gradle build (`app:assembleDebug`).

### Manual Verification
- Run workflow on GitHub, download JSONs, and test app displaying fixtures successfully.
