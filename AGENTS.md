# Arahan Pembangunan — KirinClicker

Arahan ini wajib dibaca sebelum mengubah kod, konfigurasi, dokumentasi, workflow atau fail release dalam repositori ini. Semak README dan roadmap platform berkaitan sebelum memulakan kerja: `roadmap.txt` untuk Android, serta `docs/windows-roadmap.md` dan `docs/windows-development-guide.md` untuk Windows.

## 1. Skop repositori

KirinClicker mempunyai dua sasaran platform dalam satu repositori: aplikasi Android dan edisi desktop Windows untuk PC/laptop. Aplikasi Android sedia ada menggunakan Kotlin, Jetpack Compose, Material 3, Android Gradle Plugin dan Gradle. Edisi Windows dibangunkan secara berasingan di bawah `windows/` menggunakan C# + WPF + .NET 10 mengikut ADR-0001; sebarang perubahan teknologi mesti direkodkan dalam `docs/windows/architecture-decisions/`.

Utamakan:
- Android app, APK, Kotlin, Compose, Android lifecycle dan penyimpanan data tempatan.
- Auto Clicker Android, Accessibility Service, floating overlay dan keserasian OEM seperti TECNO/HiOS.
- Clicker Game Android, logik coin/upgrade/level dan persistensi progress.
- Windows desktop app, native input lifecycle, hotkey, floating panel, DPI/multi-monitor, profiles dan Clicker Game desktop.
- GitHub Actions, CI, signing, versioning, release notes dan dokumentasi projek untuk kedua-dua platform.

Jangan masukkan kod atau dependency projek lain yang tidak berkaitan. Plugin L4D2, SourceMod, VScript, tema Blogger atau projek web hanya termasuk jika skop repositori ini benar-benar berubah dan pengguna meminta secara khusus.

## 2. Rujukan wajib dan roadmap

1. Untuk Android, baca `roadmap.txt`. Untuk Windows, baca `docs/windows-roadmap.md` dan `docs/windows-development-guide.md` sebelum memulakan setiap tugasan.
2. Periksa kod sebenar, struktur fail, konfigurasi, sejarah perubahan dan workflow berkaitan sebelum membuat andaian.
3. Gunakan status roadmap dengan tepat:
   - `[TODO]`: belum dimulakan atau menunggu giliran.
   - `[WIP]`: sedang dibangunkan, diperiksa atau diuji.
   - `[DONE]`: kerja selesai, dibersihkan dan ujian berkaitan lulus.
4. Kemas kini roadmap dalam branch yang sama apabila skop atau status berubah.
5. Catat root cause, fail terlibat, kesan dan status bagi setiap bug atau kegagalan workflow.
6. Jangan tandakan keseluruhan fasa [DONE] selagi kriteria selesai fasa belum dipenuhi.
7. `Version.kt` ialah sumber tunggal versi aplikasi. Jangan hardcode nombor versi dalam UI, workflow atau dokumentasi jika nilai boleh dibaca daripada sumber versi itu.

## 3. Aliran kerja GitHub

Sebelum mengubah fail:
1. Kenal pasti branch semasa, HEAD dan keadaan branch sasaran.
2. Semak fail berkaitan pada branch yang betul; jangan bergantung pada salinan lama atau andaian.
3. Cari implementasi sedia ada sebelum menambah fungsi kedua yang bertindih.
4. Bekerja pada branch khusus seperti `dev/<task>`; jangan tulis terus ke `main` melainkan pengguna meminta dengan jelas.
5. Kekalkan perubahan pengguna dan fungsi asal. Jangan padam kod hanya untuk menyenyapkan bug; refactor atau gantikan dengan bukti bahawa fungsi setara kekal.
6. Asingkan commit mengikut tujuan yang jelas dan gunakan mesej commit yang menerangkan perubahan.
7. Jangan merge, publish release atau menukar Stable secara automatik tanpa kebenaran yang sesuai.
8. Jika integrasi GitHub tidak membenarkan PR atau tindakan tertentu, nyatakan had tersebut. Jangan dakwa PR, merge atau release telah dibuat jika belum.

Semasa menyelesaikan tugasan, berikan nama branch, commit dan pautan fail/PR yang benar-benar wujud. Jangan reka URL, SHA, status Actions atau keputusan ujian.

## 4. Piawaian kod

Semua kod Kotlin, skrip, resource, konfigurasi dan workflow mesti:
- Bersih, modular, mudah dibaca dan mematuhi konvensyen Android/Kotlin.
- Mempunyai pengurusan state, lifecycle, thread dan resource yang betul.
- Mengendalikan null, permission ditolak, nilai luar julat, data rosak, proses dihentikan dan keadaan rangkaian/sistem yang gagal.
- Mengelakkan infinite loop, callback tertinggal, race condition, deadlock, memory leak, window leak, double execution dan penulisan storan berlebihan.
- Menggunakan coroutine/Handler dengan pembatalan yang jelas apabila komponen tidak lagi aktif.
- Tidak menambah dependency jika API platform atau dependency sedia ada sudah mencukupi.
- Tidak meninggalkan placeholder, kod separuh siap, pseudocode atau arahan "sambung sendiri" dalam fail yang dikatakan siap.
- Tidak menyembunyikan exception secara senyap. Kendalikan ralat dengan selamat dan sediakan maklumat diagnostik yang berguna tanpa membocorkan data sensitif.
- Mengekalkan compatibility dengan minSdk, targetSdk, compileSdk dan versi plugin yang benar-benar digunakan projek.

Jangan membuat refactor besar yang tidak diperlukan untuk tugasan semasa. Elakkan perubahan UI atau fungsi yang tidak diminta.

## 5. Accessibility, Privacy dan overlay — keutamaan keselamatan

Android mengawal Accessibility dan overlay melalui permission sistem. Aplikasi tidak boleh meluluskan, memintas, menyembunyikan atau mengaktifkan permission terlindung bagi pihak pengguna.

Untuk setiap perubahan Accessibility:
1. Bezakan tiga keadaan: servis disenaraikan/diaktifkan dalam Android Settings, servis benar-benar menerima `onServiceConnected()`, dan overlay permission diberikan.
2. Jangan laporkan servis sebagai connected hanya kerana suis Accessibility kelihatan ON.
3. Jangan gunakan nilai SharedPreferences lama sebagai bukti sambungan semasa. Status connected mesti mencerminkan instance servis yang masih hidup dan mesti menjadi tidak sah apabila servis terputus atau proses dimusnahkan.
4. Pastikan heartbeat/status tidak menyebabkan penulisan disk berkala yang tidak perlu.
5. Batalkan semua tap callback dan heartbeat apabila servis di-unbind, dihentikan atau dimusnahkan.
6. Jangan mulakan gesture sebelum servis benar-benar connected dan permission yang diperlukan tersedia.
7. Jika `dispatchGesture()` gagal atau gesture ditolak, hentikan loop dengan selamat dan rekod ralat yang boleh difahami.
8. Uji keadaan permission diberi, ditolak, ditarik balik, servis tidak bind, proses dimatikan dan servis disambung semula.
9. Jangan membuka settings secara paksa atau menggunakan API tersembunyi untuk mengubah tetapan keselamatan.

Isu khusus yang perlu diberi perhatian: kegagalan connect apabila Android/TECNO HiOS meminta pengesahan Privacy/Accessibility. Diagnosis mesti membezakan kegagalan pengesahan sistem, servis tidak bind, overlay ditolak dan servis dihentikan oleh pengurusan bateri/latar belakang OEM. Panduan Phone Master, Auto-start atau Battery/Power saving mesti disesuaikan dengan versi HiOS dan tidak boleh dianggap sama pada semua peranti.

Ujian pada kod atau emulator tidak membuktikan masalah OEM telah selesai. Pengesahan TECNO/HiOS memerlukan ujian pada peranti sebenar atau bukti log yang setara.

## 6. Clicker Game dan data

- Asingkan pengiraan coin, tap power, upgrade, level dan progress daripada composable UI apabila sesuai.
- Gunakan jenis angka yang mencukupi dan semak overflow, harga upgrade, nilai negatif serta keadaan data tidak sah.
- Pastikan pembelian upgrade atomik: coin hanya ditolak apabila pembelian berjaya.
- Simpan progress secara konsisten dan uji pemulihan selepas app ditutup, proses dibunuh dan app dikemas kini.
- Jangan menukar format data tanpa strategi migrasi atau fallback yang selamat.
- Reset mesti mempunyai tingkah laku yang jelas dan perlindungan daripada sentuhan tidak sengaja.

## 7. Media dan bukti visual

Apabila pengguna memberikan gambar, screenshot atau video:
1. Imbas dan analisis media terlebih dahulu sebelum menulis kod atau mengubah konfigurasi.
2. Ikut urutan, teks, mesej ralat, anotasi dan keadaan UI yang benar-benar kelihatan.
3. Utamakan bukti media berbanding andaian umum.
4. Jika media tidak jelas atau tidak memuatkan semua keadaan penting, nyatakan batas bukti dan jangan mereka butiran.

## 8. Build, lint dan ujian

Persekitaran CI projek yang diperiksa menggunakan JDK 17 dan Gradle 8.9. Semak workflow terkini sebelum menganggap versi ini masih berkuat kuasa.

Persediaan dan build asas:
```bash
java -version
chmod +x gradlew
./gradlew --version
./gradlew :app:assembleDebug :app:assembleRelease :app:assemblePrerelease --no-daemon
```

Pemeriksaan tambahan apabila task tersedia:
```bash
./gradlew :app:lintDebug :app:testDebugUnitTest --no-daemon
```

Jika task atau arahan gagal:
- Baca output penuh dan cari punca sebenar; jangan anggap ia masalah cache tanpa bukti.
- Baiki punca, jalankan semula task berkaitan dan simpan keputusan.
- Jangan dakwa ujian lulus jika task tidak dijalankan, dibatalkan atau tidak mempunyai keputusan.
- Tambah unit test untuk logik tulen dan instrumented/manual test untuk tingkah laku Android yang memerlukan platform sebenar.
- CI mesti mengesahkan build dan ujian; artifact yang berjaya dimuat naik sahaja bukan bukti semua fungsi betul.

Ujian minimum mengikut perubahan:
- Accessibility: permission state, service bind/unbind, Start/Stop, callback cancellation, overlay denial dan reconnect.
- Clicker Game: pengiraan, upgrade, reset, persistence dan nilai sempadan.
- UI: state loading/error, navigasi Back, saiz skrin, font scaling dan permission kembali daripada Settings.
- Workflow: sintaks YAML, branch/path trigger, permissions, concurrency, secret handling dan output APK.

## 9. GitHub Actions, signing dan release

- Semak semua `.github/workflows/*.yml` yang berkaitan sebelum mengubah workflow.
- Kekalkan CI, Pre-release dan Stable Release Android berasingan daripada Windows CI/Release.
- Windows workflow mesti menggunakan Windows runner dan path filter yang tidak mengganggu pipeline Android.
- Kekalkan pemisahan CI, Pre-release, Stable Release dan changelog jika peranan tersebut masih berbeza.
- Elakkan workflow pendua, trigger release tidak sengaja, race condition dan permission token berlebihan.
- Jangan cetak secret, keystore, password, token atau kandungan credential dalam log atau commit.
- Jangan simpan keystore produksi atau credential dalam repository.
- Semak applicationId, versionName, versionCode, signing config, APK output dan checksum.
- Stable Release mesti gagal dengan mesej jelas jika signing produksi atau release notes yang diwajibkan tiada.
- Pre-release digunakan untuk ujian sebelum Stable. Jangan publish Stable hanya kerana build berjaya.
- Jangan ubah nombor versi sehingga perubahan dan release notes yang sepadan telah dirancang.
- Sebelum release APK: bersihkan kod mati/import/dependency/aset yatim/log debug, semak warning dan lint, semak permission/manifest/Gradle/version, sahkan workflow hijau, uji APK dipasang dan uji fungsi utama.

## 10. Pembersihan dan laporan kerja

Sebelum menandakan tugasan atau release selesai:
1. Bersihkan dead code, import dan dependency tidak digunakan, fail/aset yatim, log sementara dan komen usang.
2. Semak syntax, compiler warning dan lint yang berkaitan.
3. Semak permission, manifest, konfigurasi Gradle, versi dan signing.
4. Jalankan ujian yang sepadan dengan perubahan.
5. Catat keputusan yang berjaya dan yang belum dapat diuji.

Untuk setiap fail kod, skrip, konfigurasi atau workflow yang diubah, laporan kepada pengguna mesti menyertakan:
- Laluan fail yang tepat.
- Kod penuh versi akhir fail itu, bukan snippet terpilih atau placeholder.
- Ringkasan root cause dan pembaikan.
- Keputusan build/test yang benar-benar diperoleh.
- Tugasan roadmap yang berubah status.

Gunakan Bahasa Melayu yang jelas dan terus kepada isi. Jangan ulang teori asas yang pengguna sudah faham. Jangan dakwa kerja siap, bebas bug atau lulus sepenuhnya tanpa bukti ujian.
