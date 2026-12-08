# Howard University Event Registration System

CSCI 363 – Semester Capstone, Option 2

This Java application manages campus events, attendees, and registrations. It supports event creation, retrieval, updates, closure and cancellation; attendee creation and retrieval; registration and cancellation; and event and attendee queries. It enforces capacity limits, unique identifiers, registration eligibility, and duplicate prevention through custom exceptions.

## Requirements

- JDK 17 or newer
- JUnit 5 (for testing only)

## Compile and Run

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$sources = Get-ChildItem src/org/howard/edu/lsp/project -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -d out $sources
java -cp out org.howard.edu.lsp.project.Main
```

### macOS / Linux

```bash
mkdir -p out
find src/org/howard/edu/lsp/project -name '*.java' > /tmp/lsp-project-sources.txt
javac --release 17 -d out @/tmp/lsp-project-sources.txt
java -cp out org.howard.edu.lsp.project.Main
```

The `Main` class demonstrates registration and cancellation using sample data.

## Run JUnit 5 Tests

Compile the application first. The commands below download and use the standalone JUnit runner without installing Maven.

### Windows (PowerShell)

```powershell
$junit = Join-Path $env:TEMP 'junit-platform-console-standalone-1.10.2.jar'
Invoke-WebRequest -UseBasicParsing -Uri 'https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar' -OutFile $junit
New-Item -ItemType Directory -Force test-out | Out-Null
$tests = Get-ChildItem test/org/howard/edu/lsp/project -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac --release 17 -cp "out;$junit" -d test-out $tests
java -jar $junit execute --class-path "out;test-out" --scan-class-path --include-package org.howard.edu.lsp.project
```

### macOS / Linux

```bash
junit="${TMPDIR:-/tmp}/junit-platform-console-standalone-1.10.2.jar"
curl -fL 'https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.2/junit-platform-console-standalone-1.10.2.jar' -o "$junit"
mkdir -p test-out
find test/org/howard/edu/lsp/project -name '*.java' > /tmp/lsp-project-tests.txt
javac --release 17 -cp "out:$junit" -d test-out @/tmp/lsp-project-tests.txt
java -jar "$junit" execute --class-path "out:test-out" --scan-class-path --include-package org.howard.edu.lsp.project
```

Expected result: 28 successful tests and zero failures.

## Implementation Notes

- Base package: `org.howard.edu.lsp.project`. The service manages immutable domain snapshots and enforces business rules.
- Data is stored in memory and resets when the application exits.
- Event creation uses a caller-supplied authorization flag rather than a login system.
- Events can be updated before their scheduled start. Closed or canceled events cannot accept new registrations.
- Canceled registrations are retained, release capacity, and prevent repeat registration for the same attendee and event. Canceling an event does not automatically cancel its registrations; queries return active registrations. These are implementation interpretations where the specification is silent.
- AWS is the proposed cloud provider; see `CloudArchitecture.pdf`.

## Submission Files

The course repository contains project source and tests in `src/org/howard/edu/lsp/project/` and `test/org/howard/edu/lsp/project/`. The root-level `project/` directory contains `README.md`, `CloudArchitecture.pdf`, and `LSP_Project.zip`, which contains only the capstone Java source and test files.
