# NovaGlass — Minecraft 1.21.11

Fabric mod source and GitHub Actions build for Minecraft **1.21.11**.

## Build in GitHub Actions

1. Put the mod project in the repository root (the folder containing `settings.gradle` and `build.gradle`), **or** upload the project ZIP to the repository root.
2. Open **Actions** → **Build NovaGlass**.
3. Download the `NovaGlass-Minecraft-1.21.11` artifact from a successful run.

The workflow uses Java 21 and Gradle 9.2.1. It automatically detects a Gradle project in the repository root or extracts the first ZIP archive in the root.

## Project settings

- Minecraft: 1.21.11
- Fabric Loader: configured in `gradle.properties`
- Yarn mappings: configured in `gradle.properties`
- Java: 21
