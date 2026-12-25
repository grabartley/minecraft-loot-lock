# Architecture Decision Records

These records capture **why** Loot Lock is built the way it is. They are not specifications: what the mod does lives in the [README](../../README.md), and the issues remain the working specification on acceptance criteria.

A record is historical. When a decision changes, add a new record superseding the old one rather than editing it, so the reasoning behind the original choice is not lost.

The engineering standards for every mod in this family are the [shared mod standards](https://github.com/grabartley/grabartley-plugins/blob/main/plugins/minecraft-modding/standards.md).

| Record | Decision |
|---|---|
| [0001](0001-pickup-filtering-runs-on-the-server.md) | Pickup filtering runs on the server, and clients only send intent |
| [0002](0002-per-player-json-store.md) | Player data is one JSON file per player, per world, saved on a debounce |
| [0003](0003-profile-share-codes.md) | Profiles travel as versioned, compressed share codes |
| [0004](0004-text-focus-is-released-before-the-click-is-delivered.md) | The panel releases text focus before a click reaches the screen or a recipe viewer |
| [0005](0005-the-world-host-can-change-the-server-policy.md) | The host of a singleplayer or LAN world can change the server policy without permission level 2 |
| [0006](0006-the-panel-draws-its-text-before-the-drag-highlight.md) | The panel draws its text as part of the screen, before the REI drag highlight |
