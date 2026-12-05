# LabStock

Aplikasi Android inventaris dan pengelolaan stok barang laboratorium (Tugas UAS Mobile Programming).

## Fitur Aplikasi

- Login dan registrasi akun (sesi tersimpan otomatis)
- Dashboard ringkasan stok dan peringatan barang menipis
- Tambah, edit, lihat detail, dan hapus data barang (termasuk foto dari kamera atau galeri)
- Pencarian barang berdasarkan nama/ID serta filter kategori dan kondisi
- Pencatatan barang masuk, barang keluar, dan riwayat perubahan stok
- Pengaturan mode terang dan mode gelap

## Tech Stack

- Kotlin & XML (Material 3)
- MVVM (ViewModel, LiveData, Repository)
- Firebase Auth & Cloud Firestore (dengan SQLite lokal)
- RecyclerView & Glide

## Cara Menjalankan

1. Clone repo ini atau buka langsung di Android Studio.
2. Tunggu proses Gradle sync sampai selesai.
3. Jalankan di emulator/HP Android, atau download langsung file `app-release.apk` di menu **Releases**.

Untuk menghubungkan ke Firebase project sendiri, ganti file `app/google-services.json` dengan file konfigurasi dari Firebase Console.
