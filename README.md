# Daily Beacon

Daily Beacon is a standalone Minecraft 1.8.9 Forge client mod with an in-game picker for Hypixel daily reward links.

When a reward link appears in chat, the mod loads its choices and can open a compact picker. Reveal cards one by one, choose an option, and confirm to submit the claim. Use `/loginloot` or `/loginloot open` to reopen a loaded offer, `/loginloot cancel` to clear it, and `/loginloot settings` to open OneConfig settings.

OneConfig settings control whether the picker opens automatically and whether to open the reward page in a browser if in-game loading fails. Reward-page cookies and request tokens stay in memory and requests are restricted to `rewards.hypixel.net`.

Supported reward, game, and housing icons are loaded from Hypixel's public static image assets and cropped to the visible icon area. The picker draws its own compact rarity-colored cards, with a built-in fallback if an image is unavailable. Images and reward credentials are not written to disk.

Build with `gradlew.bat build`. The output jar is written to `build/libs`.
