# NaskahKu — Versi Website Statis

Folder `naskahku-web/` berisi website statis murni (**HTML, CSS, JavaScript**) yang siap langsung diunggah ke **Netlify** maupun **Cloudflare Pages** tanpa proses *build*.

## Cara Upload ke Netlify (Paling Cepat)
1. Unduh / salin folder **`naskahku-web`** ke komputer Anda.
2. Buka [https://app.netlify.com/drop](https://app.netlify.com/drop) dan masuk ke akun Netlify.
3. Seret dan lepas (*drag & drop*) folder **`naskahku-web`** ke area unggah.
4. Selesai! Netlify langsung memberikan alamat URL HTTPS untuk website Anda.

## Cara Upload ke Cloudflare Pages
1. Buka dashboard **Cloudflare** → **Workers & Pages** → **Create** → **Pages** → **Upload assets**.
2. Beri nama proyek (mis. `naskahku`), lalu unggah isi folder **`naskahku-web`** (atau file `.zip` dari isi folder tersebut).
3. Klik **Deploy site**. Selesai!

## Catatan Data & API Key Gemini
- Semua novel, bab, catatan, progres harian, dan pengaturan tersimpan secara lokal di browser (`localStorage`).
- Gunakan menu **Pengaturan → Cadangan Data → Ekspor JSON** secara berkala untuk memindahkan atau mengamankan naskah.
- Fitur **AI Gemini** bersifat opsional: masukkan API key Gemini Anda sendiri di menu **Pengaturan**. Kunci hanya disimpan di browser Anda sendiri dan tidak tertanam di kode website.
