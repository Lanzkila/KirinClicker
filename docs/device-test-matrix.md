# KirinClicker — Device Test Matrix

Tarikh disediakan: 2026-12-07

**Status:** belum dijalankan pada TECNO Pova Neo/HiOS. Tandakan keputusan hanya selepas ujian dibuat pada peranti sebenar. Jangan anggap emulator menggantikan ujian OEM.

## Persediaan

- Pasang APK Pre-release yang dibina daripada branch ujian. Jangan gunakan Stable production untuk ujian ini.
- Catat model peranti, versi Android, versi HiOS dan versi aplikasi.
- Pastikan data permainan yang perlu disimpan telah disandarkan atau difahami bahawa ujian reset akan mengosongkannya.
- Gunakan aplikasi/halaman ujian yang tidak mengandungi tindakan berisiko. Elakkan tap automatik pada butang pembayaran, panggilan kecemasan, penghapusan atau pembelian.

## A. Privacy / Accessibility — isu sambungan utama

| ID | Langkah | Hasil yang dijangka | Keputusan |
|---|---|---|---|
| ACC-01 | Buka KirinClicker → Auto Clicker → Accessibility. | Tetapan Accessibility Android dibuka. | NOT RUN |
| ACC-02 | Cari Kirin Clicker Auto Tap di Accessibility/Downloaded apps, aktifkan dan baca dialog Privacy/Accessibility. Pilih Allow hanya jika pengguna bersetuju. | Sistem bind servis dan status bertukar kepada enabled + connected selepas heartbeat diterima. | NOT RUN |
| ACC-03 | Kembali ke aplikasi, tekan Refresh connection status. | Status enabled, connected dan overlay dipaparkan berasingan; READY hanya apabila ketiga-tiganya benar. | NOT RUN |
| ACC-04 | Matikan servis melalui Settings, kembali ke aplikasi dan refresh. | Status tidak lagi menunjukkan connected/ready selepas heartbeat luput. | NOT RUN |
| ACC-05 | Hidupkan semula servis, sahkan dialog sistem jika muncul. | Heartbeat bermula semula dan status connected pulih. | NOT RUN |
| ACC-06 | Ulang proses dengan menolak dialog sistem atau menarik balik permission. | UI tidak melaporkan READY dan Start tidak membenarkan tap bermula. | NOT RUN |

Jika ACC-02 gagal walaupun suis ditunjukkan aktif, catat teks dialog dan lokasi menu HiOS. Semak sama ada sistem meminta kebenaran tambahan di Privacy/Security/Accessibility. Jangan cuba memintas dialog atau menggunakan command untuk meluluskan permission.

## B. Overlay dan floating panel

| ID | Langkah | Hasil yang dijangka | Keputusan |
|---|---|---|---|
| OVL-01 | Pastikan overlay permission belum diberikan. | UI menunjukkan overlay belum granted; Auto Clicker tidak READY. | NOT RUN |
| OVL-02 | Tekan Overlay dan benarkan paparan atas aplikasi lain melalui Settings. | Floating panel boleh dipasang apabila servis connected. | NOT RUN |
| OVL-03 | Tukar tab atau buka/tutup aplikasi beberapa kali. | Tidak wujud panel berganda. | NOT RUN |
| OVL-04 | Drag tajuk panel ke lokasi lain, tutup dan buka semula panel jika berkenaan. | Posisi disimpan dan tidak terkeluar dari paparan. | NOT RUN |
| OVL-05 | Tekan Hide, kemudian kembali ke aplikasi. | Panel tersembunyi dan tidak muncul berulang tanpa event pemulihan yang sesuai. | NOT RUN |
| OVL-06 | Rotate skrin jika peranti menyokongnya. | Panel kekal dalam sempadan dan tiada window crash/leak. | NOT RUN |

## C. Tap engine

| ID | Langkah | Hasil yang dijangka | Keputusan |
|---|---|---|---|
| TAP-01 | Pilih setiap titik 3×3 dan semak label pilihan. | Titik pilihan disimpan selepas skrin dibuka semula. | NOT RUN |
| TAP-02 | Pilih interval 100 ms, 500 ms dan 3000 ms. | Nilai tidak keluar daripada julat 100–3000 ms. | NOT RUN |
| TAP-03 | Jalankan tap pada aplikasi ujian selamat dan periksa lokasi sasaran. | Tap jatuh pada lokasi relatif yang dipilih. | NOT RUN |
| TAP-04 | Tekan Stop ketika loop aktif. | Tiada tap baharu dijadualkan selepas callback aktif selesai; gesture yang sudah dihantar mungkin sempat selesai. | NOT RUN |
| TAP-05 | Tekan Start/Stop berulang kali dengan cepat. | Tiada loop berganda, tap bertindih atau callback lama menyambung semula loop. | NOT RUN |
| TAP-06 | Tukar orientasi/resolusi paparan jika tersedia. | Lokasi relatif kekal dalam paparan; catat sebarang offset akibat inset/cut-out. | NOT RUN |

## D. Clicker Game dan penyimpanan

| ID | Langkah | Hasil yang dijangka | Keputusan |
|---|---|---|---|
| GAME-01 | Tap beberapa kali. | Coin bertambah mengikut tap power semasa. | NOT RUN |
| GAME-02 | Cuba upgrade sebelum dan selepas cukup coin. | Upgrade hanya berjaya apabila baki mencukupi; coin ditolak sekali sahaja. | NOT RUN |
| GAME-03 | Tutup aplikasi secara normal dan buka semula. | Coin dan tap power dipulihkan. | NOT RUN |
| GAME-04 | Force-stop aplikasi melalui App info dan buka semula. | Nilai tersimpan kekal. | NOT RUN |
| GAME-05 | Tekan Reset kemudian Cancel. | Progress tidak berubah. | NOT RUN |
| GAME-06 | Tekan Reset kemudian sahkan. | Coin dan tap power kembali ke nilai permulaan. | NOT RUN |

## E. UI dan kestabilan

| ID | Langkah | Hasil yang dijangka | Keputusan |
|---|---|---|---|
| UI-01 | Buka Auto, Game dan Settings melalui bottom navigation. | Setiap halaman konsisten dan tidak crash. | NOT RUN |
| UI-02 | Tekan Android Back dari Game dan Settings. | Kembali ke Auto. | NOT RUN |
| UI-03 | Hidupkan/matikan tema gelap, tutup dan buka aplikasi. | Pilihan tema dikekalkan. | NOT RUN |
| UI-04 | Uji font scaling besar dan orientasi landscape. | Tiada teks atau kawalan penting terpotong. | NOT RUN |
| UI-05 | Biarkan aplikasi di background dan skrin terkunci, kemudian kembali. | Status servis refresh tanpa callback berganda. | NOT RUN |

## Rekod keputusan

Isi selepas ujian:

- Device:
- Android version:
- HiOS version:
- APK version / commit:
- Tarikh ujian:
- IDs lulus:
- IDs gagal:
- Bukti (screenshot / Logcat):
- Isu dan langkah reproduksi:

Jangan tukar item dalam roadmap.txt kepada [DONE] sehingga keputusan dan bukti ujian sepadan direkodkan.
