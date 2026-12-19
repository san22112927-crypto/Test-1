# LAWNCHER Multi-AI Tooling Guide

This directory makes the `LAWNCHER` repository ready for **Gemini**, **ChatGPT**, **OpenAI Codex**, and **Claude** without custom glue code.

## Included Files

- `theme-schema.json`: JSON Schema (Draft 2020-12) describing the exact theme payload parsed by `com.example.data.preferences.ThemeJsonCodec.decode(...)`. Ask any AI assistant to generate a valid `.json` theme file conforming to this schema, then upload it in **Settings & Customize -> Themes -> Upload .json**.
- `mcp-tools.json`: Tool definitions compatible with Model Context Protocol (Claude Desktop / Claude Code / Codex / Gemini CLI) covering theme generation, schema validation, GitHub release metadata inspection, and Gradle build/test invocations.
- `openapi.yaml`: OpenAPI 3.1 specification compatible with ChatGPT Custom GPT Actions and Gemini Function Declarations for public GitHub release metadata and remote theme JSON fetching.
