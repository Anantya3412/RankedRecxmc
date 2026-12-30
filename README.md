# RankedSMPX DropFix (Paper 1.21.11 / Java 21)

This is a companion plugin. Keep the original `RankedSMPX-3.1.1.jar` installed.
Install this add-on alongside it.

## Scope
- Does not listen for or modify combat/weapon kill events.
- Captures the RankedSMPX Hierarchy Hammer before RankedSMPX removes it on death, then restores it to the death drops.
- Replaces normal scattered death drops with item entities spawned at the player's death location with zero initial velocity.

## Build
Push this project to GitHub, then use Actions → Build RankedSMPX DropFix → Run workflow.
Download the `RankedSMPX-DropFix-1.0.0` artifact and place its JAR in `plugins/`.

## Important
This is a build-ready source project, not a locally compiled/tested JAR. Test on a backup server first. It affects the normal `PlayerDeathEvent` drop list; drops created independently by other plugins (for example, custom extra-inventory drops) are not intercepted.
