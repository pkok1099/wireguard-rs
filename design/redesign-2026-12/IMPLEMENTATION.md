# Implementasi di aplikasi (tema malam · SIGNAL)

Arah **04 · SIGNAL** dikunci. Yang diimplementasikan ke kode adalah **tema malamnya** —
tema terang tetap keyblock seperti sekarang. Jadi:

| Mode | Tampilan |
|---|---|
| Terang (default) | keyblock lama, tidak diubah |
| Malam (`Use dark theme` / sistem) | SIGNAL — ground sumi, baris aktif kuning sinyal, glyph bergaris di detail |

## Berkas yang berubah / ditambah

**Palet & tema**
- `ui/src/main/res/values-night/colors.xml` — palet SIGNAL malam
  (`#101010` ground, `#191917` surface, `#F2EDE0` tinta, `#E7FF3D` sinyal, `#FF7A5C` peringatan).
- `ui/src/main/res/values/attrs.xml` — `keyblockSignal`, `keyblockOnSignal`, styleable `SignalWordView`.
- `ui/src/main/res/values/themes.xml` + `values-night/themes.xml` — pemetaan dua attr baru.
- `ui/src/main/res/values/colors.xml` — nilai fallback untuk mode terang (tidak dipakai layout terang).
- `ui/src/main/res/values/strings.xml` — `signal_one_at_a_time`.

**Daftar tunnel**
- `ui/src/main/res/layout-night/tunnel_list_fragment.xml` — judul 40sp, kolom STATE/NAME dibuang,
  ditambah kalimat "One at a time — starting another turns this one off."
- `ui/src/main/res/layout-night/tunnel_list_item.xml` — memakai `app:signalRow="@{item.state}"`.
- `ui/src/main/res/drawable/signal_row_active.xml` — latar kuning untuk baris yang hidup.

**Detail**
- `ui/src/main/res/layout-night/tunnel_detail_fragment.xml` — band kuning berisi `SignalWordView`
  tepat di bawah nama tunnel.

**Kode**
- `ui/src/main/java/com/wireguard/android/widget/SignalWordView.kt` — teks bergaris + ghost meleset.
  Menggambar dua kali: ghost coral offset 4dp, lalu isian bergaris 7dp/6dp (BitmapShader).
- `ui/src/main/java/com/wireguard/android/databinding/BindingAdapters.kt` —
  `signalStateWord` (teks UP/DOWN + warna yang benar di atas kuning),
  `signalRow` (latar baris + nama 24/28sp), `signalWord` (state → glyph).

## Perilaku

- Hanya satu tunnel yang hidup — sudah dijamin backend (`WgQuickBackend.setMultipleTunnels(false)`,
  baris 139/165). Tidak ada perubahan logika; hanya tampilan yang mengikuti aturan itu.
- Baris yang hidup: latar `?attr/keyblockSignal`, nama 28sp bold, teks status `UP` berwarna
  `?attr/keyblockOnSignal` (gelap) supaya terbaca di atas kuning.
- Baris mati: kertas sumi, nama 24sp, status `DOWN` muted.
- Detail: band kuning + glyph `UP`/`DOWN` (68sp) dengan bayangan coral.

## Hasil kompilasi (2 Des 2026)

Dikompilasi di VM lewat SSH (`ssh3`), dengan Android SDK 36 + build-tools 36 yang dipasang di sana:

```
BUILD SUCCESSFUL in 40s
ui/build/outputs/apk/debug/ui-debug.apk   11 MB
```

Dua hal yang ditemukan compiler dan sudah diperbaiki:
1. `BindingAdapters.kt` mengimpor `SignalWordView` dua kali → `Conflicting import`.
2. `scaledDensity` deprecated → diganti `TypedValue.applyDimension(COMPLEX_UNIT_SP, …)`.

`aapt2 dump resources` mengonfirmasi resource malam ikut terpaket:
`layout-night-v8/tunnel_{list,item,detail}`, `drawable/signal_row_active`, `color/keyblock_signal`.

### Build native (percobaan kedua) — berhasil

Dipasang di VM: NDK 29.0.14206865, CMake 3.22.1, Rust stable + target
`aarch64-linux-android`, `cargo-ndk 4.1.2`.

Tiga penyesuaian yang diperlukan agar bisa build:

1. **gotatun** — pin asli `0ccaffb…` sudah hilang; dipakai tag **v0.10.3** (`c541472`).
2. **`tunnel/tools/libwg-rs/Cargo.toml`** — `features = ["device", "ring"]`.
   gotatun ≥0.10.3 menolak compile tanpa salah satu provider crypto (`ring`/`aws-lc-rs`).
3. **`tunnel/build.gradle.kts`** — `ndkVersion = "29.0.14206865"` (versi NDK yang terpasang).

Hasil:

```
BUILD SUCCESSFUL in 29s
ui/build/outputs/apk/debug/ui-debug.apk   14 MB
lib/arm64-v8a/libwg_rs.so        3.4 MB
lib/arm64-v8a/libwg.so           553 KB
lib/arm64-v8a/libwg-quick.so      80 KB
package com.wireguard.android.debug  v1.0.20260315-debug
```

APK disalin ke `design/redesign-2026-12/ui-debug.apk`. **Belum diuji di perangkat** — tidak ada
ponsel/emulator yang terhubung, jadi tampilan malam dan toggle belum dilihat berjalan.

Catatan: tiga penyesuaian di atas hanya ada di salinan VM (`~/wg-rs`). Repo lokal masih menunjuk
commit gotatun yang hilang, jadi build bersih dari repo ini akan gagal sampai pointer submodule
dan dua baris itu diperbarui.

## Cara memverifikasi

```bash
# dari root repo
./gradlew :ui:assembleDebug          # butuh JDK 17 + Android SDK
```

Lalu di aplikasi: Settings → Use dark theme → kembali ke daftar. Uji:
1. Nyalakan tunnel kedua → tunnel pertama harus mati (bukan dua-duanya hidup).
2. Baris aktif jadi kuning penuh; nama membesar.
3. Buka detail → band kuning + glyph bergaris muncul dan berubah saat toggle.
4. Rotasi / recycle daftar → tidak ada baris yang "nyangkut" kuning.

## Belum diport (jujur)

- **Belum dikompilasi di sini**: mesin ini tidak punya JDK maupun Android SDK (`java` tidak ada),
  jadi perubahan ditulis dan divalidasi struktur XML-nya, tetapi belum di-`assemble`.
- Glyph besar di **header daftar** tidak diport: header tidak punya satu `tunnel` yang bisa
  di-bind, dan menambah observer state di fragment berisiko bocor. Glyph hanya di detail.
- **Edit config** dan **Settings** ikut palet malam, tetapi belum direstrukturisasi ke band/editor
  SIGNAL penuh (baru warna + tipografi).
- Bottom sheet tambah tunnel, layar QR, log, dan UI TV belum disentuh.

## Rollback

Hapus `ui/src/main/res/layout-night/` dan kembalikan `values-night/colors.xml` +
baris tema baru; layout terang tidak tersentuh sehingga mode terang aman.


---

# Lapisan Compose (rewrite UI Android)

Aplikasi ini **campuran**: `ui/` 58 file Kotlin (logika) + 1 Java, tetapi tampilan memakai
24 layout XML + Data Binding. `tunnel/` 23 file **Java**. Rewrite di bawah ini hanya lapisan
tampilan Android phone; backend dan layar TV tidak disentuh.

## Slice 1 — daftar, detail, edit (SIGNAL malam)

Berkas baru:

| Berkas | Isi |
|---|---|
| `signal/SignalTheme.kt` | palet + `SignalWord` (teks bergaris + ghost via `ShaderBrush`/BitmapShader) |
| `signal/SignalScreens.kt` | `SignalListScreen`, `SignalDetailScreen`, `SignalEditorScreen`, `SignalApp` |
| `signal/SignalViewModel.kt` | `TunnelManager` + `ObservableTunnel` + `Config` ke state Compose |
| `signal/SignalActivity.kt` | toggle lewat `VpnService.prepare` + `setStateAsync`; simpan lewat `setConfigAsync`/`setNameAsync` |
| `ui/src/debug/AndroidManifest.xml` | launcher kedua **WireGuard Signal** (debug saja) |
| `values/themes_signal.xml` | `Theme.Signal` untuk activity Compose |

Gradle: Compose BOM `2026.06.01` (Compose UI 1.11.4 — versi 1.12/1.13 menuntut compileSdk 37,
sedangkan AGP 9.1 maksimum 36), `activity-compose 1.13.0`,
`lifecycle-viewmodel-compose 2.10.0`, compiler plugin `org.jetbrains.kotlin.plugin.compose 2.2.10`.

Hasil di VM:

```
BUILD SUCCESSFUL in 53s
ui-debug.apk  22 MB   (Compose + native libs)
```

Dua error compile yang ditemukan dan diperbaiki: `peers` diambil dari `Interface` (seharusnya
`Config`), lalu `c.interface.peers` → `c.peers`.

## Yang sudah hidup di Compose

- Daftar tunnel: baris aktif kuning penuh, nama 24→28sp, `SignalWord` di header, hint satu tunnel.
- Toggle nyata (VpnService → `setStateAsync`), state dibaca dari `ObservableTunnel`.
- Detail: band kuning + glyph, tabel interface/peer dari `Config` asli.
- Edit: Name, Addresses, DNS, Listen port, MTU, Endpoint, Allowed IPs, Keepalive →
  `ConfigProxy.resolve()` → `setConfigAsync`. Public key read-only.
- Gear → `SettingsActivity` lama; FAB → `TunnelCreatorActivity` lama.

## Belum dipindah

- Impor file/QR, log viewer, About/Donate, dan seluruh layar TV — masih activity/fragment lama.
- `SettingsActivity` masih PreferenceFragment (bukan Compose).
- Launcher Compose hanya ada di build **debug**; `MainActivity` lama tetap jadi launcher rilis
  sampai slice berikutnya selesai.
- Belum diuji di perangkat (tidak ada ponsel/emulator tersambung) — baru lolos kompilasi.


## Slice 2 — impor/QR, Settings, launcher

- **Tambah tunnel** jadi bottom sheet Compose: Create (activity lama), Import file (`.conf`/`.zip`
  lewat `TunnelImporter`), Scan QR (`ScanContract` → dialog nama Compose → `Config.parse` →
  `TunnelManager.create`).
- **Settings** pindah ke Compose: Restore on boot, Multiple simultaneous tunnels, Allow remote
  control apps (ditulis ke `UserKnobs`), View log, Add tile (API 33+), Donate, versi + backend.
  Tiga setter baru di `UserKnobs`: `setRestoreOnBoot`, `setMultipleTunnels`,
  `setAllowRemoteControlIntents`.
- **Launcher**: `SignalActivity` sekarang satu-satunya LAUNCHER (main manifest). `MainActivity`
  tetap ada untuk `QS_TILE_PREFERENCES`; manifest debug dihapus. TV tetap `LEANBACK_LAUNCHER`.

```
BUILD SUCCESSFUL in 13s
ui-debug.apk  22 MB
```

Masih di luar Compose: layar Create/Edit klasik yang dipakai untuk "Create tunnel"
(`TunnelCreatorActivity`), layar TV, dan alur advanced (kernel module, tools installer,
export zip) yang belum punya padanan Compose.


## Slice 3 — Create tunnel di Compose

- `SignalCreateScreen.kt`: form New tunnel. Keypair dibuat di Compose
  (`ConfigProxy().interface.generateKeyPair()`), public key ditampilkan untuk diberikan ke server.
  Field: Name, Addresses, DNS, Listen port, MTU, Peer public key, Endpoint, Allowed IPs,
  Persistent keepalive. Save → `ConfigProxy.resolve()` → `TunnelManager.create(name, config)`.
- FAB → bottom sheet → **Create tunnel** sekarang membuka layar Compose ini, bukan
  `TunnelCreatorActivity` lagi.
- Validasi: nama dan public key peer wajib; error `BadConfigException` ditampilkan di form.

```
BUILD SUCCESSFUL in 20s
ui-debug.apk  22 MB
```

Alur utama (daftar → detail → edit → buat → impor/QR → settings) sudah tidak memakai XML.
Sisa XML di aplikasi: `MainActivity` (hanya untuk QS tile preferences), layar TV, dan layar
advanced (kernel module/tools/export zip) yang belum punya padanan Compose.


## Perbaikan bug (3 Des 2026)

Dua bug dilaporkan setelah pemasangan: toggle tidak memperbarui tampilan, dan warnanya salah.

1. **Tidak update.** `SignalListScreen`/`SignalDetailScreen` menerima `List<ObservableTunnel>` yang
   secara struktural sama setelah state berubah, sehingga Compose melewati (skip) komposisi anak
   meski `revision` di induk berubah. Perbaikan: `revision` sekarang diteruskan sebagai parameter
   ke kedua layar, jadi perubahan state memaksa recompose.
2. **Warna salah.** `Switch` Material3 memakai `colorPrimary` (kuning) untuk border/ikon checked —
   di atas baris kuning hasilnya track gelap dengan outline kuning. Diganti `SignalSwitch` buatan:
   40×22 dp, kotak, border 1.5 dp, knob persegi 18 dp (rumus D = H − 2g, T = W − H, jarak 2 dp di semua sisi); di baris sinyal track jadi `#121210` dan knob
   `#E7FF3D`. Settings memakai varian yang sama.

Tambahan: kegagalan `setStateAsync` dan penolakan izin VPN sekarang memunculkan Toast, tidak lagi
diam-diam.
