# CLAUDE.md

Project guidelines for **Moody** (Kotlin Multiplatform: `:app`, `:core`, `:server`).

## Workflow: Issues & Pull Requests

- **Always use Pull Requests for features** (and other changes). Never push directly to `main` — `main` is protected and requires manual review before merging.
- **Reference a matching Issue** in every PR (e.g., `Closes #<issue>` or `Refs #<issue>`).
- **Use a meaningful, catchy title** for every Issue and Pull Request.
- **Keep descriptions simple and concise**: summarize what is being changed and why in a few clear sentences or bullet points.

## Code Quality & Architecture

- **Write clean, readable, and understandable code**: prefer clarity and explicitness over cleverness.
- **Work in small, focused modules**: keep files, classes, and functions small with a single clear responsibility instead of building large monolithic components.
