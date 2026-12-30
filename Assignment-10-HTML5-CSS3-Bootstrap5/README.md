# Assignment 10 — HTML5, CSS3, and Bootstrap 5

A semantic, responsive, and accessible student profile page with a course registration form built using **HTML5**, **CSS3** (Box Model, Flexbox, CSS Grid, Media Queries), and **Bootstrap 5.3**.

## Requirements Covered

1. **Semantic HTML5 Structure**: Uses `<header>`, `<nav>`, `<main>`, `<section>`, `<article>`, and `<footer>` with ARIA labels, heading hierarchy (`h1` -> `h2` -> `h3`), and a keyboard skip link.
2. **Registration Form**: Includes explicit `<label for="...">` bindings and appropriate input types (`text`, `email`, `tel`, `date`, `number`, `password`, `url`, `select`, `radio`, `checkbox`, `textarea`), grouped with `<fieldset>` / `<legend>`, client-side HTML5 + JS validation, and an `aria-live="polite"` feedback banner.
3. **CSS Box Model & Media Queries**: Explicit `box-sizing: border-box`, consistent padding/border/margin spacing, CSS custom properties, and responsive `@media` breakpoints at `991.98px`, `767.98px`, and `480px`.
4. **Flexbox & Grid Layout**: Flexbox powers the navigation bar (`.site-nav`, `.nav-links`), metadata strip, form action bar, and footer; Bootstrap 5 grid (`row` / `col-*`) drives the main layout, paired with CSS Grid (`.skills-grid`) for skill tiles.
5. **Viewport Testing & Fixes**: Verified at desktop (`1440px`) and mobile (`390px`) viewports; confirmed readable typography, zero horizontal overflow, clean stacking of navigation and buttons on mobile, and balanced card spacing.

## Files

- [index.html](index.html) — semantic student profile page and registration form
- [styles.css](styles.css) — CSS3 box model, Flexbox nav, CSS Grid, focus styles, and media queries
- [script.js](script.js) — client-side validation and accessible status feedback
- [ACCESSIBILITY_CHECKLIST.md](ACCESSIBILITY_CHECKLIST.md) — accessibility verification checklist
- [screenshots/desktop-1440.png](screenshots/desktop-1440.png) — desktop viewport screenshot (1440px wide, full page)
- [screenshots/mobile-390.png](screenshots/mobile-390.png) — mobile viewport screenshot (390px wide, full page)

## How to Run

Open [`index.html`](index.html) directly in any modern browser, or serve the folder locally:

```bash
cd Assignment-10-HTML5-CSS3-Bootstrap5
python -m http.server 8000
# Visit http://localhost:8000
```
