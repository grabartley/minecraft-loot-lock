# ADR 0005: The world host can change the server policy

- **Status:** Accepted
- **Date:** 2026-12-25

## Context

[ADR 0001](0001-pickup-filtering-runs-on-the-server.md) requires permission level 2 for the server policy packet. In a singleplayer world with Allow Commands off, the player has permission level 0, so nobody in that world can change the policy.

## Decision

The server accepts the policy packet from a player with permission level 2, or from the host of the world. It asks Minecraft's own `isHost` check, which is always false on a dedicated server. This replaces the permission rule for that packet in ADR 0001. Everything else in that record stands.

The Settings switch follows the same rule. It is active for operators and for the player whose client runs the world, and read-only for everyone else.

Making the switch read-only for the host was rejected. It would leave a player with no way to change a setting of their own world short of turning commands on.

The `/lootlock policy` command keeps permission level 2, because Allow Commands is the player's own choice about commands.

## Consequences

The host of a LAN world can change the policy for every guest, with or without commands. A guest needs permission level 2.
