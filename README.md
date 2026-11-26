# Phobos / 3arthh4ck (1.21.11)

An open-source utility mod for **Minecraft 1.21.11**, ported and updated from the original **Phobos / 3arthh4ck** codebase.

> **Attribution:** Originally developed by **3arthqu4ke** and maintained at [3arthh4ckDevelopment/3arthh4ck-Client](https://github.com). This repository is an independent continuation updated for Minecraft 1.21.11.

## Overview
* **Target Version:** Minecraft 1.21.11
* **Architecture:** Rewritten and optimized for modern Minecraft rendering and networking pipelines.
* **Transparency:** Fully open-source under the MIT License.

## Security Notice
Due to the prevalence of maliciously modified builds in the community, adhere to the following security practices:
* Only download pre-compiled binaries from the official [Releases](../../releases) section of this repository, or compile the project directly from source.
* Do not execute `.jar` files distributed through third-party Discord servers, video descriptions, or external websites.
* Inspect the source code or decompile third-party builds before running them on your system.

## Building from Source
1. Clone the repository:
   ```bash
   git clone https://github.com
   ```
2. Navigate to the project root:
   ```bash
   cd YOUR_REPO_NAME
   ```
3. Compile the mod using Gradle:
   ```bash
   ./gradlew build
   ```
4. The compiled `.jar` file will be generated in `build/libs/`.

## Usage
* Place the compiled `.jar` file into your Minecraft `1.21.11` `mods` directory.
* Press **Right Shift** to open the ClickGUI, or use `+bind clickgui <key>` in chat to assign a custom keybind.
* Prefix chat commands with `+` (e.g., `+help`).

## Disclaimer
This software is provided strictly for educational, research, and authorized testing purposes. The maintainers assume no liability for misuse or violations of third-party server rules.
