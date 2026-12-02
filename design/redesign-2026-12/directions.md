# Enam kandidat arah — lalu tiga yang dibangun

Acuan bersama: `SPEC.md` + `brand-spec.md`. Waktu putaran: `date +%S` = **45** →
App style #10 (`45 % 12 + 1`) = **Native Polish (Things 3)**; East #10 = **Hattori Playful Offset**.
Referensi nyata diambil dengan `npx playwright screenshot` (Python Playwright/Pillow tidak ada
di mesin ini): `refs/mullvad.png`, `refs/tailscale.png` — yang dilihat adalah situs resminya,
bukan tangkapan layar aplikasinya; ini dicatat apa adanya.

---

## Kandidat 1 — FLAG · Experimental Jetset (Amsterdam)

**Logika & sumber** — Experimental Jetset: tipografi sebagai gambar, satu merah, garis rambut,
panah dan aturan cetak; bukan meniru satu karya, tapi cara mereka menyusun halaman.

**Yang dipinjam (mekanisme)** — Satu halaman = satu pernyataan. Judul besar di kiri-atas, satu
garis 2 px yang memisahkan kepala dari isi, isi dibaca sebagai buku besar (baris + garis rambut +
angka tabular). Warna hanya satu, dan hanya untuk hal yang berubah. Angka: `ref_card` tidak bisa
jalan (tidak ada Pillow), jadi ukuran diambil dari proporsi layar: judul 44 px, baris 72 px,
garis 1 px, satu aksen merah menempati < 5% area.

**Yang tidak dipinjam** — Merah EJ yang tipis dan huruf Helvetica mereka; di sini merah diambil
dari marka WireGuard (`#871719` → dinaikkan ke `#D8261C` agar terbaca di kertas), huruf Archivo.

**Materi utama** — Tipografi + aturan + panah status. Tidak ada foto, tidak ada ilustrasi.

**Kerangka** — Rail kiri berisi judul & alasan; panggung kanan tiga ponsel bertingkat
(hero: daftar paling besar, detail & setelan lebih kecil di kanan).

**Tempat keberanian** — Panah status sebesar 96 px yang menggantikan ikon power; garis tunnel
(dots–line–arrow) yang jadi identitas layar detail.

**form dari konten** — WireGuard adalah *satu garis antara dua titik*. Itu digambar literal
sebagai garis dengan titik di kedua ujung, bukan sebagai ikon perisai.

## Kandidat 2 — HANDBOOK · Irma Boom (Amsterdam)

**Logika & sumber** — Irma Boom: buku sebagai objek, blok warna yang memotong halaman, kontras
skala ekstrem (64 px vs 8 px), kaption rapat, indeks di tepi.

**Yang dipinjam (mekanisme)** — Tiap entitas mendapat satu bidang warna penuh; informasi kecil
diletakkan di tepi bidang, bukan di tengah; indeks vertikal di sisi kanan halaman. Proporsi:
bidang warna 40% tinggi layar, judul 64 px, kaption 10 px mono, indeks 12 px.

**Yang tidak dipinjam** — Kertas buku seni dan tipografi Belanda mereka; di sini kertasnya
kertas kantor `#F2EEE3`, aksen flouresen `#E6FF3B` + kobalt `#1B1FE0` (warna sinyal, bukan warna buku).

**Materi utama** — Bidang warna + tipografi + tabel padat.

**Kerangka** — Alur kiri→kanan: daftar → detail → setelan, disambung garis tipis bernomor.

**Tempat keberanian** — Nama tunnel 64 px yang keluar dari bidang warnanya.

**form dari konten** — Tiap tunnel punya "kepribadian" (kantor, rumah, VPS); warna adalah
cara mengingatnya tanpa membaca nama. Indeks tepi = daftar interface seperti daftar bab.

## Kandidat 3 — STRIPED · Native Polish × Hattori (putaran)

**Logika & sumber** — Things 3 (satu kolom, hierarki tiga tingkat, tenang) × Hattori Kazunari
(glyph raksasa diisi garis-garis, dicetak meleset 2–4 px, satu blok warna miring).

**Yang dipinjam (mekanisme)** — Dari Things: satu kolom, judul 40 px, metadata sejajar kanan,
baris 84 px, tanpa kotak. Dari Hattori: satu glyph per layar diisi `repeating-linear-gradient`,
digandakan dengan offset 3 px; satu blok warna diputar 4°.

**Tidak dipinjam** — Warna Things (biru) dan tulisan tangan Hattori; palet dari kertas hangat
aplikasi (`#F6F1E7`), tinta `#1B1A17`, koral `#E2543D`, mentega `#F3D45C`.

**Materi utama** — Tipografi bermotif (striped glyph) + sakelar sebagai objek fisik.

**Kerangka** — Closeup: satu ponsel daftar besar, satu ponsel detail, plus potongan zoom
komponen status/sakelar 2.4×.

**Tempat keberanian** — Kata `UP` setinggi 120 px bergaris, ghost meleset; status terbaca
dari tiga meter.

**form dari konten** — Tunnel punya dua keadaan biner (up/down) — jadi keadaan itu sendiri
yang dibesarkan, bukan disembunyikan di titik kecil.

## Kandidat 4 — STATE WORD · Mullvad (referensi nyata, `refs/mullvad.png`)

**Mekanisme** — Kata keadaan di atas, satu tombol selebar layar di bawah, warna hanya untuk
keadaan. **Tidak dipinjam** — kuning/navy Mullvad; di sini monokrom + merah marka.
**Kenapa tidak dibangun** — Terlalu dekat dengan bahasa VPN arus utama; tidak menambah
apa pun di atas aplikasi yang sudah ada.

## Kandidat 5 — STATUS TABLE · Tailscale (referensi nyata, `refs/tailscale.png`)

**Mekanisme** — Tabel status padat dengan titik semantik + metrik rata kanan yang hidup.
**Tidak dipinjam** — ungu Tailscale dan layout admin desktop.
**Kenapa tidak dibangun** — Kekuatannya di banyak perangkat; aplikasi ini mengelola 3 tunnel,
tabel padat justru menambah beban.

## Kandidat 6 — NATIVE QUIET · Things 3 murni (putaran)

**Mekanisme** — Satu kolom, putih, hierarki tiga tingkat, gerak halus.
**Kenapa tidak dibangun** — Terlalu dekat dengan keyblock yang sudah ada; tidak memberi
pilihan yang benar-benar lain untuk dipilih pengguna.

---

## Tiga yang dibangun

| # | Arah | Papan | Keluarga rupa |
|---|---|---|---|
| 1 | **FLAG** | hero | putih + satu merah + tipografi besar |
| 2 | **HANDBOOK** | flow | kertas + blok flouresen/kobalt + kaption rapat |
| 3 | **STRIPED** | closeup | kertas hangat + glyph bergaris + koral |
| 4 | **SIGNAL** (gabungan 1+2+3) | spesimen | kertas + kuning sinyal + glyph bergaris |
