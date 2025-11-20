# 📂 Proyek Content Provider Kontak (Android - Java)

[![Platform](https://img.shields.io/badge/Platform-Android-green)](https://developer.android.com/)
[![Bahasa](https://img.shields.io/badge/Language-Java-red)](https://www.java.com/)

## ✨ Tentang Proyek

Proyek ini adalah aplikasi Android sederhana yang berfungsi sebagai studi kasus untuk mengimplementasikan **Content Provider**. Tujuannya adalah untuk mengelola daftar kontak (Nama, Telepon, Foto) menggunakan pendekatan data terpusat.

**Inti dari proyek ini:**
1.  Menggunakan **Content Provider (`MyContactProvider`)** sebagai lapisan tunggal untuk mengakses data.
2.  Menyimpan data secara persisten di **SQLite** lokal.
3.  Menampilkan daftar kontak menggunakan **RecyclerView** dan **CursorAdapter**.

## 💡 Fitur

* **CRUD Lengkap:** Tambah (Create), Lihat (Read), Edit (Update), dan Hapus (Delete) kontak.
* **Akses Galeri:** Mendukung pemilihan dan penyimpanan foto profil dari galeri perangkat (menggunakan URI).
* **Pembaruan Reaktif:** Menggunakan **LoaderManager** untuk memperbarui UI secara otomatis (asynchronous) setiap kali data diubah di Content Provider.

## 🏛️ Komponen Utama

| Komponen | Peran |
| :--- | :--- |
| **`MyContactProvider`** | Jembatan ke database. Menangani semua permintaan data (`query`, `insert`, dll.). |
| **`DatabaseHelper`** | Mengatur dan mengelola database SQLite. |
| **`LoaderManager`** | Memuat data di *background thread* untuk menjaga UI tetap mulus. |
| **`Glide`** | *Library* untuk memuat dan menampilkan foto dengan efisien. |
| **`RecyclerView`** | Menampilkan daftar kontak. |

## 🚀 Cara Menjalankan

1.  **Clone Repositori:**
    ```bash
    git clone [[https://github.com/UsernameAnda/NamaRepoAnda.git](https://github.com/UsernameAnda/NamaRepoAnda.git](https://github.com/Bobbb00/contentprovider2.git))
    ```
2.  **Buka di Android Studio** dan tunggu sinkronisasi Gradle selesai.
3.  Klik tombol **Run** (panah hijau) pada perangkat atau emulator Anda.

## ⚙️ Dependencies Kunci

Beberapa *library* yang harus ada di `app/build.gradle`:

```gradle
implementation 'com.github.bumptech.glide:glide:4.16.0'
implementation 'androidx.recyclerview:recyclerview:1.3.1'
implementation 'androidx.loader:loader:1.1.0'
