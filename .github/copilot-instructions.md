# Arahan Repositori KirinClicker

Sebelum membuat sebarang perubahan, baca dan patuhi \`AGENTS.md\` di root serta \`roadmap.txt\`. Kedua-duanya ialah rujukan utama untuk skop projek, piawaian kod, keselamatan Accessibility/Privacy, GitHub workflow, ujian dan release gate.

Konteks projek: Android app Kotlin + Jetpack Compose + Material 3. Komponen utama ialah Auto Clicker (Accessibility Service + floating overlay) dan Clicker Game (coin, upgrade, level, local persistence).

Peraturan wajib:
- Baca kod dan konfigurasi sebenar sebelum mengubahnya; cari implementasi sedia ada agar fungsi tidak diduplikasi atau dibuang.
- Kerja pada branch khusus, bukan terus pada \`main\`.
- Kemas kini \`roadmap.txt\` dengan \`[TODO]\`, \`[WIP]\` dan \`[DONE]\`; \`[DONE]\` hanya selepas ujian berkaitan lulus.
- Jangan memintas Android Accessibility/Privacy approval. Pengguna mesti mengesahkan permission sistem sendiri.
- Bezakan Accessibility enabled, service connected dan overlay granted. Jangan gunakan status lama sebagai bukti servis masih hidup.
- Elakkan callback/heartbeat yang tidak dibatalkan, penulisan disk berlebihan, loop tanpa henti, race condition dan window/memory leak.
- Analisis media pengguna terlebih dahulu apabila media diberikan.
- Berikan kod penuh setiap fail kod/skrip/konfigurasi/workflow yang diubah dalam laporan akhir.
- Jangan dedahkan secrets atau keystore. Jangan publish Stable tanpa signing, release notes, ujian dan release gate lulus.

Build CI yang terakhir diperiksa menggunakan JDK 17 dan Gradle 8.9; sahkan workflow terkini sebelum menganggap versi ini masih terpakai. Semak arahan build dan test yang lengkap dalam \`AGENTS.md\`.

Jangan dakwa sesuatu build, ujian, sambungan Accessibility OEM atau release berjaya tanpa keputusan sebenar yang boleh disahkan.
