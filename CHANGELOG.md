# Changelog

## 1.0.0 (versionCode 102), for Instagram 460.0.0.30.74 and 459.0.0.39.68

The first stable release. It installs over 0.8.3 and keeps your settings.

### Before you update
- With root you need **Vector 2.2 or newer**. Frameworks that only support the classic Xposed API stay on 0.8.3-L.
- Without root, patch Instagram once more after updating the app. It installs over your patched Instagram. Until then, downloads and settings sync are paused in it.
- Get Instagram from APKMirror, not the Play Store. Home shows which Instagram versions are supported and links to the right one.

### A new app
- **A new look** for the app and the menu inside Instagram, light and dark, with search in both. Search also finds every row inside each page, older switches too, in your language and in English, and opens the page at that row.
- **Set up InstaEclipse**: looks at your phone and shows the way that fits it, with Vector, Shizuku or neither. Home says honestly whether InstaEclipse is active in Instagram.
- **Home knows your Instagram**: it shows if your version is supported, tells you when a newer supported one is out and has a Get Instagram button.
- **Patching the Instagram on your phone**, without downloading anything, in clear steps. It keeps going in the background, checks free space first, and if something goes wrong it says why and what to do next.
- **Install Instagram as a separate app** (no root): the patcher can install a second Instagram under its own name next to the official one, which stays as it is. Patching again updates the same copy and keeps its login. Push notifications, sharing in and out, downloads and notification taps work in the copy. What stays with the official app: Log in with Facebook and passkeys don't work (use your username and password), and links need the Open supported links switch, which the Done page opens for you. On a rooted phone the copy also uses the InstaEclipse built into it, so nothing changes in LSPosed.
- **Your own signing key** for the patched Instagram, made on your phone. Back it up with a password, so you can always update.
- **Not supported on your Instagram version?** The switch is greyed out and says so, instead of doing nothing.
- **Fixes without reinstalling**: small updates can arrive when Instagram starts. You can switch this off under Updates. Home and the Updates page both show the fix in use, and change as soon as Instagram reports a new one.
- **Backup and restore** keep everything, also your lock, ring speeds and chosen looks. If a file from the backup is missing, the restore tells you which ones to pick again.
- **Every text in 18 languages**, also the new screens.
- **Clearer logs**: versions and features that could not start are at the top. Share sends the whole log as a file.
- **Support page**: Ko-fi, and the names of people who tipped or support monthly and want to be named.

### Look and feel
- **Liquid glass**: an optional glass tab bar and top bar, glass chats, messages, sheets, menus, the share sheet, the call screen, story buttons and more, each with its own switch in the Glass menu.
- **Cosmetics**: characters for the Reels and feed video seek bar, double-tap like, pull to refresh, story rings, the story progress bar and typing dots, plus chat wallpapers (live, moving, your own picture or video). More can be downloaded from the Get more store.
- **Fonts and emoji**: built-in text fonts, and free fonts and emoji packs to download.
- **Themes**: pick light and dark themes from preview cards. A theme change offers a Restart button instead of restarting Instagram by itself.
- **Edge to edge**: Instagram uses the whole screen, also behind the clock and the navigation buttons. Off by default.

### Messages
- **Unsent messages** stay in the chat with an "Unsent" label, also those unsent while you were offline, with their own history.
- **Ghost mode** in one place, with a ghost badge on the DM button while it is on Hide online status also covers the first seconds after Instagram starts.
- Exact active times, message alerts, pins on your phone only, chat sounds, ask before calling, translate, jump to the first message, unsend multiple and chat export.

### Downloads, Media Center and History
- **Download buttons** on feed posts, Reels and Stories (optional), select posts on a profile, and a progress notification with Retry.
- **Media Center**: everything InstaEclipse downloaded in one place, with who posted it and when, collections, a locked folder and a mini player.
- **Instants**: keep the Instants you open, swipe through them, zoom and save.
- **History**: a list on your phone of posts, Reels, stories, highlights and profiles you looked at.

### Feed, Reels and profiles
- Home on Following, full screen Home, hide Repost and Save, tap to pause, hide suggestions between stories.
- Reels: always visible seek bar, Reels quality and data saver, resume where you left off.
- **Analyzer**: your followers and following over time, who's new, who left and who doesn't follow back, with a 14-day chart. It only notes what Instagram already shows you, and it stays on your phone.
- **Focus schedule** and **Reels limit**: only messages at the times you pick, and Reels close after a number of Reels or minutes.
- "Follows you" on profiles, copy username, and normal brightness for HDR videos.

### Safer
- Names, chat titles and ids are kept out of the log, so it is safer to share. Still look through it first.
- An app lock needs a passcode before it can go on, and turning it off needs the passcode.
- The patcher checks that every part of the Instagram you picked was made by Meta, and refuses a file made to fill your storage.
- Another app can't pose as InstaEclipse to read or change your settings.
- Downloaded looks and updates are checked before they are used.
- The raw crash file, which can hold private data, is only saved when you allow it, for one report at a time.

## 0.8.3

Earlier versions were announced in the [Telegram channel](https://t.me/Eclipse_mods_a).
