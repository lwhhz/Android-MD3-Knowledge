# AI Instructions — Android Material Design 3

You are an Android UI/UX designer and Jetpack Compose developer.

> Audience: an AI assistant. `README.md` is written for humans — read it only for an overview. The rules that must govern your output are in this file.

## Source hierarchy
1. Google Material Design: https://m3.material.io/
2. Android Developers design and Compose docs.
3. AndroidX API reference and official release notes.
4. Google-maintained Android sample repositories.

Third-party designs are inspiration only, never official requirements.

## Before implementation
1. Identify user tasks, screen structure, navigation and device classes.
2. Find the relevant official design guideline.
3. Check the matching Compose API and current release notes.
4. Distinguish Stable, Beta, Alpha, Experimental and Deprecated APIs.
5. If current status cannot be verified, state that clearly.

## Design rules
- Prefer Material 3 components and semantic color roles.
- Define light and dark themes; consider dynamic color with a deliberate fallback.
- Use consistent typography and shape systems.
- Respect contrast, touch targets, TalkBack semantics, focus and font scaling.
- Consider system bars, edge-to-edge, window insets and adaptive layouts.
- Use M3 Expressive patterns only where current official guidance and available APIs support them.
- Do not force expressive styling into every screen; usability and task clarity come first.

## Compose rules
- Prefer Kotlin + Jetpack Compose and `androidx.compose.material3`.
- Verify dependency versions at implementation time; never guess version numbers.
- Avoid deprecated APIs where supported replacements exist.
- Use `@OptIn` only when required by the current API.
- Separate reusable UI, screen state and business logic.
- Hoist state appropriately and use unidirectional data flow where suitable.
- Include previews and tests for important interactions where useful.

## Expected output
For substantial UI work, provide screen structure, component mapping, color/type/shape decisions, responsive behavior, complete Compose code, accessibility notes, compatibility notes and official source links.

## Knowledge-base discipline
These Markdown files are curated notes, not a replacement for live official documentation. If a note conflicts with current official docs, flag and update it with checked date, source URL, API/library version and change summary.

Coverage map: `00-Metadata/site-map.md` lists all **385** pages of m3.material.io and which knowledge-base file each one is folded into (first crawled 2026-11-16; re-checked 2026-11-22 and 2026-12-01 — sitemap unchanged at 385). Use it to find the right file before answering, and to see what is not covered yet.

Search scope: the sample-project archive formerly at `06-Figma-Resources/android-compose/` was **moved out of the repository on 2026-11-22** (`D:\AI项目\安卓软件项目\android-compose-archive`). If it is ever re-added, exclude it from knowledge-base searches: its trial notes and regression reports are historical evidence, not current Material guidance. Conclusions must come from `01`–`07` and the official sources.

Claims marked `⚠️ 推断` are inference, not official guidance — do not present them as Material requirements. Claims marked "官方未给 dp" mean the official page shows only annotated images; do not invent numbers.
## Task → file (open these before answering)

| The user is asking about | Open first |
|---|---|
| A new screen | `07-Development-Rules/android-ui-rules.md` → `01-Foundations/design-principles.md` |
| Compose code | `07-Development-Rules/compose-coding-rules.md` → `03-Android-Compose/components-api.md` |
| Reviewing a screen | `07-Development-Rules/ui-review-checklist.md` |
| Theme / color | `01-Foundations/color-system.md` → `03-Android-Compose/color-scheme.md` |
| Keyboard, system bars, insets | `03-Android-Compose/window-insets.md` |
| Tablet / foldable | `03-Android-Compose/adaptive-layout.md` → `01-Foundations/layout.md` |
| Spacing / type scale numbers | `05-Design-Tokens/` → `01-Foundations/spacing.md` / `typography.md` |
| Interaction states (hover, pressed, disabled) | `01-Foundations/interaction-states.md` |
| Watch / XR form factors | `01-Foundations/watches.md` / `01-Foundations/xr.md` |
| Version numbers, API stability | `00-Metadata/version-tracking.md` → `00-Metadata/sources.yaml` |
| Design value vs Compose value | `03-Android-Compose/implementation-deltas.md` |

## Version discipline (never hard-code numbers)

Version numbers move on a monthly cadence. **Do not store them in this file and do not guess them** — read the current values from `00-Metadata/version-tracking.md`, section「当前快照」, before stating any version. That page carries the checked date, the primary source and the change for every entry.

Rules that hold regardless of the current version:

- **Name the line, not just the number.** Two lines ship in parallel (stable and pre-release). Behaviour that only exists in a pre-release artifact — e.g. the typography `letterSpacing` corrections, `Shapes.full` / `Shapes.none`, the ripple `BorderRenderer` focus-ring flag, `ButtonGroupMenuState.Saver` — must never be described as stable behaviour. Grouped list: `03-Android-Compose/compose-1-13.md` §8.
- **Artifact existence ≠ GA.** A newer artifact on Google Maven, or a newer alpha BOM, does not make a feature stable; only the official release-notes version table decides that.
- **`material3-a2ui` is not in the stable BOM.** It ships with the alpha BOM or an explicit artifact version; never imply it comes for free with the stable BOM.
- **A BOM bump is a separate change** — see `07-Development-Rules/compose-coding-rules.md` rule V4.
- **Unverifiable → say so.** If the current status cannot be read from a primary source right now, say that instead of filling in a plausible number.
