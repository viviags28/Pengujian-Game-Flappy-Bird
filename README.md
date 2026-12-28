# Unit Testing Game Flappy Bird (Java)

Pengujian white-box pada logika permainan Flappy Bird berbasis Java Swing menggunakan JUnit 5.
Proyek kelompok mata kuliah Pengujian dan Pemeliharaan Perangkat Lunak.

## Tools
- Java
- JUnit Jupiter 5.13.4
- IntelliJ IDEA

## Yang Diuji
Logika permainan pada kelas `Logic`, `Player`, dan `Pipe`: lompat, gravitasi, tabrakan, skor, dan reset.

## Hasil: 75/75 Lulus

| Teknik | Jumlah Kasus |
|---|---|
| Unit Testing | 14 |
| Boundary Value Analysis | 18 |
| Decision Table | 25 |
| Dynamic Testing | 10 |
| Basis Path | 6 |
| Slice-Based | 2 |
| **Total** | **75** |

## Contoh: Boundary Value Analysis
Batas jatuh burung adalah 616 (tinggi layar 640 dikurangi tinggi burung 24).

| posY | Hasil |
|---|---|
| 615 | Aman |
| 616 | Aman (batas terakhir) |
| 617 | Game over |

## Struktur
- `src/` : kode game dan aset
- `test/` : unit test JUnit 5

## Cara Menjalankan
1. Buka proyek di IntelliJ IDEA.
2. Tandai `src` sebagai Sources Root dan `test` sebagai Test Sources Root.
3. Tambahkan library JUnit 5.
4. Klik kanan folder `test`, lalu pilih **Run Tests**.
