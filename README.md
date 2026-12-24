# FriendlyPets — Forge 1.20.1

A server-side Forge mod that prevents player-caused damage to owned pets and summons.

## Protection behavior
- Any player is prevented from damaging any owned pet or summon; ownership does not need to match the attacking player.
- Supports vanilla entities implementing Minecraft `OwnableEntity`.
- Supports Goety 2.5.61.1 servants implementing `com.Polarice3.Goety.api.entities.IOwned`, including `IServant` (which extends `IOwned`). The owner UUID is read reflectively, so Goety is optional and is not a compile-time dependency.
- Resolves standard projectile shooters and AreaEffectCloud owners when Forge supplies them as the damage source entity.
- Wild/unowned mobs remain damageable.
- Player-vs-player combat is not changed.
- Non-player environmental damage is not blocked.

## Server-only installation
1. Build the project (see below).
2. Put `friendlypets-1.0.0.jar` in the dedicated server's `mods` folder.
3. Restart the server.
4. Clients do not need this mod installed; it registers no custom packets, screens, blocks, items, or client-only classes.

## Build requirements
- JDK 17
- Gradle 8.x (the ForgeGradle plugin and Forge dependencies must be downloadable during the build)
- Forge 1.20.1, using the configured 47.2.0 dependency

From this directory run:

```bash
gradle build
```

The output should be `build/libs/friendlypets-1.0.0.jar`.

## Goety compatibility verification
The supplied Goety 2.5.61.1 JAR was inspected. It contains:
- `com.Polarice3.Goety.api.entities.IOwned` with `UUID getOwnerId()`
- `com.Polarice3.Goety.api.entities.ally.IServant`, which extends `IOwned`

The mod detects `IOwned` by interface name and calls `getOwnerId()` reflectively. This avoids requiring Goety on servers that do not use it.

## Testing status and limitations
- Goety API class and method signatures: inspected in the supplied Goety 2.5.61.1 JAR.
- Source logic: reviewed for Java 17 syntax and expected Forge 1.20.1 APIs.
- Gradle/Forge compilation: not performed in this environment because Gradle is unavailable and external dependency hosts are unreachable.
- Dedicated-server and multiplayer damage tests: not performed.

This protects entities whose ownership is exposed by `OwnableEntity` or Goety's `IOwned`. Mods with other private/custom ownership systems need separate compatibility. Some damage mechanics may not expose their player source through the standard Forge damage-source entity fields.
