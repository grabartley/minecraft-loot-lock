# ADR 0006: The panel draws its text before the drag highlight

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

While an item is dragged from the REI list, REI tints every place that accepts it. It draws the tint during the inventory screen's foreground pass, well in front of the screen, and the tint also blocks anything drawn behind it later. Panel text drawn at the end of the inventory screen's `render` comes after that pass, so the tint hides it.

## Decision

`InventoryScreenMixin` adds the panel's foreground to the inventory screen as a drawable, after all of the panel's widgets. The screen draws its drawables in order, before slots, the foreground pass and the held item, so the text and the profile dropdown are on screen before REI draws the tint over them.

Drawing the text in front of the tint was rejected because it would also cover the item being dragged.

## Consequences

The text shows through the tint, and the dragged item stays on top of the text.

Anything added to the panel's foreground is drawn before slots and the held item. The profile dropdown has its own depth, which puts it over the panel's text and rule rows and under the held item. Tooltips sit above both.
