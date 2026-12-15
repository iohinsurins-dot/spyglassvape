# Spyglass Vape (Fabric 1.21.11) - CLIENT-SIDE ONLY
Install only on your own client. Works on any server; only you see the smoke.

1. Rename a spyglass in an anvil to anything containing "vape" (e.g. `Blue Vape`, `mint vape`, `rainbow vape`).
2. Hold right click = inhale (zoom is disabled). Release = blow smoke.
3. Longer hold = bigger cloud. Flavor words in the name change color:
   red/cherry/strawberry, blue/ice/blueberry, green/apple/lime, mint, pink/bubblegum,
   purple/grape, yellow/lemon/mango, orange, black, rainbow. Otherwise white.

## Build
- Needs JDK 21.
- Easiest: generate a fresh template at https://fabricmc.net/develop (MC 1.21.11, Yarn, mod id `spyglassvape`),
  then drop in `src/main/java/**` and the two files in `src/main/resources/`
  (`fabric.mod.json`, `spyglassvape.mixins.json`), and run `./gradlew build`.
- Jar ends up in `build/libs/`.
- If the version numbers in `gradle.properties` are stale, copy the current ones from that site.
