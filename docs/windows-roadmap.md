# KirinClicker for Windows — Development Roadmap

Tarikh disediakan: 2026-12-07  
Repositori: https://github.com/Lanzkila/KirinClicker  
Workspace aplikasi Windows: `windows/`  
Dokumen arahan Windows: `docs/windows-development-guide.md`

## Tujuan dan skop

Membangunkan edisi KirinClicker untuk PC dan laptop Windows dalam repositori yang sama, tetapi sebagai aplikasi desktop yang berasingan daripada aplikasi Android.

Sasaran fungsi utama ialah:
- Auto Clicker desktop dengan kawalan Start, Pause/Resume dan Stop.
- Pilihan klik mouse, interval, koordinat dan sasaran window.
- Floating control panel desktop.
- Penyimpanan tetapan dan profil secara lokal.
- Clicker Game sebagai ciri berasingan, selari dengan tujuan aplikasi Android.
- UI desktop yang sesuai untuk mouse, keyboard, resolusi besar dan multi-monitor.

Edisi Windows tidak diwajibkan meniru mekanisme Android. Windows mempunyai model input, permission, lifecycle, window management dan packaging tersendiri. Semua perbezaan platform perlu didokumenkan dan diuji.

## Peraturan status

- [TODO] Belum dimulakan.
- [WIP] Sedang dibina atau diuji.
- [DONE] Siap dan ujian berkaitan lulus.

Jangan menandakan fasa [DONE] hanya kerana kod berjaya compile. Ujian interaksi Windows, keselamatan input, penyimpanan data dan pemasangan mesti lulus mengikut fasa.

## Status keseluruhan
Status: [TODO]

Windows workspace dan dokumen perancangan telah diwujudkan. Aplikasi Windows sebenar belum dibina.

---

# FASA W0 — Scope, Requirements dan Feasibility
Status: [TODO]

## Keperluan produk
- [TODO] Tetapkan Windows minimum yang akan disokong berdasarkan sasaran PC/laptop dan sokongan sistem semasa.
- [TODO] Bezakan fungsi yang perlu setara Android dengan fungsi yang khusus desktop.
- [TODO] Tetapkan keperluan Auto Clicker: left/right/middle click, interval, click duration dan jumlah ulangan.
- [TODO] Tetapkan keperluan koordinat skrin, koordinat relatif window dan pemilihan window sasaran.
- [TODO] Tentukan tingkah laku apabila window sasaran diminimumkan, tidak aktif, berpindah monitor atau ditutup.
- [TODO] Tetapkan fungsi Clicker Game yang akan dibawa ke edisi desktop.
- [TODO] Tentukan sama ada aplikasi perlu portable, installer atau kedua-duanya.

## Penilaian teknologi
- [TODO] Bandingkan stack Windows native yang sesuai, termasuk pilihan UI, input API, accessibility, testing dan deployment.
- [TODO] Pilih framework berdasarkan kestabilan, saiz aplikasi, penggunaan memori, accessibility dan kemudahan penyelenggaraan.
- [TODO] Tetapkan versi SDK/toolchain dan dokumentasikan sebab pemilihan.
- [TODO] Pastikan stack Windows tidak memerlukan perubahan pada Android Gradle project.
- [TODO] Tentukan strategi perkongsian model data atau format konfigurasi tanpa memaksa perkongsian kod platform yang tidak sesuai.

## Risiko dan sekatan sistem
- [TODO] Dokumentasikan had input injection Windows, aplikasi elevated, secure desktop dan protected window.
- [TODO] Tentukan cara aplikasi menerangkan kepada pengguna apabila Windows menolak input.
- [TODO] Jangan cuba memintas UAC, secure desktop, anti-cheat, perlindungan aplikasi atau kawalan keselamatan Windows.
- [TODO] Tentukan polisi privasi: tiada screen recording, keylogging atau pengumpulan aktiviti pengguna secara senyap.

Kriteria selesai: skop, platform minimum, framework, reka bentuk input dan strategi packaging dipilih serta direkodkan sebelum source code utama dibina.

---

# FASA W1 — Windows Workspace Foundation
Status: [TODO]

## Struktur projek
- [TODO] Sediakan project solution dan source di bawah `windows/src/`.
- [TODO] Sediakan test project di bawah `windows/tests/`.
- [TODO] Sediakan installer/packaging workspace di bawah `windows/packaging/`.
- [TODO] Pisahkan UI, application state, automation engine, storage dan platform interop.
- [TODO] Tetapkan naming, namespace, folder, dependency rules dan coding conventions.
- [TODO] Sediakan konfigurasi Debug dan Release yang konsisten.
- [TODO] Pastikan Android build kekal bebas daripada dependency Windows.

## Developer workflow
- [TODO] Sediakan arahan build, test, lint/analyzer dan run untuk Windows.
- [TODO] Sediakan Windows CI workflow berasingan menggunakan runner Windows.
- [TODO] Pastikan workflow Android sedia ada tidak berubah akibat trigger Windows.
- [TODO] Rekod output executable dan artifact build tanpa memasukkan signing key ke repository.

Kriteria selesai: Windows solution boleh dibuka, dibina dan diuji secara berasingan; Android CI kekal berfungsi.

---

# FASA W2 — Desktop Auto Clicker Engine
Status: [TODO]

## Input engine
- [TODO] Reka input abstraction yang memisahkan logik clicker daripada Windows API.
- [TODO] Implementasi mouse click menggunakan API Windows yang sesuai dan didokumenkan.
- [TODO] Sokong pilihan left, right dan middle click jika disahkan stabil.
- [TODO] Sediakan interval minimum/maksimum yang selamat serta validasi input.
- [TODO] Sediakan bilangan ulangan atau mod berterusan dengan had dan kawalan Stop.
- [TODO] Gunakan cancellation/state token supaya Stop serta-merta menghentikan penjadualan click seterusnya.
- [TODO] Pastikan tidak berlaku click bertindih, loop berganda atau callback selepas aplikasi ditutup.
- [TODO] Kendalikan API error, window tidak tersedia dan input yang ditolak tanpa crash.
- [TODO] Sediakan hotkey Start/Pause/Stop yang boleh diubah dan didaftarkan/dibatalkan dengan lifecycle yang betul.

## Koordinat dan sasaran
- [TODO] Sokong koordinat desktop dan pemetaan koordinat relatif kepada window sasaran.
- [TODO] Uji DPI scaling, resolusi berlainan, multi-monitor dan monitor dengan scaling berbeza.
- [TODO] Uji perubahan saiz/posisi window, minimized window dan perubahan display topology.
- [TODO] Sediakan pemilihan sasaran window yang jelas dan tidak mengaktifkan sasaran secara senyap.
- [TODO] Tentukan tingkah laku apabila window sasaran hilang atau tidak lagi boleh menerima input.

## Keselamatan dan kawalan
- [TODO] Jangan jalankan input pada secure desktop/UAC prompt atau cuba mengatasi privilege boundary.
- [TODO] Jangan bypass anti-cheat, protected application atau mekanisme keselamatan pihak ketiga.
- [TODO] Paparkan status engine dan sebab operasi dihentikan.
- [TODO] Pastikan pengguna sentiasa boleh menghentikan clicker melalui UI dan hotkey yang didokumenkan.

Kriteria selesai: engine stabil, Stop boleh dipercayai, tiada click berlebihan selepas berhenti dan koordinat konsisten dalam konfigurasi paparan yang disokong.

---

# FASA W3 — Floating Control Panel dan Desktop UX
Status: [TODO]

## Control panel
- [TODO] Bina floating panel yang boleh drag, hide/show dan kekal di atas window biasa apabila dibenarkan Windows.
- [TODO] Simpan kedudukan dan saiz panel secara lokal.
- [TODO] Pulihkan panel dalam sempadan monitor yang sah selepas resolusi atau susunan monitor berubah.
- [TODO] Pastikan panel tidak mencuri focus tanpa sebab.
- [TODO] Sediakan akses kepada Start, Pause/Resume, Stop dan status engine.
- [TODO] Elakkan duplicate panel, window leak dan event handler yang tertinggal.

## Pengalaman desktop
- [TODO] Reka layout untuk mouse dan keyboard, bukan sekadar membesarkan UI Android.
- [TODO] Sokong keyboard navigation, focus visual, high contrast dan text scaling yang munasabah.
- [TODO] Pastikan layout berfungsi pada laptop kecil, desktop besar dan multi-monitor.
- [TODO] Sediakan confirmation untuk tindakan yang boleh menghilangkan profil atau konfigurasi.

Kriteria selesai: panel kekal responsif, tidak mengganggu aplikasi sasaran dan pulih dengan betul selepas perubahan paparan.

---

# FASA W4 — Settings, Profiles dan Local Storage
Status: [TODO]

## Settings
- [TODO] Simpan interval, click type, hotkey, koordinat dan tetapan panel.
- [TODO] Sediakan validation serta default yang selamat untuk data kosong atau rosak.
- [TODO] Gunakan storan lokal Windows yang sesuai dan jangan simpan rahsia yang tidak diperlukan.
- [TODO] Sediakan versi schema dan strategi migrasi apabila format settings berubah.

## Profiles
- [TODO] Reka profil berasingan bagi konfigurasi Auto Clicker.
- [TODO] Sediakan create, rename, duplicate, delete dan switch profile.
- [TODO] Sediakan import/export dengan validasi format, saiz dan kandungan.
- [TODO] Pastikan import tidak menimpa profil sedia ada tanpa confirmation.
- [TODO] Kekalkan tetapan pengguna ketika aplikasi dikemas kini.

Kriteria selesai: settings dan profil dipulihkan dengan betul, data rosak dikendalikan dan import/export tidak menyebabkan kehilangan data senyap.

---

# FASA W5 — Clicker Game Desktop
Status: [TODO]

## Game logic
- [TODO] Port konsep coin, tap power, upgrade, level dan progress ke model state yang diuji secara berasingan.
- [TODO] Pastikan transaksi upgrade atomik dan nilai tidak negatif.
- [TODO] Cegah integer overflow dan data save yang tidak sah.
- [TODO] Tetapkan reset confirmation dan penyimpanan progress lokal.
- [TODO] Tentukan sama ada format save perlu serasi dengan Android; jangan mendakwa cross-device sync jika tiada sistem sync.

## UI dan persistence
- [TODO] Reka halaman Game yang sesuai dengan desktop.
- [TODO] Pastikan input mouse/keyboard tidak menyebabkan double action.
- [TODO] Uji simpan/pulih selepas restart, crash dan upgrade aplikasi.
- [TODO] Tambah regression test bagi ekonomi dan progression.

Kriteria selesai: gameplay dan progress stabil serta tidak mengubah data Android secara tidak sengaja.

---

# FASA W6 — UI Consistency dan Accessibility
Status: [TODO]

- [TODO] Tetapkan identiti visual KirinClicker yang selari dengan Android tetapi native kepada Windows.
- [TODO] Sediakan navigation Auto Clicker, Game dan Settings.
- [TODO] Seragamkan label, istilah, icon, warna status dan mesej ralat.
- [TODO] Uji keyboard-only navigation dan screen reader Windows yang disokong.
- [TODO] Pastikan focus order, accessible name, contrast dan scaling dipenuhi.
- [TODO] Sediakan empty, loading, error, permission dan disconnected states.
- [TODO] Pastikan UI tidak freeze semasa click engine aktif atau semasa operasi storage.

Kriteria selesai: UI konsisten, boleh digunakan dengan keyboard/accessibility tools dan tidak mengganggu thread input.

---

# FASA W7 — Automated QA, Security dan Performance
Status: [TODO]

## Automated tests
- [TODO] Unit test interval validation, scheduling, cancellation dan state transition.
- [TODO] Unit test coordinate transform, DPI scaling dan multi-monitor mapping.
- [TODO] Unit test settings/profile serialization, migration dan corrupted data.
- [TODO] Unit test Clicker Game economy, upgrade, reset dan overflow.
- [TODO] Integration test hotkey registration/unregistration dan input engine melalui test abstraction.
- [TODO] Tambah regression test untuk setiap bug yang dibaiki.

## Manual verification
- [TODO] Uji Windows minimum yang dipilih pada mesin fizikal.
- [TODO] Uji laptop touchpad, mouse luaran, keyboard dan multi-monitor.
- [TODO] Uji sleep/resume, lock/unlock, log out dan process termination.
- [TODO] Uji aplikasi sasaran biasa serta keadaan privilege yang berbeza tanpa cubaan bypass.
- [TODO] Semak CPU, RAM, startup time, input latency dan penggunaan bateri laptop.
- [TODO] Semak crash, hang, race condition dan resource leak.

Kriteria selesai: semua ujian wajib lulus dan isu Critical/High ditutup atau mempunyai keputusan skop yang didokumenkan.

---

# FASA W8 — Packaging, Signing dan Release
Status: [TODO]

## Packaging
- [TODO] Pilih format distribution berdasarkan hasil Fasa W0: MSIX, installer tradisional atau portable.
- [TODO] Sediakan install, upgrade, repair dan uninstall workflow.
- [TODO] Pastikan settings pengguna tidak dipadam tanpa arahan semasa uninstall/update.
- [TODO] Sediakan application identity, icon, version resource dan metadata.
- [TODO] Nilai keperluan code signing, sijil dan SmartScreen reputation.
- [TODO] Jangan masukkan certificate/private key ke repository atau log CI.

## Release workflow
- [TODO] Tambah workflow Windows CI/release yang berasingan daripada Android.
- [TODO] Jalankan analyzer, tests dan Release build sebelum packaging.
- [TODO] Hasilkan checksum dan manifest versi.
- [TODO] Sediakan Windows pre-release untuk ujian sebelum Stable.
- [TODO] Sediakan release notes Windows di bawah docs atau release-notes yang ditetapkan.
- [TODO] Pastikan Windows release tidak memicu Android release secara tidak sengaja.

Kriteria selesai: installer/executable boleh dipasang, dikemas kini dan dibuang pada mesin ujian; signature dan checksum disahkan mengikut saluran release.

---

# FASA W9 — Final Cleanup dan Windows Release Gate
Status: [TODO]

- [TODO] Audit dead code, import, dependency, asset dan resource tidak digunakan.
- [TODO] Bersihkan debug log, temporary file dan konfigurasi pembangunan.
- [TODO] Selesaikan analyzer warning dan isu security.
- [TODO] Semak permission, API usage, version metadata dan packaging manifest.
- [TODO] Jalankan semula semua unit, integration dan manual tests.
- [TODO] Uji pemasangan bersih dan kemas kini dari versi sebelumnya.
- [TODO] Sahkan fail executable dan installer yang akan diterbitkan adalah fail hasil build yang diuji.
- [TODO] Semak workflow Windows serta release notes.
- [TODO] Rekod tag, commit, checksum, artifact dan isu yang diketahui.
- [TODO] Hanya terbitkan Stable selepas semua release gate lulus.

Kriteria selesai: Windows release telah diuji pada mesin sasaran, tiada isu Critical/High terbuka dan semua artifact boleh disahkan.

---

## Polisi hubungan Android dan Windows

1. Android kekal di root app Gradle sedia ada.
2. Semua source aplikasi desktop Windows berada di bawah `windows/`.
3. Roadmap dan arahan Windows disimpan di `docs/windows-roadmap.md` dan `docs/windows-development-guide.md`.
4. Windows menggunakan build/test/release workflow tersendiri.
5. Jangan pindahkan atau mengubah Android source semata-mata untuk memaksa perkongsian implementation dengan Windows.
6. Format data boleh dikongsi hanya selepas schema, validation dan migrasi ditentukan.
7. Setiap platform mempunyai ujian dan release gate sendiri.
8. PR dan merge dibuat selepas skop platform berkenaan siap serta disahkan; jangan campurkan Windows yang belum diuji ke dalam Stable Android.
