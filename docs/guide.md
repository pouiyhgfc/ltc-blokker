# LTC Blokker: full guide

[← Back to the download](../README.md)

A free Android app that blocks what you choose: apps, 18+ sites, new 18+ apps and endless scrolling. No ads, no account, no server.

**Needs Android 13 or newer.** It does not work on iPhone.

| What it blocks | How |
|---|---|
| **Apps** | You pick which apps stay closed |
| **Scrolling** | Snapchat Spotlight, Snapchat Stories, Instagram Reels, YouTube Shorts. The rest of the app keeps working |
| **18+ sites** | A list of more than 630,000 sites, plus a check of your searches in 151 languages and of the words on the page |
| **New 18+ apps** | Looks up the age rating in the Play Store. Apps rated 18+ stay closed |
| **Your own sites** | Add them in the app, or share a page from your browser to LTC Blokker |

You can also turn on a **lock**: then turning something off takes 1 hour, 24 hours, 3 days or your own number of days. Or make it permanent.

**Islamic reminders:** the block screen shows a short verse, hadith or saying of Ibn al-Qayyim, in Arabic and English and with its source. You can turn this off.

## Contents

1. [Install](#1-install)
2. [Turn on blocking](#2-turn-on-blocking)
3. [Keep it running: settings per phone brand](#3-keep-it-running-settings-per-phone-brand)
4. [Private DNS](#4-private-dns-recommended)
5. [Choose what to block](#5-choose-what-to-block)
6. [Turn on the lock](#6-turn-on-the-lock-last)
7. [Automatic repair](#7-automatic-repair-optional)
8. [Problems and limits](#problems)

## 1. Install

1. On your phone, download [LTC-Blokker.apk](https://github.com/pouiyhgfc/ltc-blokker/releases/latest/download/LTC-Blokker.apk).
2. Open the file. If your phone asks, allow your browser or file manager to install apps.
3. Tap **Install**. If Play Protect shows a warning, read it and decide for yourself: the app is not in the Play Store, and it asks for a powerful permission (see [Privacy](#privacy)).

### Updates

When there's a new version, a line appears at the top the next time you open the app. Tap **View** and then **Update**. Your blocks, settings and lock stay. The first time, Android asks whether LTC Blokker may install apps: allow it, go back and tap **Update** again.

Your version is at the bottom of the main screen, with the button **Check for updates**. Version 0.5.7 and older can't do this yet: install the new version once from the download link, over the old one.

## 2. Turn on blocking

Open LTC Blokker. The card at the top takes you through every step. The first one matters most:

1. Tap **Turn on**. Your phone opens **Accessibility**.
2. Open **Downloaded apps** (also called *Installed apps* or *Installed services*) and choose **LTC Blokker**.
3. Turn it on.

**Is it greyed out, or do you see "Restricted setting"?** Android does this for apps from outside the Play Store.

1. Try to turn it on once, so that Android shows the message.
2. Go to **Settings > Apps > LTC Blokker**.
3. Tap the three dots at the top right and choose **Allow restricted settings**. On some Samsung phones it is not in that menu but lower on the same page.
4. Go back to Accessibility and turn LTC Blokker on.

## 3. Keep it running: settings per phone brand

Many phones stop apps in the background to save battery. Then the blocker stops too. On every phone, first do this:

- Allow **Let the app run all the time** when LTC Blokker asks.
- Allow notifications. You then see **Blocker is on**, and you get a warning when it stops.
- In App info, turn off **Pause app activity if unused** (or *Manage app if unused*).

Then open your brand. Names can differ a little per version. Can't find something? Use the search bar in Settings.

<details>
<summary><b>Xiaomi, Redmi, POCO</b> (HyperOS, MIUI)</summary>

1. **Settings > Apps > Manage apps > LTC Blokker**: turn on **Autostart**.
2. On the same page: **Battery saver > No restrictions**.
3. On the same page: turn off **Pause app activity if unused**.
4. Open your recent apps, hold LTC Blokker and tap the **lock**.
5. Don't use **Ultra battery saver**.

</details>

<details>
<summary><b>Samsung</b> (One UI)</summary>

1. **Settings > Battery > Background usage limits** (on older versions: *Battery and device care > Battery*).
2. Open **Never sleeping apps** (or *Never auto sleeping apps*) and add LTC Blokker.
3. On the same page, turn off **Put unused apps to sleep**.
4. **Settings > Apps > LTC Blokker > Battery**: choose **Unrestricted**.

</details>

<details>
<summary><b>Google Pixel, Motorola, Nokia</b> and other phones with plain Android</summary>

1. **Settings > Apps > LTC Blokker > App battery usage** (or *Battery*): choose **Unrestricted**, or allow background usage.

</details>

<details>
<summary><b>OnePlus</b> (OxygenOS)</summary>

1. **Settings > Battery > More settings > App battery management > LTC Blokker**: turn on **Allow background activity** and **Allow auto-launch**.
2. Check this again after a system update. Some versions put it back.

</details>

<details>
<summary><b>OPPO, realme</b> (ColorOS, realme UI)</summary>

1. OPPO: **Settings > App management > Auto-launch**: allow LTC Blokker.
2. OPPO: hold the app icon, then **App info > Battery usage**: allow running in the background.
3. realme: **Settings > Battery > App battery management > LTC Blokker**: allow background activity and auto-launch.
4. Open your recent apps, tap the menu next to LTC Blokker and choose **Lock**.

</details>

<details>
<summary><b>vivo, iQOO</b> (Funtouch OS, OriginOS)</summary>

1. Hold the app icon, then **App info > Battery usage**: choose **Unrestricted**.
2. Search for **Autostart** in Settings and allow LTC Blokker.
3. Open your recent apps, tap the menu next to LTC Blokker and choose **Lock**.
4. Don't use **Ultra battery saver**.

</details>

<details>
<summary><b>Huawei, Honor</b> (EMUI, MagicOS)</summary>

1. **Settings > Battery > App launch**: find LTC Blokker and turn off **Manage automatically**.
2. Turn on all three: **Auto-launch**, **Secondary launch** and **Run in background**.

On a phone without Google, apps that are not in the Play Store stay closed until you allow them in LTC Blokker.

</details>

Is your brand missing, or does it still stop? See [dontkillmyapp.com](https://dontkillmyapp.com).

## 4. Private DNS (recommended)

The app reads the address bar of your browser. Private DNS also covers 18+ sites inside other apps, such as Snapchat and Telegram. It can be on together with a VPN, although some VPN apps use their own DNS instead.

1. In Settings, search for **Private DNS**.
2. Choose the option with a hostname (*Private DNS provider hostname*).
3. Enter `family.cloudflare-dns.com` and save.

Cloudflare then handles the address lookups of your phone. **No internet on hotel or school Wi-Fi?** Some networks block this. Set Private DNS to **Automatic** while you are there. That also works with the lock on, as long as the phone has no working internet.

**Want it stricter?** Turn on **VPN filter** in the app. It covers every browser and app, but you can't use another VPN at the same time. Set Private DNS to **Automatic** if you use it.

## 5. Choose what to block

- **Blocked apps:** tick the apps you want closed.
- **Scrolling:** turn on Spotlight, Stories, Reels or Shorts. *Snapchat Stories* may also close photos in your chats.
- **18+ sites:** on by default. It recognises Chrome, Firefox, Edge, Brave, Opera, Vivaldi and Samsung Internet. Browsers it can't read are blocked until you allow them.
- **Your own sites:** add an address, or share a page from your browser to LTC Blokker and tap **Block**. Is a normal site blocked by mistake? Add it under **Never block as 18+**.

## 6. Turn on the lock (last)

Finish all the steps above first and test the app for a day. The lock also closes the settings pages that can turn off or uninstall the blocker, so you can't reach App info any more.

- **Lock your blocks:** choose how long turning something off takes: 1 hour, 24 hours, 3 days or your own number of days (up to 365). Making it stricter always works right away.
- **Permanent:** you can't turn off or unblock anything you block, now or later. The app asks first when you add something. What you can still do, after 3 days: allow a normal site or new app that was blocked by mistake, and turn off **VPN filter** and **Automatic repair**. Sites and apps that are rated or listed as 18+ stay closed, and so do browsers the app can't read, so allow your own browser first. The only way back is a computer or a factory reset. Try a normal lock for a few days first.
- **Prevent uninstalling:** makes the app a device admin, so it can't be removed right away.

**Want to uninstall?** This works with every lock except the permanent one. Turn off the lock in the app, wait until the time is over, and tap **Apply**. You have 1 day for that, or 7 days with a lock of more than 3 days. Then turn off LTC Blokker under device admin apps in Settings, and uninstall it. Your settings are removed with the app.

The lock recognises settings pages in English and Dutch. In other languages it is easier to get around.

## 7. Automatic repair (optional)

If your phone keeps stopping the blocker, the app can turn itself back on. You need a computer with [adb](https://developer.android.com/tools/releases/platform-tools) once.

1. Show the developer options: **Settings > About phone**, tap **Build number** 7 times. On Xiaomi, tap **OS version** (or *MIUI version*) 7 times.
2. In **Developer options**, turn on **USB debugging**. On Xiaomi, also turn on **USB debugging (Security settings)**. That needs a SIM card and a Mi account.
3. Connect your phone to the computer, allow the connection on your phone, and run:

   ```
   adb shell pm grant nl.ltc.blokker android.permission.WRITE_SECURE_SETTINGS
   ```

4. In the app: **Keep it running > Turn itself back on**.
5. Turn USB debugging off again. The permission stays.

This permission lets the app change protected settings. It only uses it to turn itself back on and to fill in Private DNS. After a **Force stop** you still have to open the app yourself.

## Problems

| Problem | What to do |
|---|---|
| Blocking has stopped, but Accessibility still says On | Turn LTC Blokker off and on again under Accessibility, then check [your brand](#3-keep-it-running-settings-per-phone-brand) |
| Spotlight, Reels or Shorts opens again | The app changed its screens in an update. Open an [issue](https://github.com/pouiyhgfc/ltc-blokker/issues) |
| A new app stays closed | It is rated 18+, or has no rating in the Play Store. Tap **Allow** in LTC Blokker |
| No internet at all | Set Private DNS to **Automatic** |
| A normal site is blocked | Add it under **Your own sites > Never block as 18+** |

**What it can't do**

- Recognise 18+ posts inside apps such as X, Reddit or Telegram.
- Catch every site. A page with only pictures and almost no text can still get through.
- Stop someone who really wants to get around it, for example with a second phone.

So far it has been tested on an emulator with Android 14, not on every brand in this list. Reports are welcome in [Issues](https://github.com/pouiyhgfc/ltc-blokker/issues).

## What stays open
Some pages and searches are about the subject without being 18+. These stay open:

- **Trusted sites** for Islam, research, health and quitting, such as sunnah.com, IslamQA, PubMed and JSTOR. If you block one yourself, your block wins.
- **Searches about the subject**, such as "is porn haram" or "pornography research". Every other word in the search has to be a known, ordinary word, so a good question with an unusual word can still be blocked. Search on the trusted site itself then.

Image and video search, and places where anyone can post, such as Reddit, X and Telegram, never get this exception.

## Islamic reminders

The app has 30 short texts from the Quran, Sahih al-Bukhari, Sahih Muslim, Jami at-Tirmidhi and the books of Ibn al-Qayyim. The Arabic was taken from digital source texts. The English is our own simple rendering of the meaning and has not been checked by a scholar. Found a mistake? Please open an [issue](https://github.com/pouiyhgfc/ltc-blokker/issues). Sources: [herinneringen.md](herinneringen.md) (in Dutch).

Turn them off under **Reminders** in the app.

## Privacy

To block, the app has to see which app or page is open. For that it uses Android's Accessibility permission, which allows an app to read the screen. LTC Blokker checks this **on your phone only**: it saves nothing and sends nothing.

It does go online for four things: the site lists (OISD and HaGeZi), the Play Store page of an app you just installed, a check on GitHub for a new version (at most once a day, and you can turn it off), and, only if you turn on the VPN filter, address lookups at Cloudflare.

## Build it yourself

You need JDK 17 or newer, the Android SDK (platform 37) and Gradle 9.9.4.

```
gradle testDebugUnitTest :app:assembleRelease
```

Your own build has a different signature, so it can't be installed over a release from this page. Uninstall the other one first, which also removes your settings. Technical notes (in Dutch) are in [techniek.md](techniek.md).

## Credits and licence

Built with ideas and parts from [Scrolless](https://github.com/DuarteBarbosaDev/Scrolless), [Curbox](https://github.com/curbox-app/curbox-android), [Nudge](https://github.com/astraedus/nudge) and [SelfLock](https://github.com/EtashTyagi/SelfLock). Site lists: [OISD](https://oisd.nl), [HaGeZi](https://github.com/hagezi/dns-blocklists) and [v2fly](https://github.com/v2fly/domain-list-community). Details are in [referenties.md](referenties.md).

Licence: [GPL-3.0](../LICENSE). If you share a changed version, share its source code too. Font: Figtree (SIL Open Font License). Not affiliated with Snapchat, Instagram, YouTube, Google or Cloudflare.
