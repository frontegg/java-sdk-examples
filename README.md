# java-sdk-examples

## Requirements

- Java 17 or later
- Maven 3.6.3 or later

The Spring example uses Spring Boot 3.5 and Frontegg Java SDK 0.0.28.

## Run the Spring example

1. Set `frontegg.clientId` and `frontegg.apiKey` in `spring-examples/src/main/resources/application.yml`, or use the `FRONTEGG_CLIENTID` and `FRONTEGG_APIKEY` environment variables.
2. Start the application:

```bash
mvn -pl spring-examples spring-boot:run
```

The application authenticates with Frontegg when it starts, so it needs valid credentials.

## CORS

The Spring example sends CORS headers, including `Access-Control-Allow-Credentials`, only to the browser origins listed in `cors.allowed-origins` (`spring-examples/src/main/resources/application.yml`). The default is `http://localhost:3000`.

Set it to the origins of your frontend, separated by commas. You can also use the `CORS_ALLOWED_ORIGINS` environment variable:

```yaml
cors:
  allowed-origins: "https://app.example.com,http://localhost:3000"
```

Requests from other origins get no CORS headers, so browsers block them. The application does not start if the list contains `*` or `null`.
