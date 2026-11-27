Berikut adalah review mendalam dan penjelasan cara kerja dari masing-masing komponen yang ada di proyek FinTrack (AiAnalyzer, Networking, TargetViewModel, MapsActivity, dan MainActivity) sebelum Anda merombak ulang desainnya.



1\. **AiAnalyzer ( AiAnalyzer.kt)**

&#x09;• **Fungsi Utama**: Menganalisis data transaksi keuangan bulanan pengguna (khususnya pengeluaran) untuk memberikan saran/tips finansial otomatis serta memprediksi total pengeluaran di akhir bulan menggunakan metode matematika sederhana.



&#x09;• **Cara Kerja**:

&#x09;	i. **Filtering Data Bulan Berjalan**: Menggunakan kelas Calendar untuk memfilter daftar transaksi agar hanya mengambil transaksi pada bulan dan tahun saat ini.

&#x09;	ii. **Rule-Based Advice (getAiAdvice)**:

&#x09;		▪ Memeriksa apakah ada pengeluaran dominan (jika suatu kategori/judul pengeluaran memakan lebih dari 40% total pengeluaran bulan ini, aplikasi akan memperingatkan pengguna).

&#x09;		▪ Menghitung rata-rata pengeluaran harian (totalExpense / hari berjalan) dan memunculkan peringatan jika rata-rata pengeluaran harian terlalu tinggi (di atas ambang batas Rp 100.000/hari).

&#x09;	iii. **Prediksi Akhir Bulan (predictEndOfMonthExpense)**:

&#x09;		▪ Menggunakan metode Regresi Linear Sederhana (y = mx + c) berdasarkan data kumulatif pengeluaran harian.

&#x09;		▪ Menghitung kemiringan tren garis (m) dan memproyeksikannya hingga hari terakhir di bulan tersebut (getActualMaximum).



2\. **Networking ( Networking.kt / ApiClient)**

&#x09;• **Fungsi Utama**: Bertindak sebagai jembatan komunikasi antara aplikasi dan backend Firebase (menggunakan Firebase Firestore untuk database cloud dan Firebase Authentication untuk manajemen akun).



&#x09;• **Cara Kerja**:

&#x09;	◦ **Inisialisasi Lazy**: Menggunakan lazy initialization untuk FirebaseFirestore dan FirebaseAuth.

&#x09;	◦ **Autentikasi (login \& register)**:

&#x09;		▪ login: Memverifikasi email dan password lewat Firebase Auth, lalu mengambil data profil tambahan (seperti username) dari koleksi users di Firestore.

&#x09;		▪ register: Membuat akun baru di Firebase Auth dan menyimpan data user ke dokumen Firestore.

&#x09;	◦ **Manajemen Transaksi \& Target (getTransactions, addTarget, dll)**:

&#x09;		▪ Menyimpan, mengambil, dan memperbarui data transaksi serta target tabungan secara cloud yang terikat pada userId masing-masing pengguna.

&#x09;		▪ Pengurutan data dilakukan di sisi client (sortByDescending) untuk menghindari error indeks Firestore yang belum dibuat secara otomatis.



3\. **TargetViewModel ( TargetViewModel.kt)**

&#x09;• **Fungsi Utama**: Mengelola state, logika bisnis, dan komunikasi dengan backend untuk fitur Target Tabungan, menerapkan pola arsitektur MVVM (ViewModel \& LiveData).



&#x09;• **Cara Kerja**:

&#x09;	◦ **Reactive State**: Menyediakan LiveData untuk daftar target (\_targets), status loading (\_isLoading), pesan toast (\_toastMessage), dan status operasi (\_operationStatus).

&#x09;	◦ **Operasi CRUD Target**: Memanggil fungsi dari ApiClient untuk memuat, menambah, memperbarui, dan menghapus target.

&#x09;	◦ **Logika Menabung (addSavings)**:

&#x09;		▪ Menghitung sisa kekurangan target (remainingNeeded).

&#x09;		▪ Jika nominal tabungan melebihi sisa target, kelebihannya dihitung sebagai refund (dikembalikan).

&#x09;		▪ Integrasi Ganda: Saat menabung, ViewModel secara otomatis:

&#x09;			a. Membuat entri Transaksi Pengeluaran baru bertuliskan "Tabungan: \[Nama Target]" dengan kategori "Investasi \& Tabungan".

&#x09;			b. Memperbarui currentAmount pada target terkait di Firestore.



4\. **MapsActivity ( MapsActivity.kt)**

&#x09;• **Fungsi Utama**: Menyediakan antarmuka peta interaktif menggunakan Google Maps SDK dan Google Play Services Location agar pengguna dapat memilih titik lokasi (misalnya untuk lokasi transaksi/target).



&#x09;• **Cara Kerja**:

&#x09;	◦ **Inisialisasi \& GPS**: Memuat SupportMapFragment dan memeriksa izin lokasi (ACCESS\_FINE\_LOCATION). Jika diizinkan, fitur isMyLocationEnabled diaktifkan dan posisi terakhir pengguna dilacak menggunakan FusedLocationProviderClient untuk memfokuskan kamera peta.

&#x09;	◦ **Interaksi Klik \& Geocoding**:

&#x09;		▪ Ketika pengguna mengetuk titik di peta (setOnMapClickListener), marker dipasang pada koordinat LatLng tersebut.

&#x09;		▪ Menggunakan kelas Geocoder untuk melakukan reverse geocoding (mengubah koordinat lintang/bujur menjadi format teks alamat yang mudah dibaca).

&#x09;			◦ Mengembalikan Hasil: Tombol konfirmasi mengirimkan string alamat terpilih kembali ke MainActivity melalui Intent setResult dan menutup activity (finish()).



5\. **MainActivity ( MainActivity.kt)**

&#x09;• **Fungsi Utama**: Pusat kendali utama aplikasi yang bersifat monolitik (\~1714 baris kode). Mengatur dashboard utama, carousel tips keuangan, seluruh dialog interaktif, integrasi grafik, serta adapter RecyclerView.



&#x09;• **Cara Kerja**:

&#x09;	◦ **Monolithic UI Controller**: Mengatur seluruh tampilan beranda, navigasi menu, dan interaksi pengguna dalam satu tempat.

&#x09;	◦ **Carousel Tips Otomatis**: Menggunakan ViewPager2, TabLayout, serta Handler \& Runnable untuk menggeser kartu tips keuangan secara berkala.

&#x09;	◦ **Dialog-Based Architecture**: Seluruh fitur utama (Tambah Transaksi, Riwayat dengan filter, Target Tabungan, Analisis Keuangan dengan AiAnalyzer, Profil, dan Login/Register) diimplementasikan menggunakan kustom Dialog.

&#x09;	◦ **Grafik Finansial**: Mengintegrasikan pustaka MPAndroidChart (BarChart, PieChart, LineChart) untuk merender visualisasi data keuangan secara grafis.

&#x09;	◦ **Adapter Kustom**:

&#x09;		▪ TransactionAdapter: Menampilkan riwayat transaksi lengkap dengan ikon, nominal, tanggal, lokasi, dan pratinjau foto bukti transaksi.

&#x09;		▪ TargetAdapter: Menampilkan daftar target tabungan lengkap dengan progress bar, persentase, dan tombol aksi cepat untuk menabung.





💡 Saran Sebelum Merombak Desain (Redesign)

1\.

Pecah Monilitas MainActivity: Karena MainActivity saat ini sangat besar (1,700+ baris), sangat disarankan untuk memecah UI/dialog-dialognya menjadi beberapa Fragment terpisah atau bermigrasi secara bertahap ke Jetpack Compose agar kode jauh lebih bersih, modular, dan mudah dikelola.

2\.

Pertahankan Business Logic: AiAnalyzer, TargetViewModel, dan ApiClient sudah memiliki logika yang kokoh dan berjalan dengan baik. Anda bisa mempertahankan fungsi inti ini dan fokus merombak lapisan antarmuka (UI/UX layer) agar tampil lebih modern, minimalis, dan responsif.

