# Polish log — tiga arah

Alat: `polish.py` / `design_lint.py` tidak bisa jalan (mesin ini tidak punya pip, jadi
Python Playwright + Pillow tidak ada). Verifikasi dilakukan dengan yang setara:
`npx playwright screenshot` untuk tangkapan 1440×1080, lalu tangkapan itu dibaca satu per satu;
`node clicktest.js` untuk uji klik + `pageerror`; kontras dihitung manual dari nilai hex.
`design_lint.py ledger`/`compare` juga terlewat karena alasan yang sama — tiga papan dicek
dengan mata (komposisi berbeda: hero / flow / closeup; tidak ada yang berbagi palet atau huruf).

## 01 · FLAG

Putaran 1 — tiga hal terburuk:
1. **Daftar 3 baris menyisakan ±200 px kosong** di atas tombol tambah; papan terbaca belum selesai.
   → 5 tunnel, baris `flex:1` (86–130 px), jam handshake pindah ke kolom kanan di atas sakelar.
2. **Teks mikro 8,5–9,5 px** (STATE/NAME, label tabel, kaki ponsel) tidak layak untuk layar 390 px.
   → semua ≥10 px, nilai tabel 12 px; padding tabel dipadatkan agar detail + Peer 2 tetap muat.
3. **Handshake muncul dua kali** (di baris status dan di statistik) dan statistik ketiga "1 peer"
   bertabrakan dengan "318 MiB". → statistik jadi RECEIVED / SENT / PEERS = 2, grid 3 kolom.

Putaran 2:
- Ikon roda gigi tergambar seperti matahari (path buatan sendiri) → path Material yang benar.
- Rail kiri punya lubang 290 px → diagram garis tunnel (titik–garis–panah) + blok "Dipakai".
- `flex` membuat `.tline` menyusut ke 0 saat Peer 2 ditambahkan → `flex:none` pada blok detail.

## 02 · HANDBOOK

Putaran 1 — tiga hal terburuk:
1. **Judul vertikal "HANDBOOK" keluar dari papan** dan terpotong di tepi kiri (`rotate(90deg)` + translate).
   → `writing-mode:vertical-rl; rotate(180deg)`; label & catatan dipisah ke kolom 96 px.
2. **Ponsel setelan tertimpa caption** dan hampir keluar papan (y 300 + 675 px).
   → digeser ke y 272, caption dipindah ke 972.
3. **Tidak ada cara menyalakan tunnel dari daftar** — kartu hanya membuka detail; ini melanggar
   tugas inti aplikasi. → pil UP/DOWN jadi `<button>` 34 px yang benar-benar mengubah keadaan.

Putaran 2:
- "Settings" 92 px terpotong di tengah huruf → 80 px, seluruh kata masuk.
- Lubang 110 px di kaki daftar → baris backend "Rust userspace (gotatun)", fakta asli fork ini.
- Satu baris setelan (`Install command line tools`) sempat jadi sintaks rusak saat edit → diperbaiki.

## 03 · STRIPED

Putaran 1 — tiga hal terburuk:
1. **Ponsel setelan tertimpa kartu closeup** dan diperkecil ke 250 px (di bawah batas 300 px).
   → tata ulang: 3 ponsel @80 % (312 px) + kartu spesimen vertikal 300 px di kanan.
2. **Grup setelan menyusut** karena flex (baris tumpang tindih, "TUNNEL 01" menimpa baris pertama).
   → `flex:none` pada `.grp/.srow/.shd`, padding baris 11,5 px.
3. **Dua bahasa warna bayangan**: ghost kuning di ponsel, coral di kartu. → disamakan coral.

Putaran 2:
- Lubang 160 px di setelan → baris "Source code (pkok1099/wireguard-rs)" + padding.
- Detail hanya 1 peer menyisakan 150 px kosong → Peer 2 (cadangan), konsisten dengan arah lain.
- `--muted #7A7366` hanya 4,45:1 di atas kertas → `#6F685B` (≈5,0:1); teks "42 seconds ago"
  yang coral 3,2:1 → `#B8402B` (≈4,7:1), coral tetap untuk isian/sakelar.

## Koreksi setelah review pengguna (2 Des 2026)

Dua kesalahan isi, bukan sekadar rupa:

1. **"3 dari 5 menyala" tidak mungkin.** Aplikasi memakai satu tunnel aktif pada setelan bawaan
   (`setMultipleTunnels(false)`). Semua papan diperbaiki: hanya `wg0` yang hidup; angka besar di
   header diganti kata keadaan + nama tunnel (`UP / WG0 · 42 S`); sakelar jadi radio (menyalakan
   satu mematikan yang lain); tunnel mati menampilkan "—", bukan "never".
2. **Layar edit config hilang.** Ditambahkan di keempat arah (bukan cuma 04): Name, Private key
   bertopeng + Show, Public key, Addresses, DNS servers, Listen port, MTU, satu peer (Public key,
   Endpoint, Allowed IPs, Keepalive), Add peer / Save / Delete. Ponsel ketiga di tiap papan kini
   menampilkan editor; setelan tetap ada lewat ikon gigi.

Konsekuensi rupa: HANDBOOK kehilangan blok kobalt (warna hanya menandai tunnel yang hidup —
satu blok per layar), STRIPED mengganti angka "3" dengan kata "UP", FLAG mengganti hitungan
dengan "WG0 · 42 S AGO". Tidak ada teks < 10 px yang tersisa; uji klik ulang: 0 pageerror,
radio-toggle ✓, edit ✓, simpan ✓ (kembali ke daftar).

## Tema malam SIGNAL (2 Des 2026)

`dir-4-dark.html`: palet dibalik (sumi `#101010`, kertas `#F2EDE0`), kuning sinyal tetap,
merah dinaikkan ke `#FF7A5C` agar kontras di latar gelap. Dua hal yang harus diperbaiki saat
membalik: (1) teks rail masih memakai tinta gelap hard-code — tidak terbaca, diganti `#C9C3B5`;
(2) glyph "UP" di band kuning memakai garis terang — dipisah menjadi `--stripes-dark` supaya
tetap tinta-di-kuning. Bar hijau "Add tunnel" dan "Save" dibalik jadi kertas terang (bukan hitam
di atas hitam). Kontras: `#F2EDE0` di `#191917` ≈ 13:1, `#A29C8D` ≈ 6,8:1, `#FF7A5C` ≈ 7,4:1.

## Implementasi ke `ui/` (Kotlin + XML)

Lihat `IMPLEMENTATION.md`. Ringkas: palet malam, layout-night untuk daftar + baris + band detail,
`SignalWordView.kt`, tiga BindingAdapter. Belum di-`assemble` (tidak ada JDK/SDK di mesin ini).

## Uji klik (node + Playwright)

| arah | pageerror | toggle | buka detail | kembali |
|---|---|---|---|---|
| 01 FLAG | 0 | ✓ | ✓ | ✓ |
| 02 HANDBOOK | 0 | ✓ | ✓ | ✓ |
| 03 STRIPED | 0 | ✓ | ✓ | ✓ |

Teks terkecil di dalam layar: 10 px (tidak ada lagi di bawah 10 px).

## Yang belum

- Belum ada varian gelap (palet malam keyblock belum diterjemahkan ke ketiga arah).
- Belum ada layar tambah tunnel / pindai QR / log — ketiganya ada di aplikasi asli.
- Angka transfer & handshake adalah contoh yang konsisten dengan format aplikasi, bukan data pengguna.

## 04 · SIGNAL (gabungan 01 + 02 + 03)

Permintaan pengguna: satu versi gabungan dari ketiganya. Aturannya ditulis di
`direction-approved.md`; yang diuji di sini hanya eksekusinya.

Putaran 1 — tiga hal terburuk:
1. **Detail meluber**: band kuning + glyph + garis + dua tabel + dua peer mendorong tombol
   EDIT/DONE keluar layar. → seluruh ritme vertikal dipadatkan (band 4/6 px, glyph 88 px,
   garis 46 px, baris tabel 6,5 px), bar kembali terlihat.
2. **Glyph terpotong di atas**: `background-clip:text` hanya melukis di dalam kotak elemen;
   `line-height .8` membuat tutup "3" dan "UP" tidak dapat isian garis. → `line-height:1`;
   tinggi kontainer disesuaikan.
3. **Setelan menyisakan 160 px** sebelum footer → baris "Source code (pkok1099/wireguard-rs)".

Putaran 2:
- Rail kiri punya lubang besar di bawah aturan → blok palet 4 chip + hex (10 px, hex 9,5 px).
- Tujuh label 9,5 px → 10,5 px; tidak ada lagi teks < 10 px di layar.
- Uji klik: 0 pageerror, toggle / detail / kembali ✓.

**Catatan gabungan:** yang menyatukan bukan warna, tapi pembagian tugas — kuning hanya untuk
"hidup", merah hanya untuk hapus/gagal, glyph bergaris hanya di dua tempat (angka di daftar,
"UP" di detail). Tanpa aturan itu, tiga bahasa akan saling menabrak.
