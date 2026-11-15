# Design: Words

Only Needed is for people who use their phone on purpose. The design says the same thing: nothing on Home asks for attention. There are no app icons, no badges, no cards. There is your wallpaper, the time, and six names.

## Principles

1. **Words, not icons.** An icon is a colourful invitation. A name is a decision. Apps are shown only as type.
2. **The wallpaper is the picture.** The launcher adds no decoration of its own. Type sits straight on the wallpaper and changes between light and dark to stay readable.
3. **Low on the screen.** Everything you touch is in the lower half, where the thumb is. The upper half stays empty.
4. **Motion that welcomes, never delays.** Names rise into place when you come home. Nothing animates between a tap and the app opening.
5. **Minimum features.** Six apps, find by full name, choose minutes, the red button. New features only when the owner asks.
6. **Honest and private.** No internet permission. The wallpaper is never read as a picture or stored, only its main colours are asked from Android.

## Visual language

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| `phone` | `#ECEDEA` | `#0B0C0B` | Plain background, and the veil laid over the wallpaper |
| `text` | `#111312` | `#EEF0EC` | Type, lines that have locked in, primary buttons |
| `muted` | `#7B7F79` | `#777B74` | Secondary text on solid screens. On the wallpaper: text at 78% |
| `line` | text at ~13% | text at ~13% | Hairlines. On the wallpaper: text at 32% |
| `gate` | `#B5502C` | `#E27A52` | The red button screens and warnings only |

- **Fonts:** Bricolage Grotesque for large type (names, clock, numbers), Geist for body, Geist Mono for captions. All bundled.
- **Type scale:** Home names up to 40sp Medium; clock 72sp Light; search line 44sp Medium; minutes 132sp Light; headings 34sp Medium; page title 44sp; body 15 to 17sp; caption 11sp mono uppercase.
- **Layout:** 28dp gutters, 1dp hairlines, circles for the few icon buttons. No filled cards, no shadows on surfaces.
- **Wallpaper veil:** a layer of `phone` over the wallpaper. Home: 0%, 20% or 50% (Clear, Soft, Strong) plus a gradient that reaches 40% at the bottom. Search: 90%. Minutes: 93%. Other screens: solid.
- **Themes:** Auto, Light, Dark. With the wallpaper on, Auto follows the wallpaper, not the phone's dark mode. **Look** filters (Standard, Gray, Warm, Contrast) tint the launcher's own drawing, not the wallpaper.

## Motion

All motion goes through `Motion` so the Animations switch can turn everything off.

| Moment | What moves |
| --- | --- |
| First Home of a run | Clock digits roll up, names rise out of their lines one by one (slow), the hairline draws in |
| Every return to Home | Names rise again, quickly (40 ms apart, under 0.7 s in all) |
| Holding a name | It slides right, the others dim |
| Opening search | Home fades and steps back, the veil thickens, the search line rises |
| Name locks in | Grey letters turn to ink, a line draws under them, one haptic tick, the action row rises |
| Minutes | The big number rolls, the chosen quick choice gets a drawn line, a tick per change |
| Always | The prompt caret and the clock colon blink |

## Screens

| Screen | Purpose |
| --- | --- |
| Home | Caption, clock, six names, prompt line with Phone and Messages |
| Find an app | One line of type; exact full name only; then Open or Choose how long |
| How long | One big number, plus and minus, four quick choices, one button |
| Time's up | Session finished: back to Home, or a bit more |
| Break (red button) | 5 minute landscape flip clock, only Phone and Messages |
| Settings | Background, dim, theme, look, animations, Home apps, red button, permissions, data |
| Setup | Welcome, Home apps, permissions, background and theme |

`design/still-prototype.html` is the older prototype this app grew from. It is kept for history; this file wins where they differ.
