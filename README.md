# MoleculeAPI

A modular platform API for building cross-platform tooling, with first-class
support for localization, service discovery, and styled console output.

## Modules

- `molecule-common` — public API surface (console, locale, model, SPI).
- `molecule-internal` — default implementations of the common API.
- `platform-java` / `platform-spigot` — platform adapters.
- `test-app` — runnable examples and integration-style tests.

## Documentation

- [Console API](docs/console.md) — severity helpers, `ConsoleColor`,
  `ConsoleStyle`, `ConsoleTheme` (with presets and a fluent builder),
  `NO_COLOR` / TTY defaults, and a live reference to `demoConsoleUpdates()`.

## Building

```bash
./gradlew build
```

## Testing

```bash
./gradlew :molecule-common:test :molecule-internal:test :test-app:test
```
