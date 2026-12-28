# Shereen's phone (one reader's own version)

John, 2026-12-27: "Can you also give me a version of this that I can give
Shereen to install? I want it to focus on her books/orders and tracking but
not have to flip to Shereen every time".

It is the same page, made one reader's by the link:

**https://basdhaweio.github.io/bookDashboards/?reader=shereen**

## What her version shows

- **Opens on Shereen every time.** Every tab follows her register. Her name
  stands where the Both / Com / Shereen switch was.
- **Her bar:** Home · Tracking · Reading · Buying · Log. Collecting and Book
  Club are John's and leave the bar. Tracking's Explore and Awards wall
  (from Test, 2026-12-28) show her books.
- **Home:** her Reading now, her Arriving boxes and orders, her New to get,
  and her proposals' count. John's Book Notification feed is not shown.
- **Saving is hers:** with Shereen as the phone's reader, everything logged
  from it (finished, got it, reading, edits, adds) is filed in her register.
- **Its own install:** under the link the page names itself "Shereen's
  Library". It carries `shereen.webmanifest` and an icon, the Android app's
  open book on her purple (`icons/shereen-*.png`). Installed, it opens on the
  link.

`?reader=com` opens a phone on Com (nothing hidden), and `?reader=both`
undoes either. **Log › Metadata › This phone opens on** changes it too. That
is the way in the Android app, which has no address bar. The choice is kept
on the device (`library-device-reader`), like its inbox token.

## Installing

- **iPhone (Safari):** open the link, Share › **Add to Home Screen**. A
  home-screen web app keeps its own storage, apart from Safari's: set up the
  inbox (below) inside the installed app, not in Safari.
- **Android (Chrome):** open the link, ⋮ › **Add to Home screen** (or
  **Install app**).
- **Android, her own app** (2026-12-28, John: the link "doesn't go to download
  the apk it just opens the dashboard"): **Shereen's Library**, an APK built
  by CI beside John's. It has her name and a purple icon, opens on her, and
  has no widget (`data/widget.json` is John's numbers). Open on her phone,
  allow installs from that source once:
  https://github.com/basdhaweio/bookDashboards/releases/download/android-latest/shereen-library.apk
  (android/README.md).

## Saving from her phone

Saves go to the inbox repo through the GitHub contents API, like John's
phone. Her phone needs its own inbox connection: Log › Metadata › Inbox
connection, with a fine-grained token that can only write Contents on the
inbox repo. That key belongs to John's GitHub account. He makes it, ideally a
separate one for her phone so it can be withdrawn on its own, and pastes it
on her phone himself. It is never in the page, the bundle or a message.
Without it the app still shows everything and saves nothing.
