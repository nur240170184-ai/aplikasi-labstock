# LabStock

Aplikasi Android untuk pencatatan inventaris, kondisi barang, lokasi penyimpanan, serta transaksi stok masuk dan keluar di laboratorium. Dibuat menggunakan Kotlin untuk tugas UAS mata kuliah Mobile Programming.

## Fitur

- **Autentikasi & Sesi Pengguna**: Registrasi dan login menggunakan email dan kata sandi, sesi tetap tersimpan selama belum logout.
- **Dashboard**: Menampilkan ringkasan total barang, jumlah kategori, barang kondisi baik, peringatan stok menipis (<= 5 unit), tombol aksi cepat, dan daftar barang terbaru.
- **Manajemen Inventaris (CRUD)**: Tambah, lihat, edit, dan hapus data barang (ID barang, nama, kategori, stok, kondisi, lokasi penyimpanan, tanggal masuk, catatan, dan foto dari kamera atau galeri).
- **Pencarian & Filter**: Cari barang berdasarkan nama atau ID barang, serta filter berdasarkan kategori dan kondisi.
- **Manajemen & Riwayat Stok**: Pencatatan barang masuk dan barang keluar dengan validasi agar stok tidak negatif, dilengkapi riwayat transaksi.
- **Mode Gelap & Terang**: Mendukung tampilan terang, gelap, atau mengikuti pengaturan sistem melalui tombol di dashboard maupun halaman profil.

## Teknologi yang Digunakan

- Kotlin & XML (Material Design 3)
- Arsitektur MVVM (`ViewModel`, `LiveData`, `Repository`)
- Firebase Authentication & Cloud Firestore (dengan penyimpanan lokal SQLite sebagai fallback offline)
- RecyclerView (`ListAdapter` + `DiffUtil`)
- Glide untuk menampilkan foto barang
- Kotlin Coroutines

## Spesifikasi Minimum

- Android 7.0 (API 24) ke atas
- Target SDK 37

## Cara Menjalankan Proyek

1. Clone repository ini:
   ```bash
   git clone https://github.com/nur240170184-ai/aplikasi-labstock.git
   ```
2. Buka folder proyek di **Android Studio**.
3. Tunggu proses **Gradle Sync** selesai.
4. Jalankan aplikasi di emulator atau perangkat Android, atau unduh file `.apk` langsung dari halaman **Releases** di repository ini.

*(Catatan: Untuk menghubungkan ke project Firebase sendiri, ganti file `app/google-services.json` dengan konfigurasi dari Firebase Console.)*
