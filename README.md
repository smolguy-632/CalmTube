# CalmTube

A calmer, brainrot-less YouTube client built on top of [LibreTube](https://github.com/libre-tube/LibreTube) (GPL-3.0).

CalmTube replaces the recommendation treadmill with a quiet home screen, removes colour and AI slop from what you watch, and takes the edge off Shorts.

## What's different

| Feature | Behaviour |
| --- | --- |
| **No recommendation feed** | The home screen is just a wallpaper with a centered search bar. Search when you want something; no endless carousel. |
| **No AI videos** | Heuristic filtering hides likely AI-generated / AI-slop videos and brainrot meme content from feeds, search, related videos and notifications. Custom blocked words & channels can be added in Settings → CalmTube. |
| **Everything greyscale** | All video playback and thumbnails are rendered in monochrome using Media3 GL video effects and a colour-matrix image filter. |
| **Calmer Shorts** | Shorts default to **0.85×** speed. Shorts mentioning phonk are silenced, and the final 3 seconds of **every** Short are muted to stop phonk stingers. |
| **Your wallpaper** | The built-in pastel gradient can be swapped for your own image from Settings → CalmTube → Home wallpaper, or by replacing `app/src/main/res/drawable-nodpi/calm_wallpaper.png` before building. |

> AI-generated content is not flagged reliably by YouTube/Piped APIs, so the AI filter is a conservative keyword/heuristic filter. Tune it with the toggles and custom blocklist in **Settings → CalmTube**.

## Building

```bash
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Releases

GitHub Actions builds and publishes a signed APK automatically:

- Push a tag like `v1.0` → `.github/workflows/build-release.yml` builds a signed release APK and creates a GitHub Release with the APK attached.
- You can also run the **Build and release CalmTube** workflow manually from the Actions tab.
- Every push also runs `.github/workflows/ci.yml` (build + unit tests + debug APK artifact).

The release workflow generates a fresh signing keystore inside the runner so it works on a brand-new repository with no secrets configured. For production update compatibility, move the keystore into repository secrets.

## Use your exact wallpaper image

1. In-app: **Settings → CalmTube → Home wallpaper → choose your image**, or
2. At build time: copy your `image.png` to `app/src/main/res/drawable-nodpi/calm_wallpaper.png` and rebuild.

## Credits

Based on [LibreTube](https://github.com/libre-tube/LibreTube), licensed under GPL-3.0. See `LICENSE` and upstream `README.md` history for original authors and contributors.
