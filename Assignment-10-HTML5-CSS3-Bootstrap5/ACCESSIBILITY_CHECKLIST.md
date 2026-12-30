# Assignment 10 — Accessibility Checklist

A concise accessibility verification checklist for `index.html`:

| # | Check | Status | Notes |
|---|---|---|---|
| 1 | **Document language & title** | Pass | `<html lang="en">` and descriptive `<title>` present. |
| 2 | **Semantic landmarks** | Pass | Uses `<header>`, `<nav aria-label="...">`, `<main>`, `<section aria-labelledby="...">`, `<article>`, and `<footer>`. |
| 3 | **Heading hierarchy** | Pass | Single `<h1>` (student name), `<h2>` for major sections, `<h3>` for cards/timeline entries with no skipped levels. |
| 4 | **Skip navigation link** | Pass | `.skip-link` jumps straight to `#main-content` when focused by keyboard (`Tab`). |
| 5 | **Form labels & input types** | Pass | Every control has an explicit `<label for="...">`, suitable `type` (`text`, `email`, `tel`, `date`, `number`, `password`, `url`, `radio`, `checkbox`), and `autocomplete` hints. |
| 6 | **Grouped choices (`fieldset` / `legend`)** | Pass | Radio buttons (Study Mode) and checkboxes (Workshop Interests) are grouped with `<fieldset>` and `<legend>`. |
| 7 | **Error & status announcements** | Pass | `#form-feedback` uses `role="status"` and `aria-live="polite"`; invalid submit moves focus to the first invalid field. |
| 8 | **Color contrast (WCAG AA)** | Pass | Dark slate (`#0f172a`) text on white/light surfaces, white text on `#0f172a` header and `#0f766e` teal CTA buttons (contrast >= 4.5:1). |
| 9 | **Visible keyboard focus** | Pass | Global `:focus-visible` outline (`3px solid #0f766e`, offset `2px`) on links, buttons, and inputs. |
| 10 | **Decorative & meaningful graphics** | Pass | Inline SVG avatar has `role="img"` / `aria-label` inside an `aria-hidden` wrapper; brand monogram uses `aria-hidden="true"`. |
| 11 | **Responsive layout & no horizontal overflow** | Pass | Verified at **1440px** desktop and **390px** mobile viewports with Flexbox nav wrapping, Bootstrap 5 grid, CSS Grid tiles, and `@media` queries. |
