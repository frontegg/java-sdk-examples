# java-sdk-examples

## CORS

The Spring example sends CORS headers, including `Access-Control-Allow-Credentials`, only to the browser origins listed in `cors.allowed-origins` (`spring-examples/src/main/resources/application.yml`). The default is `http://localhost:3000`.

Set it to the origins of your frontend, separated by commas. You can also use the `CORS_ALLOWED_ORIGINS` environment variable:

```yaml
cors:
  allowed-origins: "https://app.example.com,http://localhost:3000"
```

Requests from other origins get no CORS headers, so browsers block them. The application does not start if the list contains `*` or `null`.
