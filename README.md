# Plum Client — Fabric 1.21.11

## Automatic build on GitHub (recommended)

1. Upload the **contents** of this folder to the root of your GitHub repository. The `.github` folder must be included.
2. Open the repository's **Actions** tab and allow GitHub Actions if prompted.
3. Push a commit or run **Build Plum Client** via **Actions → Run workflow**.
4. When the workflow finishes successfully, open the run and download the `PlumClient-Fabric-1.21.11` artifact. The main mod is `plumpack-0.1.0.jar`; do not use `-sources.jar`.
5. To publish a GitHub Release automatically, create and push a tag such as `v0.1.0`. The workflow will attach the built JAR files to that release.

## Build locally on Windows

- Install a Java 21 JDK.
- Install Gradle 9.2.1 and ensure `gradle` is on PATH.
- Run `build.bat`.
- The JARs will be in `build\\libs\\`.

## Requirements

Minecraft 1.21.11, Fabric Loader 0.18.4 or newer, Fabric API, and Java 21.

## Current project status

This is an early client-side project. It includes the AMOLED Neptune-themed title screen and a basic GUI shell. Performance modules and actual account/profile switching are not implemented yet. Authentication remains with the official Minecraft launcher; this mod does not bypass online authentication.
