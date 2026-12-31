# Quarkus OpenFeature demo

A small checkout API that uses feature flags through the OpenFeature SDK, backed by [flagd](https://flagd.dev/).

| Component | Version |
|---|---|
| Quarkus | 4.0.2.1 |
| quarkus-openfeature | 2.0.0 |
| flagd | 0.20.0 |
| Java | 25 |

Read [ARTICLE.md](ARTICLE.md) for a full walkthrough.

## Flags

| Flag | Type | What it shows |
|---|---|---|
| `free-shipping` | boolean | On/off switch |
| `discount-percent` | integer | Targeting: gold customers get 10% |
| `checkout-flow` | string | Gradual rollout to 20% of customers |

They are defined in [flags.json](src/main/resources/flags.json) and read only in
[CheckoutFlags.java](src/main/java/com/example/checkout/flag/CheckoutFlags.java).

## Run

Dev mode needs Docker running. flagd starts automatically.

```shell
./mvnw quarkus:dev
curl "http://localhost:8080/checkout/alice?plan=gold&subtotal=100"
```

The Dev UI is at <http://localhost:8080/q/dev-ui>.

## Test

Tests do not need Docker.

```shell
./mvnw test
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.
