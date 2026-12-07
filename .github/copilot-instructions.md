# Arahan Repositori KirinClicker

Sebelum membuat sebarang perubahan, baca dan patuhi `AGENTS.md` di root. Gunakan roadmap mengikut platform: `roadmap.txt` untuk Android, dan `docs/windows-roadmap.md` bersama `docs/windows-development-guide.md` untuk Windows. Semua butiran arahan, architecture decision, test plan dan release notes khusus Windows disimpan di bawah `docs/`.

Konteks projek: KirinClicker mempunyai aplikasi Android Kotlin + Jetpack Compose + Material 3 dan edisi desktop Windows yang dirancang di bawah `windows/`. Komponen Android ialah Auto Clicker (Accessibility Service + floating overlay) dan Clicker Game. Edisi Windows mempunyai source, toolchain, CI, ujian dan release yang berasingan; jangan menganggap implementasi Android boleh dipakai terus di Windows.

Peraturan wajib:
- Baca kod dan konfigurasi sebenar sebelum mengubahnya; cari implementasi sedia ada agar fungsi tidak diduplikasi atau dibuang.
- Kerja pada branch khusus, bukan terus pada `main`.
- Kemas kini roadmap platform yang sedang diubah (`roadmap.txt` untuk Android, `docs/windows-roadmap.md` untuk Windows) dengan `[TODO]`, `[WIP]` dan `[DONE]`; `[DONE]` hanya selepas ujian berkaitan lulus.
- Jangan memintas Android Accessibility/Privacy approval. Pengguna mesti mengesahkan permission sistem sendiri.
- Untuk Windows, ikut `docs/windows-development-guide.md`; jangan bypass UAC, secure desktop, privilege boundary, anti-cheat atau perlindungan aplikasi.
- Bezakan Accessibility enabled, service connected dan overlay granted. Jangan gunakan status lama sebagai bukti servis masih hidup.
- Elakkan callback/heartbeat yang tidak dibatalkan, penulisan disk berlebihan, loop tanpa henti, race condition dan window/memory leak.
- Analisis media pengguna terlebih dahulu apabila media diberikan.
- Berikan kod penuh setiap fail kod/skrip/konfigurasi/workflow yang diubah dalam laporan akhir.
- Jangan dedahkan secrets atau keystore. Jangan publish Stable tanpa signing, release notes, ujian dan release gate lulus.

Build CI yang terakhir diperiksa menggunakan JDK 17 dan Gradle 8.9; sahkan workflow terkini sebelum menganggap versi ini masih terpakai. Semak arahan build dan test yang lengkap dalam `AGENTS.md`.

Jangan dakwa sesuatu build, ujian, sambungan Accessibility OEM atau release berjaya tanpa keputusan sebenar yang boleh disahkan.
