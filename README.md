# poja-health-checker

Monitors POJA's own services and reports their status to Instatus.

## Local development

```sh
./gradlew test          # unit and integration tests, then jacoco
./format.sh             # google-java-format. Run it before pushing, CI checks it.
```

Tests need no AWS credentials. `FacadeIT` boots the Spring context on a random port
and stubs the AWS facing beans.

## Architecture

```
Function URL ──> FrontalFunction (zip, java21, arm64)
                      │  publishes
                      ▼
                 EventBridge ──> SQS ──> WorkerFunction1/2 (container image,
                                         x86_64, Chromium on board)
```

The frontal only publishes events, so it stays a zip on arm64. The workers need
Chromium and its system libraries, which do not fit Lambda's 250 MB unzipped quota,
so they are packaged from `mcr.microsoft.com/playwright/java`.

