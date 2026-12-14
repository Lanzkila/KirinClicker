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
Status: [WIP]

Aplikasi Windows preview kini mempunyai source WPF untuk Auto Clicker, floating control panel, Clicker Game dan local JSON settings. Windows CI PR run #39 telah lulus: 16/16 unit tests, publish `win-x64` self-contained dan upload artifact berjaya. Ujian interaksi manual pada PC Windows sebenar, installer/signing dan ciri lanjutan masih belum selesai; aplikasi belum dianggap stabil atau release-ready.

---

# FASA W0 — Scope, Requirements dan Feasibility
Status: [WIP]

## Keperluan produk
- [WIP] Sasaran preview pertama ditetapkan kepada Windows 11 x64; Windows 10 dan edisi lain belum diisytiharkan disokong.
- [TODO] Bezakan fungsi yang perlu setara Android dengan fungsi yang khusus desktop.
- [WIP] Skop preview merangkumi left/right/middle click, interval 50–60,000 ms, current cursor dan fixed screen point; click duration serta jumlah ulangan belum disediakan.
- [TODO] Tetapkan keperluan koordinat skrin, koordinat relatif window dan pemilihan window sasaran.
- [TODO] Tentukan tingkah laku apabila window sasaran diminimumkan, tidak aktif, berpindah monitor atau ditutup.
- [TODO] Tetapkan fungsi Clicker Game yang akan dibawa ke edisi desktop.
- [TODO] Tentukan sama ada aplikasi perlu portable, installer atau kedua-duanya.

## Penilaian teknologi
- [DONE] Bandingkan pilihan framework desktop dan rekod keputusan awal dalam ADR-0001.
- [DONE] Pilih C# + WPF untuk UI desktop dan .NET 10 LTS sebagai target framework awal.
- [DONE] Rekod .NET 10 LTS, WPF dan Win32 input decision di `docs/windows/architecture-decisions/ADR-0001-wpf-dotnet10.md`.
- [DONE] Windows source, tests dan CI dipisahkan di bawah `windows/` dan workflow Windows; CI Windows dan Android berjalan secara berasingan dan kedua-duanya lulus pada PR yang sama.
- [TODO] Tentukan strategi perkongsian model data atau format konfigurasi tanpa memaksa perkongsian kod platform yang tidak sesuai.

## Risiko dan sekatan sistem
- [WIP] Dokumentasikan `SendInput`, UIPI dan sekatan elevated/protected target dalam ADR-0001 serta development guide.
- [WIP] UI memaparkan ralat apabila Windows menolak input; perlu disahkan pada mesin Windows sebenar.
- [TODO] Jangan cuba memintas UAC, secure desktop, anti-cheat, perlindungan aplikasi atau kawalan keselamatan Windows.
- [TODO] Tentukan polisi privasi: tiada screen recording, keylogging atau pengumpulan aktiviti pengguna secara senyap.

Kriteria selesai: skop, platform minimum, framework, reka bentuk input dan strategi packaging dipilih serta direkodkan sebelum source code utama dibina.

---

# FASA W1 — Windows Workspace Foundation
Status: [WIP]

## Struktur projek
- [DONE] Sediakan Visual Studio solution dan WPF source di bawah `windows/src/`; Windows CI berjaya compile dan publish projek WPF.
- [DONE] Sediakan xUnit test project di bawah `windows/tests/`; Windows CI lulus 16/16 unit tests.
- [TODO] Sediakan installer/packaging workspace apabila format distribution dipilih.
- [WIP] Pisahkan WPF UI, ViewModel, Automation, Game, Storage dan Win32 interop dalam project Windows.
- [TODO] Tetapkan naming, namespace, folder, dependency rules dan coding conventions.
- [TODO] Sediakan konfigurasi Debug dan Release yang konsisten.
- [TODO] Pastikan Android build kekal bebas daripada dependency Windows.

## Developer workflow
- [DONE] Tambah command restore/build/test/run/publish dalam README Windows dan development guide; restore, test dan publish telah disahkan pada Windows runner.
- [DONE] Tambah `.github/workflows/windows-ci.yml` dengan `windows-latest`, .NET 10, unit test dan publish preview; PR run #39 lulus.
- [DONE] Windows workflow menggunakan path filter Windows/docs sahaja; Windows CI dan Android CI kedua-duanya lulus pada PR run masing-masing.
- [TODO] Rekod output executable dan artifact build tanpa memasukkan signing key ke repository.

Kriteria selesai: Windows solution boleh dibuka, dibina dan diuji secara berasingan; Android CI kekal berfungsi.

---

# FASA W2 — Desktop Auto Clicker Engine
Status: [WIP]

## Input engine
- [DONE] Tambah `IClickInput` abstraction dan `ClickEngine`; Windows build dan unit test lifecycle lulus dalam CI.
- [WIP] Implementasi native `SendInput` untuk pasangan down/up bagi butang mouse; belum diuji pada Windows fizikal.
- [WIP] Sediakan pilihan left, right dan middle click; runtime verification masih menunggu.
- [DONE] Validasi interval 50–60,000 ms dilaksanakan dalam `ClickSettings`; boundary tests lulus dalam Windows CI.
- [WIP] Sediakan mod berterusan dengan Stop; mod bilangan ulangan belum disediakan.
- [DONE] `ClickEngine` menggunakan `CancellationToken`, resume signal dan satu runner; ujian cancellation, Pause/Resume dan Stop lulus dalam Windows CI.
- [TODO] Pastikan tidak berlaku click bertindih, loop berganda atau callback selepas aplikasi ditutup.
- [WIP] Native input exception ditangkap oleh engine dan disampaikan ke UI; target-window selection belum dibina.
- [TODO] Tambah global hotkey Start/Pause/Stop selepas engine asas stabil.

## Koordinat dan sasaran
- [WIP] Sokong current cursor dan fixed screen coordinates menggunakan `GetCursorPos`/`SetCursorPos`; window-relative coordinate belum disediakan.
- [TODO] Uji DPI scaling, resolusi berlainan, multi-monitor dan monitor dengan scaling berbeza pada Windows machines.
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
Status: [WIP]

## Control panel
- [WIP] Bina floating panel always-on-top yang boleh drag dan ditutup; Hide/show serta persistent position belum disediakan.
- [TODO] Simpan kedudukan dan saiz panel secara lokal.
- [TODO] Pulihkan panel dalam sempadan monitor yang sah selepas resolusi atau susunan monitor berubah.
- [TODO] Pastikan panel tidak mencuri focus tanpa sebab.
- [WIP] Floating panel menghubungkan Start, Pause, Resume, Stop dan status engine kepada view model yang sama.
- [TODO] Elakkan duplicate panel, window leak dan event handler yang tertinggal.

## Pengalaman desktop
- [WIP] Bina UI desktop WPF untuk mouse/keyboard dan resolusi PC; keyboard-only/accessibility audit masih TODO.
- [TODO] Sokong keyboard navigation, focus visual, high contrast dan text scaling yang munasabah.
- [TODO] Pastikan layout berfungsi pada laptop kecil, desktop besar dan multi-monitor.
- [TODO] Sediakan confirmation untuk tindakan yang boleh menghilangkan profil atau konfigurasi.

Kriteria selesai: panel kekal responsif, tidak mengganggu aplikasi sasaran dan pulih dengan betul selepas perubahan paparan.

---

# FASA W4 — Settings, Profiles dan Local Storage
Status: [WIP]

## Settings
- [WIP] Simpan interval, click type, fixed-position setting dan koordinat dalam JSON lokal; hotkey dan posisi panel belum disimpan.
- [TODO] Sediakan validation serta default yang selamat untuk data kosong atau rosak.
- [DONE] Gunakan `%LOCALAPPDATA%\KirinClicker\windows-settings.json` tanpa credential; round-trip dan corrupted-file preservation tests lulus dalam Windows CI.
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
Status: [WIP]

## Game logic
- [DONE] Tambah immutable `ClickerGameState` untuk coins, tap power, upgrade cost, level/progress binding; model tests lulus dalam Windows CI.
- [DONE] Upgrade game menggunakan state replacement atomik serta restore sanitization; unit tests lulus dalam Windows CI.
- [TODO] Cegah integer overflow dan data save yang tidak sah.
- [WIP] Reset confirmation dan local JSON persistence sudah disambungkan dalam ViewModel; UI/runtime test belum dibuat.
- [TODO] Tentukan sama ada format save perlu serasi dengan Android; jangan mendakwa cross-device sync jika tiada sistem sync.

## UI dan persistence
- [TODO] Reka halaman Game yang sesuai dengan desktop.
- [TODO] Pastikan input mouse/keyboard tidak menyebabkan double action.
- [TODO] Uji simpan/pulih selepas restart, crash dan upgrade aplikasi.
- [TODO] Tambah regression test bagi ekonomi dan progression.

Kriteria selesai: gameplay dan progress stabil serta tidak mengubah data Android secara tidak sengaja.

---

# FASA W6 — UI Consistency dan Accessibility
Status: [WIP]

- [WIP] Tetapkan identiti visual KirinClicker yang selari dengan Android tetapi native kepada Windows; warna gelap, card dan accent theme telah dibuat.
- [WIP] Sediakan navigation tab Auto Clicker, Clicker Game dan Settings dalam WPF.
- [WIP] Seragamkan label, warna status dan mesej ralat untuk fungsi preview.
- [TODO] Uji keyboard-only navigation dan screen reader Windows yang disokong.
- [TODO] Pastikan focus order, accessible name, contrast dan scaling dipenuhi.
- [WIP] Paparkan loading, engine state dan error status; empty state serta state window/permission tambahan belum ada.
- [TODO] Pastikan UI tidak freeze semasa click engine aktif atau semasa operasi storage.

Kriteria selesai: UI konsisten, boleh digunakan dengan keyboard/accessibility tools dan tidak mengganggu thread input.

---

# FASA W7 — Automated QA, Security dan Performance
Status: [WIP]

## Automated tests
- [DONE] Tambah unit test interval validation, Start/Stop, Pause/Resume dan cancellation; Windows CI run #39 lulus.
- [TODO] Unit test coordinate transform, DPI scaling dan multi-monitor mapping.
- [DONE] Tambah round-trip storage test dan corrupted-file preservation test; kedua-duanya lulus. Schema migration dan profile tests belum dibuat.
- [DONE] Tambah tests coin tap, upgrade atomicity, sanitation dan overflow; semua game model tests lulus dalam Windows CI. UI/runtime reset tests belum dibuat.
- [TODO] Integration test hotkey registration/unregistration dan input engine melalui test abstraction.
- [DONE] Sediakan test project dan regression test awal; Windows CI run #39 melaporkan 16/16 test lulus. Test coverage lanjutan masih diperlukan.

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
Status: [WIP]

## Packaging
- [TODO] Pilih format distribution berdasarkan hasil Fasa W0: MSIX, installer tradisional atau portable.
- [TODO] Sediakan install, upgrade, repair dan uninstall workflow.
- [TODO] Pastikan settings pengguna tidak dipadam tanpa arahan semasa uninstall/update.
- [TODO] Sediakan application identity, icon, version resource dan metadata.
- [TODO] Nilai keperluan code signing, sijil dan SmartScreen reputation.
- [TODO] Jangan masukkan certificate/private key ke repository atau log CI.

## Release workflow
- [DONE] Tambah `.github/workflows/windows-ci.yml` yang berasingan; restore, unit test, publish dan artifact upload disahkan pada runner Windows.
- [WIP] Windows CI menjalankan unit tests (16/16) serta publish Release x64 self-contained preview dan upload artifact; analyzer dan release packaging masih TODO.
- [TODO] Hasilkan checksum dan manifest versi.
- [TODO] Sediakan Windows pre-release untuk ujian sebelum Stable.
- [TODO] Sediakan release notes Windows di bawah docs atau release-notes yang ditetapkan.
- [TODO] Pastikan Windows release tidak memicu Android release secara tidak sengaja.

Kriteria selesai: installer/executable boleh dipasang, dikemas kini dan dibuang pada mesin ujian; signature dan checksum disahkan mengikut saluran release.


## Status implementation — 2026-12-07 (dikemas kini selepas CI run #39)

### Windows preview — CI disahkan, manual test masih belum dijalankan
- Project WPF: `windows/src/KirinClicker.WindowsApp/`, target `net10.0-windows`.
- Solution: `windows/KirinClicker.Windows.sln`.
- Input engine: `ClickEngine`, `IClickInput`, `Win32MouseInput`, pilihan left/right/middle dan interval 50–60,000 ms.
- Auto Clicker UI: current cursor atau fixed screen coordinate, capture cursor, Start/Pause/Resume/Stop dan click counter.
- Floating panel: separate always-on-top window, drag dan kawalan engine yang sama.
- Clicker Game: coin, tap power, upgrade, reset confirmation dan game state immutable.
- Local storage: JSON dalam LocalAppData menggunakan temporary file dan atomic replace.
- Tests: click settings, engine lifecycle, game state dan local settings persistence; 16/16 test lulus dalam Windows CI run #39.
- Workflow: `.github/workflows/windows-ci.yml` menjalankan tests dan publish Windows x64 artifact pada runner Windows; PR run #39 lulus dan artifact `KirinClicker-Windows-39-win-x64` dimuat naik (60,557,822 bytes).

### Batas preview semasa
- Belum ada global hotkey, target-window picker, click sequence/multi-target, profile management atau panel position persistence.
- Belum ada installer/MSIX, code signing atau Windows stable release.
- Belum diuji secara interaktif pada mesin Windows fizikal; CI mengesahkan compile/test/publish sahaja, bukan input mouse sebenar, DPI, multi-monitor atau tingkah laku UI.
- Windows 10 dan non-x64 support belum diisytiharkan.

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
