# Playwright 102 Assignment

This project contains Java + Playwright + JUnit 5 tests that cover the three TestMu AI Selenium Playground scenarios requested in the assignment:

- Simple Form Demo
- Drag & Drop Sliders
- Input Form Submit

## Prerequisites

- Java 17+
- Maven 3.6+
- Playwright browser binaries installed

## Local setup

1. Clone the repository.
2. Install the required Playwright browser binaries:

   ```bash
   mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium firefox"
   ```

3. Set environment variables:

   ```bash
   export LT_USERNAME="your_username"
   export LT_ACCESS_KEY="your_access_key"
   export TESTMU_MESSAGE="Welcome to TestMu AI"
   ```

4. Run the suite:

   ```bash
   mvn test -Dbrowser=chromium
   mvn test -Dbrowser=firefox
   ```

## HyperExecute setup

The project includes a sample HyperExecute configuration in `yaml/hyperexecute.yaml` and a GitHub Actions example in `.github/workflows/hyperexecute.yml`.

Use the HyperExecute CLI to trigger the run:

```bash
./hyperexecute --config yaml/hyperexecute.yaml --force-clean-artifacts --download-artifacts
```

## Notes

- The project uses environment variables injected from outside the application.
- Secrets are represented in the HyperExecute YAML using the `secrets` mapping.
- Artifacts are uploaded automatically under the `target/` folders.
- The repository is ready to be pushed to GitHub and linked with HyperExecute.
