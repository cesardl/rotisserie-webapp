# 6. Pages without a framework or a build step

Accepted, December 2026.

## Context

The brief asks for JavaScript, Bootstrap 5 and Fetch, without React, Vue, Angular or Vite. There are six pages.

## Decision

Write static HTML pages with native JavaScript modules. Bootstrap and the typeface come from Maven as WebJars, so they are
versioned with the project and served locally. Product images are addresses, `https://…` or `/img/…`, not uploaded files.

## Consequences

- Maven is the only tool. What runs in the browser is what is in the repository.
- No other site learns who visits this one, except those that host product images.
- Each page draws its own content with small helpers. If the pages grow much more interactive, reconsider this.
- Uploading images needs storage, size limits and file checks. It can come later without changing the catalog: the address
  would simply point to the uploaded file.
