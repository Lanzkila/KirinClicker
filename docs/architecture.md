# KirinClicker — Architecture and Technical Decisions

Tarikh: 2026-12-07

Dokumen ini merekodkan keputusan teknikal bagi kerja dalam branch `dev/foundation-accessibility-fix`. Ia menerangkan implementasi semasa dan perkara yang masih memerlukan ujian; ia bukan pengesahan bahawa semua fungsi telah lulus pada peranti sebenar.

## 1. Pembahagian package

- `app/` mengandungi Android entry point dan integrasi platform, termasuk `MainActivity`, `AccessibilityService` serta pembacaan permission sistem.
- `core/automation/` menyimpan model dan preference key yang digunakan bersama oleh servis Android dan skrin Auto Clicker. UI feature tidak menjadi sumber kelas yang perlu diimport oleh platform service.
- `core/ui/` menyimpan theme dan reusable Material 3 components.
- `core/navigation/` menguruskan bottom navigation.
- `feature/autoclicker/`, `feature/clickergame/` dan `feature/settings/` menyimpan UI serta logik khusus setiap feature.

Shared preference keys sedia ada dikekalkan: `interval`, `score` dan `power`. Key baharu untuk konfigurasi Auto Clicker ialah `tap_position`, `panel_x` dan `panel_y`.

## 2. Accessibility status

Tiga status dibaca secara berasingan:

1. **Enabled** — master switch Accessibility aktif dan service dikenal pasti melalui `Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES` atau `AccessibilityManager`.
2. **Connected** — servis telah menerima `onServiceConnected()` dan heartbeat proses masih segar.
3. **Overlay granted** — `Settings.canDrawOverlays()` mengesahkan kebenaran floating window.

Heartbeat menggunakan `SystemClock.elapsedRealtime()`, dihantar setiap 4 saat dan dianggap luput selepas 15 saat. Masa monotonic dipilih supaya perubahan jam/tarikh pengguna tidak menjadikan servis tersalah dikesan hidup atau mati. Status tersimpan dalam SharedPreferences tidak pernah digunakan sebagai bukti bahawa servis masih connected.

Privacy/Accessibility approval dan overlay permission kekal di bawah kawalan Android/HiOS. Aplikasi hanya menunjukkan status dan membuka halaman Settings; ia tidak cuba memintas atau meluluskan permission.

## 3. Tap engine

- Interval diterima dalam julat 100–3000 ms.
- Tempoh stroke semasa ialah 45 ms.
- `TapPosition` menggunakan sembilan titik relatif (10%, 50%, 90%) supaya konfigurasi menyesuaikan diri kepada saiz display semasa.
- Tap seterusnya hanya dijadualkan selepas callback gesture sebelumnya berjaya. Ini mengelakkan gesture loop bertindih.
- Generation token dan penghapusan callback menghalang callback lama daripada menjadualkan tap baharu selepas Stop.
- Gesture yang telah diserahkan kepada Android mungkin sempat diselesaikan; API dispatch gesture melaporkan hasil melalui callback, tetapi implementasi ini tidak mendakwa boleh menarik balik gesture yang telah dihantar.
- Floating panel menyokong Start, Stop, Hide, drag dan penyimpanan posisi. Kegagalan semasa pemasangan panel cuba membersihkan view yang telah dilampirkan.

Koordinat relatif belum dianggap disahkan pada semua peranti: inset sistem, cut-out, multi-window dan orientasi perlu diuji pada peranti sebenar.

## 4. Clicker Game

`ClickerGameState` ialah state immutable yang mengawal coin, tap power, level, progress, harga upgrade dan validasi. Nilai tersimpan yang negatif atau tidak sah disanitasi semasa pemulihan. Tap dan upgrade menolak operasi yang boleh menghasilkan overflow atau baki coin negatif. Reset meminta pengesahan pengguna.

Data kekal menggunakan SharedPreferences sedia ada (`score` dan `power`) supaya data lama tidak hilang akibat pertukaran format. Pengesahan pemulihan selepas process death masih memerlukan ujian Android/device.

## 5. UI

UI menggunakan Material 3 dengan theme cerah/gelap yang disimpan secara lokal. Bottom navigation menyediakan Auto, Game dan Settings. Android Back dari halaman sekunder kembali ke Auto. Skala font, tablet, landscape dan accessibility semantics masih perlu diuji.

## 6. CI dan release

CI menjalankan Android Lint, JVM unit tests serta Debug, Release dan Pre-release builds. Release workflows menggunakan versi action GitHub yang lebih baharu, dan Stable workflow menyemak tandatangan APK berbanding certificate daripada keystore yang dikonfigurasi.

Sebelum Stable:
- pastikan CI baharu lulus;
- sediakan release notes yang sepadan dengan versi;
- sahkan secret dan keystore produksi melalui workflow sebenar;
- sahkan APK signer, checksum dan metadata;
- lengkapkan ujian pemasangan dan peranti sebenar.

## 7. Belum disahkan

- Sambungan service semasa dialog Privacy/Accessibility TECNO/HiOS.
- Permission ditarik balik, app process dihentikan, servis reconnect dan battery optimization OEM.
- Ketepatan tap untuk resolusi, inset, status/navigation bar, cut-out dan rotation.
- Drag/hide/recreate overlay berulang tanpa leak.
- Persistensi Clicker Game selepas force-stop/reboot dan migrasi data versi lama.
- Responsif UI pada telefon kecil, tablet, landscape dan font scaling.
- Production keystore, stable release notes dan stable publish.
- CI terkini mesti hijau; run yang dibatalkan atau gagal mengambil dependency tidak dianggap lulus.
