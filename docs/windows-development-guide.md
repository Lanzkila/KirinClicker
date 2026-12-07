# Arahan Pembangunan — KirinClicker Windows

Dokumen ini ialah rujukan wajib untuk semua perubahan di bawah `windows/`. Baca bersama [Windows roadmap](windows-roadmap.md) sebelum menulis source code, mengubah struktur, menambah dependency atau menyediakan release Windows.

## 1. Skop

Edisi Windows KirinClicker ialah aplikasi desktop untuk PC dan laptop. Ia berada dalam repositori yang sama dengan Android tetapi dibina, diuji dan diterbitkan secara berasingan.

Keutamaan:
- Desktop Auto Clicker dan input lifecycle.
- Floating control panel dan hotkey.
- Koordinat window, DPI scaling dan multi-monitor.
- Settings, profiles dan local storage.
- Clicker Game desktop.
- Desktop UI, accessibility, CI, packaging dan release.

Jangan masukkan perubahan Windows ke dalam modul Android hanya untuk berkongsi implementation. Jangan ubah fungsi Android kecuali tugasan Android yang berasingan memerlukannya.

## 2. Rujukan dan lokasi fail

Sebelum kerja:
1. Baca `docs/windows-roadmap.md`.
2. Semak kod semasa di bawah `windows/` dan struktur root.
3. Ikut roadmap menggunakan status `[TODO]`, `[WIP]` dan `[DONE]`.
4. Simpan arahan, architecture decision record, test plan dan roadmap Windows di bawah `docs/`.
5. Gunakan `windows/` untuk source, test project dan packaging Windows sahaja.

Struktur sasaran (boleh dilaraskan dalam Fasa W0/W1 dengan sebab yang dicatatkan):

```text
windows/
├── README.md
├── src/
│   └── KirinClicker.WindowsApp/
├── tests/
│   └── KirinClicker.Windows.Tests/
└── packaging/
    ├── installer/
    └── assets/
docs/
├── windows-roadmap.md
├── windows-development-guide.md
└── windows/
    ├── architecture-decisions/
    ├── test-plans/
    └── release-notes/
```

Jangan cipta folder kosong atau placeholder source yang tidak digunakan. Wujudkan subfolder apabila fasa berkenaan benar-benar bermula.

## 3. Pemilihan teknologi

Jangan menganggap stack Android boleh digunakan terus di Windows. Pada Fasa W0, bandingkan pilihan UI/runtime Windows native dan pilih satu berdasarkan:
- sokongan Windows sasaran;
- kestabilan toolchain dan long-term support;
- penggunaan RAM/CPU dan saiz distribution;
- keupayaan native window/input/hotkey;
- accessibility dan keyboard navigation;
- automated testing;
- packaging, update dan signing;
- kemudahan penyelenggaraan.

Catat keputusan, versi toolchain, dependency, risiko dan alternatif yang ditolak di bawah `docs/windows/`. Jangan tambah framework besar sebelum pemilihan tersebut dibuat.

## 4. Piawaian kod

Semua source Windows mesti:
- Modular, typed dan mempunyai sempadan yang jelas antara UI, application state, input engine, storage dan native interop.
- Mengurus thread, task cancellation, timers, callbacks dan native handles dengan betul.
- Mengelakkan input loop berganda, race condition, deadlock, memory leak, event leak dan window leak.
- Mempunyai validasi untuk interval, koordinat, profile, serialization dan data lama.
- Mengendalikan exception/native API error dengan mesej diagnostik yang berguna.
- Mengelakkan busy loop; gunakan timer/scheduler yang sesuai dan boleh dibatalkan.
- Tidak meninggalkan pseudocode, placeholder atau dead code dalam implementation yang ditandakan siap.
- Tidak menambah dependency yang tidak diperlukan.

## 5. Windows input dan keselamatan

Windows input automation tidak sama dengan Android Accessibility Service.

1. Pilih dan dokumentasikan API input Windows yang sesuai dalam Fasa W0/W2.
2. Bezakan screen coordinate, window/client coordinate, DPI scaling dan multi-monitor coordinate.
3. Pastikan semua click loop mempunyai Stop/cancellation yang boleh diandalkan.
4. Daftarkan dan batalkan global hotkey mengikut lifecycle; pulangkan error jika hotkey bertindih.
5. Jangan cuba mengatasi UAC, secure desktop, privilege boundary, anti-cheat atau perlindungan aplikasi pihak ketiga.
6. Jangan jalankan input pada desktop terlindung atau meminta elevation tanpa keperluan dan persetujuan yang jelas.
7. Jangan tambah keylogging, screen recording atau pemantauan pengguna secara senyap.
8. Beritahu pengguna apabila Windows menolak input atau sasaran tidak lagi tersedia.

## 6. Penyimpanan dan profiles

- Simpan konfigurasi pada lokasi data pengguna Windows yang sesuai.
- Jangan tulis konfigurasi ke folder pemasangan jika hak akses tidak terjamin.
- Validasi fail import: format, schema version, saiz dan kandungan.
- Jangan overwrite profil tanpa confirmation.
- Gunakan versioned schema serta migrasi yang diuji.
- Jangan sync dengan Android atau cloud melainkan pengguna meminta dan keselamatan/data contract telah dirancang.

## 7. UI dan accessibility

- Reka UI desktop, bukan sekadar stretch layout Android.
- Sokong mouse, keyboard, focus states dan Windows screen reader yang disasarkan.
- Semak high contrast, text scaling, focus order dan accessible names.
- Elakkan kerja berat di UI thread.
- Pastikan floating panel tidak mengganggu penggunaan window sasaran dan boleh disembunyikan/dihentikan.

## 8. Build dan tests

Sediakan arahan sebenar selepas framework dipilih; jangan menyalin command .NET/Visual Studio yang belum disahkan kepada README sebagai arahan wajib.

Minimum QA:
- Unit test untuk scheduling, interval, cancellation dan state transition.
- Unit test untuk koordinat, DPI, monitor mapping dan profile data.
- Integration test untuk native input abstraction dan hotkey lifecycle.
- UI test untuk navigation, focus dan settings.
- Manual test pada Windows PC/laptop dengan mouse, touchpad dan sekurang-kurangnya konfigurasi paparan yang disokong.
- Test restart, logoff, sleep/resume, process termination, install dan update.

Semua test yang tidak dapat dijalankan mesti ditandakan NOT RUN dan tidak boleh dianggap lulus.

## 9. GitHub workflow dan release

- Simpan workflow Windows berasingan, contohnya di `.github/workflows/windows-ci.yml`.
- Gunakan Windows runner untuk build dan test desktop.
- Pastikan path filters dan concurrency tidak membatalkan workflow Android.
- Jalankan analyzer, tests, Release build dan packaging validation sebelum artifact diterbitkan.
- Jangan simpan certificate/private key, password atau token dalam source.
- Sediakan Windows pre-release sebelum Stable.
- Catat version, commit, checksum, installer type dan status signature.
- Jangan publish Stable jika installer, signing, test atau release notes belum disahkan.

## 10. Roadmap dan laporan

Setiap perubahan Windows mesti:
1. Kemas kini `docs/windows-roadmap.md` dengan status dan bukti.
2. Rekod keputusan seni bina atau risiko baru dalam `docs/windows/`.
3. Nyatakan fail yang berubah, root cause, ujian dan status sebenar.
4. Kekalkan Android roadmap berasingan; jangan mengubah status fasa Android berdasarkan keputusan Windows.
5. Kekalkan semua implementasi dan release pada branch kerja sehingga PR disemak.

Jangan dakwa edisi Windows siap, stabil atau release-ready hanya kerana solution berjaya compile.
