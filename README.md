# Borobudur

Borobudur is a Java wrapper around [gojek/ziggurat](https://github.com/gojek/ziggurat) that lets you wire Kafka event processing with plain Java functions.

The main idea: define your business handlers (`start`, `stop`, and `event handler`) in Java, and let Borobudur bridge them into the Ziggurat runtime.

## Why Borobudur

- Reduce Kafka/Ziggurat setup code in Java services.
- Keep business logic in one place (`HandlerFn`).
- Reuse Ziggurat runtime and config model (`config.edn`).

## Architecture

`Borobudur.Run(startFn, stopFn, handlerFn)` builds the argument map expected by Ziggurat and starts the stream application.

Borobudur (Java layer):

1. Accepts Java function implementations (`StartFn`, `StopFn`, `HandlerFn`).
2. Builds Ziggurat argument maps (`:start-fn`, `:stop-fn`, `:stream-routes`).

Ziggurat (upstream runtime):

1. Loads Clojure namespaces (`mount.core`, `ziggurat.init`, `ziggurat.config`).
2. Starts config via Mount.
3. Runs stream processing through `ziggurat.init/main`.

## Project Layout

- `src/main/java/com/husnulhamidiah/borobudur/Borobudur.java` - main entry point.
- `src/main/java/com/husnulhamidiah/borobudur/handler/` - Java function abstractions:
    - `StartFn`
    - `StopFn`
    - `HandlerFn`
- `src/main/java/com/husnulhamidiah/borobudur/contract/Constant.java` - status keywords and route keys.
- `src/main/resources/config.edn` - Kafka/Ziggurat runtime configuration.
- `src/main/java/com/husnulhamidiah/Main.java` - usage example.

## Prerequisites

- Java 17+ (recommended for modern Gradle/Kafka Streams usage).
- Gradle wrapper (`./gradlew`) is included.
- A reachable Kafka broker matching `config.edn` (default in this repo uses `127.0.0.1:6668`).

## Build and Test

```bash
./gradlew clean build
./gradlew test
```

## Publish to Maven (GitHub Actions)

This repo includes a workflow at `.github/workflows/publish-maven.yml`.

- Trigger automatically by pushing a tag like `v1.0.0`.
- Or run manually from the GitHub Actions tab (`workflow_dispatch`).

Set repository secrets before publishing:

- `MAVEN_REPOSITORY_URL` (single URL), or use both `MAVEN_RELEASE_URL` and `MAVEN_SNAPSHOT_URL`.
- `MAVEN_USERNAME`
- `MAVEN_PASSWORD`

The workflow runs:

```bash
./gradlew clean test publish
```

## Run Kafka Locally (Optional)

This repository includes a local Kafka setup:

```bash
docker compose up -d
```

This starts:

- `borodubur-kafka` broker
- `kafka-init` topic bootstrap (`order-events` and `order-events-dlq`)

## Usage Example (from `Main.java`)

```java
import clojure.lang.IFn;
import io.github.husnulhamidiah.borobudur.Borobudur;
import io.github.husnulhamidiah.borobudur.contract.Constant;
import io.github.husnulhamidiah.borobudur.handler.HandlerFn;
import io.github.husnulhamidiah.borobudur.handler.StartFn;
import io.github.husnulhamidiah.borobudur.handler.StopFn;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger log = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        IFn startFn = new StartFn() {
            @Override
            public Object invoke() {
                log.info("Starting borobudur");
                return null;
            }
        };

        IFn stopFn = new StopFn() {
            @Override
            public Object invoke() {
                log.info("Stopping borobudur");
                return null;
            }
        };

        IFn handlerFn = new HandlerFn() {
            @Override
            public Object invoke(Object payload) {
                log.info("Processing payload {}", payload);
                return Constant.SUCCESS;
            }
        };

        Borobudur.Run(startFn, stopFn, handlerFn);
    }
}
```

## Handler Return Values

`handlerFn` should return one of the keywords from `Constant`:

- `Constant.SUCCESS` (`:success`) - event processed successfully.
- `Constant.SKIP` (`:skip`) - event intentionally skipped.
- `Constant.RETRY` (`:retry`) - event should be retried.

## Configuration (`config.edn`)

Borobudur relies on Ziggurat configuration from `src/main/resources/config.edn`.

Key sections in the sample config:

- `:ziggurat/:app-name` - application name.
- `:ziggurat/:env` - environment tuple.
- `:ziggurat/:stream-router/:default` - stream route and Kafka stream settings.
- `:origin-topic` / `:dlq-topic` - input and dead-letter topics.
- `:bootstrap-servers` - Kafka bootstrap server(s).
- `:producer` - producer behavior for downstream publishing.
- `:retry`, `:prometheus`, `:statsd` - optional operational features.
- `:ssl` - SSL/SASL-related settings.

Update this file to match your Kafka environment before running in production.

## Publish a Test Event (Optional)

Use the helper script:

```bash
./scripts/publish-order-event.sh
```

Or pass a custom payload:

```bash
./scripts/publish-order-event.sh '{"orderId":"o-123","eventType":"ORDER_CREATED"}'
```

## Notes

- This repo currently demonstrates a single `:default` route mapping to one `handler-fn`.
- The payload type delivered to `HandlerFn` is provided by the underlying Ziggurat pipeline.
- If you need additional routes or advanced routing, extend `Borobudur.Run(...)` map construction accordingly.

## License

This project is licensed under the MIT License - see the `LICENSE.md` file for details.

