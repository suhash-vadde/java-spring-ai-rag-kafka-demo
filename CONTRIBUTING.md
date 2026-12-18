# Contributing

Thanks for your interest in this portfolio demo.

## Ground rules

- **Ethical use only.** Analyze only systems you own or are authorized to assess. Do not use this project against third-party systems without permission.
- Never commit secrets, API keys, or real customer/production data. Use the synthetic samples in `samples/`.
- Keep claims honest: this is a demo, not a production system.

## Development

Requirements: Java 21 and Maven 3.9+ (or Docker).

```bash
mvn test
mvn spring-boot:run
```

## Pull requests

1. Fork and create a feature branch.
2. Add or update tests for analyzer/report changes.
3. Make sure `mvn test` passes.
4. Describe the change and any sample input used.
