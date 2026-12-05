# Nova Music (Android)

Features
- Discord login (Supabase Auth)
- Jamendo se licensed songs search + stream (koi ads nahi)
- Premium: songs download -> bina internet play, public playlists
- Free: streaming + sirf 1 private playlist (limit owner badal sakta hai)
- Owner panel: users ko premium do/hatao, ban/unban, owner banao, maintenance mode, announcement, downloads on/off, free playlist limit

## Setup (10 min)
1. https://supabase.com par project banao.
2. SQL Editor me `supabase/schema.sql` paste karke Run karo.
3. Discord Developer Portal (discord.com/developers/applications) -> New Application -> OAuth2:
   - Redirect URL: `https://<project>.supabase.co/auth/v1/callback`
   - Client ID + Secret copy karo.
4. Supabase -> Authentication -> Providers -> Discord: enable, Client ID/Secret paste.
   Authentication -> URL Configuration -> Redirect URLs me add karo: `legacymusic://login`
5. https://devportal.jamendo.com se free client_id lo.
6. `app/src/main/java/com/legacy/music/Config.kt` me 3 values bharo (Supabase URL, anon key, Jamendo id).
7. Android Studio me folder open karo -> Gradle sync -> Run.
8. Pehli baar Discord se login karo, phir Supabase SQL Editor me:
   `update profiles set role = 'owner' where discord_name = 'TUMHARA_DISCORD_NAME';`
   App me You tab -> Owner panel dikhega.

## Notes
- Premium check + playlist rules (free = 1 private playlist) database me enforce hote hain.
- Downloads/maintenance wale checks app ke andar hain; modified (rooted) app unhe bypass kar sakta hai.
- Jamendo ke tracks CC license ke hain. Agar paid premium bechna hai to Jamendo ki commercial/licensing terms check karo.
- Ye project compile-test nahi hua; Gradle sync me version error aaye to bhej do.
