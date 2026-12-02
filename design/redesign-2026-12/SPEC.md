# SPEC — Redesign WireGuard Android (`wireguard-rs`)

## Apa ini

Eksplorasi desain ulang untuk aplikasi Android WireGuard di repo ini: fork resmi GUI
WireGuard dengan engine userspace **Rust (gotatun)** menggantikan Go. Tujuannya bukan
menambah fitur, tapi menguji tiga cara membaca ulang pekerjaan yang sudah ada: melihat
status tunnel, memeriksa detail peer, dan mengatur aplikasi.

## Audiens & konteks

- Pengguna teknis yang mengelola beberapa tunnel (kantor, rumah, VPS) di ponsel.
- Dipakai 5 detik sambil berdiri (nyalakan tunnel) dan 2 menit sambil duduk (cek handshake, transfer, key).
- Sering dipakai di tempat gelap / satu tangan. Status harus terbaca dari jauh, data harus presisi.

## Isi (nyata, dari repo — bukan lorem)

Layar 1 · **Tunnels**: 3 tunnel — `wg0` (Up, 203.0.113.7:51820, handshake 42 s lalu),
`office` (Down, vpn.office.example:51820), `home` (Up, 198.51.100.23:51820, 3 m lalu).

Layar 2 · **Detail `wg0`**: Public key `wOs2eguFEohqIZxlSJ1CAT9584tc6ejj9hfGFsoBVkA=`,
Address `10.7.0.2/32`, DNS `10.7.0.1`, Listen port `45812`; Peer 1 endpoint
`203.0.113.7:51820`, Allowed IPs `0.0.0.0/0, ::/0`, Latest handshake `42 seconds ago`,
Persistent keepalive `25 s`; Peer 2 (cadangan) `198.51.100.9:51820`, Allowed IPs `10.7.0.0/24`,
handshake `2 minutes ago`. Transfer `↓ 1.24 GiB / ↑ 318 MiB`.

Layar 3 · **Edit config**: field asli editor — Name, Private key (bertopeng + Show), Public key,
Addresses, DNS servers, Listen port, MTU; satu Peer: Public key, Endpoint, Allowed IPs,
Persistent keepalive; Add peer, Save, Delete.

Layar 4 · **Settings** (dicapai lewat ikon gigi, tidak selalu dipajang): string asli dari
`preferences.xml` — Restore on boot, Allow multiple simultaneous tunnels, Enable kernel module
backend, Allow remote control apps, View application log, Export tunnels to zip file,
Add tile to quick settings panel, Use dark theme; About: WireGuard for Android, **Rust userspace**.

## Aturan perilaku (dari kode, bukan asumsi)

- **Hanya satu tunnel yang boleh hidup** pada setelan bawaan (`wgQuickBackend.setMultipleTunnels(false)`;
  preferensi "Allow multiple simultaneous tunnels" default mati). Daftar berperilaku seperti radio:
  menyalakan satu mematikan yang lain. Karena itu tidak ada angka "3 dari 5 menyala" — tidak mungkin.
- Tunnel yang mati tidak menampilkan handshake; yang baru dinyalakan berstatus "just started".
- Edit config adalah layar tersendiri (bukan bagian dari detail) dan dicapai dari tombol Edit.

## Format (wajib sama di keempat arah)

- Papan 1440 × 1080 px, tiga layar Android 390 × 844 di atasnya (daftar, detail, edit; setelan lewat ikon gigi).
- UI berbahasa Inggris (string asli aplikasi); anotasi papan berbahasa Indonesia.
- Satu file HTML mandiri per arah, bisa dibuka langsung; sakelar & navigasi bisa diklik.
- Batas baca: body ≥ 14 px, label ≥ 12 px, kontras ≥ 4.5:1 di layar ponsel.
- Tanpa data palsu, tanpa logo pihak ketiga, tanpa foto stok dekoratif.

## Batasan

- Tidak mengubah kode aplikasi; ini artefak desain.
- Harus tetap masuk akal sebagai Android: status bar, target sentuh ≥ 44 px, satu tangan.
- Marka WireGuard dipakai apa adanya dari repo (`brand-spec.md`).

## Yang tidak dilakukan di tahap ini

Belum ada implementasi Compose/XML, belum ada aset App Store, belum ada versi tablet/TV.
