# ADR 0004: Text focus is released before a click is delivered

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

The panel has two text fields: the Rules search and the inline profile rename. While either has focus, the **Add Hovered JEI/REI Item** key types into it instead of adding the item. A left click outside the search field has to end a search, and a click outside the profile dropdown has to end a rename, wherever the click lands.

Vanilla only moves focus when a widget accepts the click, so a click on empty space or an inventory slot leaves the search focused. Recipe viewers also take clicks on their own item lists before the inventory screen sees them. JEI does it in Fabric's `allowMouseClick` event. REI does it at the start of the vanilla click handler, before any Fabric screen event runs.

## Decision

`MouseMixin` runs in `Mouse.onMouseButton`, at the point where vanilla has worked out the screen position of a press and has not yet handed it to the screen. If the open screen holds a Loot Lock panel, the panel releases its text focus. A left click outside the search field takes focus from it. A click outside the profile dropdown saves a rename in progress and closes the dropdown. The click then carries on as normal.

`LootLockScreen`, which shows the panel when it does not fit beside the inventory, applies the same rule from its own `mouseClicked`, because recipe viewers do not draw over it.

A Fabric screen event was rejected because REI cancels the click before those events fire. Hooking the inventory screen's `mouseClicked` was rejected because neither recipe viewer lets a click on its list get that far.

## Consequences

The rule is the same for empty space, slots, the panel and recipe viewer overlays, and it does not depend on which mods are installed or the order they load in.

The mixin only reads the click and never cancels it, so other mods see every click unchanged.
