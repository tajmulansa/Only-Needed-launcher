# AGENTS.md

The single source of project knowledge for AI assistants and contributors. Read it first.

## What this is

**Only Needed**: a minimal Android launcher for anyone who wants to use their phone with intention, not muscle memory. Home shows the clock, the date and exactly six apps. Any other app is found by typing its full name, then choosing how long to use it. A red button gives a calm five minute break. Nothing else.

Kotlin, Jetpack Compose, minSdk 26, targetSdk 36. Package/namespace `com.example.productivitylauncher` (source package only), applicationId `com.launcher.onlyneeded` (permanent after the first Play upload). Sister project (separate repo, on hold): the student launcher "minimal-launcher" with many more features. This app was started as a stripped copy of it.

## Working rules

1. No `INTERNET` permission, no network code, no tracking libraries. Optional permissions must degrade gracefully when denied.
2. The owner builds from a phone with no PC. Every build and release runs in GitHub Actions. Give file paths and full code, never zips.
3. Keep scope tiny. Do not add features the owner has not asked for. Features come only when he says so.
4. UI: copy existing components (`SettingRow`, `PageHeader`, `Caption`, `Toggle`, `Components.kt`), colours from `AppColors`, fonts from `Theme.kt`, animation only through `Motion.*`. Support light and dark and all four Looks. The look is described in `docs/DESIGN.md` ("Words"): type straight on the wallpaper, no icons for apps, no cards. Text that sits on the wallpaper must use the Home palette (`Palette.onWallpaper()`), never a fixed grey.
5. Do not hard-code the app name (use `@string/app_name`), the applicationId or the icon.
6. Update this file when behaviour or rules change.

## Behaviour

- **Wallpaper:** the window shows the phone's own wallpaper (`windowShowWallpaper`, no permission, no picture stored). `LauncherApp` draws a veil of `AppColors.phone` over it: thin on Home (Settings > Wallpaper dim: Clear, Soft, Strong, plus a soft gradient low on the screen), about 90% while searching or choosing minutes, solid on every other screen. Settings > Background switches between Wallpaper and Plain; "Change wallpaper" opens the system picker. With the wallpaper on and Theme on Auto, the palette follows the wallpaper (`wallpaperSupportsDarkText`, Android 8.1+; read on every return): light text on a dark picture, dark text on a light one. On Home the grey tones are see-through text colour (`Palette.onWallpaper()`) and light text gets a soft shadow (`LocalTextShadow`).
- **Home:** one stack of type anchored low on the screen, the wallpaper free above it. From the top of the stack: a caption (date, and today's screen time with Usage access), the 72sp odometer clock, then the Home app names (up to 40sp; the size shrinks so six always fit, and long names shrink a little). If fewer than six are chosen, one muted "Add an app" row follows. A gear at the top right opens Settings. At the bottom a hairline and a prompt line: "Type an app's name" with a blinking caret, then the words Phone and Messages. Swipe up or tap the prompt to search; swipe down opens Settings (`verticalSwipes`).
- **Home motion:** the first time in a run the names rise slowly out of their own lines one after another; on every later return to the launcher (`resumeTick`) they do it again quickly (about 0.7 s in all). Holding a name slides it right and dims the others. Apps still open at once: there is no delay before launching.
- **Find an app (search, not a drawer):** `AppSearch` opens over Home (Home fades and steps back) with the keyboard already up. One 44sp line of type. While typing, the letters are grey; when they spell an app's exact name (case and edge spaces ignored, `exactNameMatches`) they turn to ink, a line draws under them and the phone ticks once. Then one row appears: "Open" (Home apps) or "Choose how long" (others); the keyboard's Done does the same. Under it: Add to Home / Remove from Home, and App info. Nothing is ever listed before the full name is typed.
- **Opening an app:** Home apps open at once. Any other app goes to `Route.Time`: one very large number of minutes that rolls as it changes, round plus and minus buttons (steps of 5, 1 to 180) and four quick choices (5, 10, 15, 30), then the app opens and `SessionOverlayService` shows a small floating timer (needs Display over other apps). When time is up, `Route.TimesUp` on return ("Back to Home" or "I need a bit more").
- **Red button:** on by default. `UrgeButtonService` draws a red dot over every app; two taps start a 5 minute lock (`urge_end`). `UrgeScreen` is a landscape Steady-style flip clock counting MM:SS with only Phone and Messages. Strict guard: during the lock `UrgeButtonService` keeps a 1px overlay and every 400 ms checks the foreground app through UsageStats; anything except the launcher, phone, messages, system UI and keyboard is sent back. `NotificationGuardService` (Notification access) dismisses notifications during the lock. Android cannot kill apps, so this works by bringing the launcher back.
- **Setup:** welcome, pick six Home apps, permissions, then background (Wallpaper or Plain), theme and look.
- **Settings:** background, wallpaper dim, change wallpaper, theme, look, animations, Home apps, red button, permissions (Usage, Display over apps, Notification access, default home app), privacy policy, delete all data, version.

## Layout

```
app/src/main/java/com/example/productivitylauncher/
  MainActivity.kt          single HOME activity, 390dp design width scaling
  data/                    LauncherState (SharedPreferences "launcher"), Logic, System, Usage, AppEntry
  service/                 SessionOverlayService, UrgeButtonService, NotificationGuardService
  ui/                      LauncherApp (routing), Nav, home/, apps/ (SearchScreen, pickers), gate/ (TimeScreen, TimesUp), urge/, steady/ (flip clock helpers only), settings/, onboarding/, components/, theme/
```

SharedPreferences keys: `onboarded, wallpaper, dim, theme, look, animations, home_apps, urge_button, urge_end, session_pkg, session_end, session_notified`.

## Build and test

Push to a branch; the **Build** workflow runs `assembleDebug testDebugUnitTest lintDebug`. **Screenshots** runs an emulator and pushes PNGs to the `shots-out` branch (`.github/scripts/shots.sh`; adb activity component is `com.launcher.onlyneeded/com.example.productivitylauncher.MainActivity`). **Release build** makes a signed AAB when the signing secrets exist (`docs/RELEASING.md`).

## Open decisions

Final Play title, icon is the two-tone check, pricing (free with one-time unlock via Play Billing is the plan, not built yet), study-channel and other extras only on request.
