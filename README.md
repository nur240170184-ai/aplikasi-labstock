# LabStock - Aplikasi Inventaris & Manajemen Penyimpanan Laboratorium

**LabStock** adalah aplikasi Android berbasis **Kotlin** dan **Material Design 3** yang dirancang untuk mengelola inventaris, peralatan, dan penyimpanan laboratorium secara sistematis, terstruktur, dan akurat.

---

## 📌 Identitas Proyek
- **Nama Aplikasi**: LabStock
- **Judul Proyek**: LabStock: Pengembangan Aplikasi Inventaris dan Manajemen Penyimpanan Barang Laboratorium Berbasis Android
- **Tujuan**: Memenuhi tugas Ujian Akhir Semester (UAS) mata kuliah Mobile Programming
- **Target OS**: Android (Min SDK 24 / Android 7.0 Nougat, Target SDK 37)

---

## 🚀 Fitur Utama

### 1. Autentikasi Pengguna (Firebase Auth & Sesi)
- Registrasi akun pengelola baru (Nama lengkap, Email, Kata Sandi).
- Login pengguna dengan validasi email dan sandi aman.
- Penyimpanan sesi aktif (*persistent session*) sehingga pengguna tidak perlu login berulang saat membuka aplikasi.
- Profil pengguna dan fitur Logout dengan konfirmasi.

### 2. Dashboard Interaktif & Metrik Riil
- **Total Barang**: Menghitung jumlah seluruh jenis peralatan di lab secara otomatis.
- **Total Kategori**: Menghitung variasi kategori inventaris.
- **Kondisi Baik**: Memantau barang dalam kondisi siap pakai.
- **Stok Menipis**: Memberikan peringatan barang dengan sisa stok kritis (≤ 5 unit).
- Pintasan aksi cepat (*Quick Actions*): Tambah Barang, Barang Masuk, Barang Keluar.
- Daftar 5 inventaris terbaru yang ditambahkan.

### 3. Manajemen Inventaris (CRUD Lengkap)
- **Tambah Barang Baru**: ID otomatis unik (`BRG-XXXXXX`), nama, kategori, stok awal, kondisi, lokasi penyimpanan, tanggal masuk, keterangan, dan foto barang.
- **Daftar Inventaris (RecyclerView)**: Tampilan visual modern dengan badge kondisi berwarna (*Baik*, *Rusak Ringan*, *Rusak Berat*).
- **Detail Barang**: Informasi lengkap spesifikasi barang, foto, lokasi rak/lemari, serta tombol edit dan hapus barang dengan dialog konfirmasi.
- **Integrasi Kamera & Galeri**: Pengambilan foto barang langsung melalui kamera atau galeri, disimpan secara persisten di media penyimpanan aplikasi.

### 4. Pencarian & Multi-Filter Real-time
- Pencarian cepat (*instant search*) berdasarkan **Nama Barang** atau **ID Barang**.
- Filter inventaris berdasarkan **Kategori** (Komputer, Periferal, Kabel, Alat Praktikum, Komponen, dll).
- Filter inventaris berdasarkan **Kondisi** (Semua, Baik, Rusak Ringan, Rusak Berat).
- Tampilan status kosong (*empty state*) yang informatif jika data tidak ditemukan.

### 5. Manajemen Transaksi Stok (Masuk & Keluar)
- **Barang Masuk**: Penambahan stok barang disertai tanggal, jumlah unit masuk, dan catatan sumber/pengadaan.
- **Barang Keluar**: Pengurangan stok untuk peminjaman/penggunaan praktikum dengan validasi ketat (stok tidak dapat bernilai negatif atau melebihi persediaan).
- **Riwayat Transaksi Stok**: Pencatatan log transaksi masuk (hijau +) dan keluar (oranye -) secara kronologis.

---

## 🛠️ Arsitektur & Teknologi

| Komponen | Teknologi |
| :--- | :--- |
| **Bahasa Pemrograman** | Kotlin |
| **Pola Arsitektur** | Model-View-ViewModel (MVVM) |
| **Antarmuka (UI)** | XML Layouts + Material Design 3 (Navy Blue Theme) |
| **Daftar & List** | RecyclerView + ListAdapter + DiffUtil |
| **Pemuatan Gambar** | Glide 4.16.0 |
| **Basis Data Utama** | Google Cloud Firestore |
| **Basis Data Lokal / Fallback** | SQLite (`LocalDatabaseHelper`) |
| **Autentikasi** | Firebase Authentication |
| **Asinkron & Background** | Kotlin Coroutines & Android Jetpack Lifecycle (ViewModel, LiveData) |

---

## 📂 Struktur Direktori Proyek

```
app/src/main/java/com/example/projectuas/
├── data/
│   ├── local/
│   │   └── LocalDatabaseHelper.kt    # SQLite Database (Fallback & offline-first)
│   ├── model/
│   │   ├── Barang.kt                 # Model data inventaris
│   │   ├── StockTransaction.kt       # Model log transaksi stok
│   │   └── User.kt                   # Model data pengguna
│   └── repository/
│       └── LabRepository.kt          # Single source of truth (Firestore + Local)
├── ui/
│   ├── adapter/
│   │   ├── BarangAdapter.kt          # Adapter RecyclerView inventaris
│   │   └── StockTransactionAdapter.kt # Adapter log transaksi stok
│   ├── auth/
│   │   ├── LoginActivity.kt
│   │   ├── RegisterActivity.kt
│   │   └── SplashActivity.kt
│   ├── dashboard/
│   │   └── DashboardFragment.kt      # Tampilan dashboard & kartu metrik
│   ├── inventory/
│   │   ├── AddEditItemActivity.kt    # Form input barang & kamera/galeri
│   │   ├── DetailItemActivity.kt     # Detail barang & aksi CRUD
│   │   └── InventoryFragment.kt      # Daftar barang, search & filter
│   ├── profile/
│   │   └── ProfileFragment.kt        # Profil pengguna & logout
│   ├── stock/
│   │   ├── StockHistoryFragment.kt   # Riwayat stok masuk/keluar
│   │   ├── StockInActivity.kt        # Form barang masuk
│   │   └── StockOutActivity.kt       # Form barang keluar
│   └── viewmodel/
│       ├── AuthViewModel.kt
│       └── InventoryViewModel.kt
└── MainActivity.kt                   # Kontainer BottomNavigationView
```

---

## ⚙️ Petunjuk Menjalankan Proyek

1. **Clone repository ini:**
   ```bash
   git clone https://github.com/nur240170184-ai/aplikasi-labstock.git
   ```
2. **Buka di Android Studio**: Pilih menu *File > Open* lalu pilih direktori proyek ini.
3. **Gradle Sync**: Klik tombol *Sync Project with Gradle Files* dan tunggu dependensi terunduh.
4. **Run Aplikasi**: Pilih emulator atau perangkat Android fisik, lalu klik tombol **Run ▶️** (Shift + F10).
5. **(Opsional) Hubungkan Firebase Sendiri**: Ganti file `app/google-services.json` dengan konfigurasi dari Firebase Console Anda sendiri dan aktifkan Authentication (Email/Password) serta Cloud Firestore.

---
Dikembangkan untuk Ujian Akhir Semester (UAS) - Mobile Programming.
