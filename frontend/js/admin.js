const API = 'http://localhost:8080';
const ANAHTAR = 'adminToken';

function token() {
    return localStorage.getItem(ANAHTAR);
}

function mesajGoster(metin, tur) {
    const kutu = document.getElementById('mesaj');
    kutu.textContent = metin;
    kutu.className = 'admin-mesaj ' + tur;
    window.scrollTo({ top: 0, behavior: 'smooth' });
}

// Sunucuya istek atar, hata olursa anlasilir bir mesajla firlatir
async function api(yol, secenek = {}) {
    const cevap = await fetch(API + yol, {
        ...secenek,
        headers: {
            'Content-Type': 'application/json',
            'Authorization': 'Bearer ' + token()
        }
    });

    if (cevap.status === 204) return null;

    let govde = null;
    try { govde = await cevap.json(); } catch (e) { /* bos cevap */ }

    if (!cevap.ok) {
        if (cevap.status === 401) {
            localStorage.removeItem(ANAHTAR);
            throw new Error('Oturum suresi doldu, lutfen tekrar giris yapin.');
        }
        const varsayilan = {
            400: 'Girilen bilgiler gecersiz.',
            403: 'Bu islem icin yetkiniz yok.',
            404: 'Kayit bulunamadi.',
            409: 'Cakisma: ayni kayit zaten var ya da kayda bagli veriler var.'
        };
        throw new Error((govde && govde.message) || varsayilan[cevap.status] || 'Bir hata olustu.');
    }
    return govde;
}

// Sayfa acilisinda: token yoksa giris kutusunu goster, varsa paneli ac
function baslat(panelAc) {
    const giris = document.getElementById('girisKutusu');
    const panel = document.getElementById('panel');

    document.getElementById('cikisBtn').addEventListener('click', (e) => {
        e.preventDefault();
        localStorage.removeItem(ANAHTAR);
        location.reload();
    });

    if (!token()) {
        giris.style.display = 'block';
        panel.style.display = 'none';
        document.getElementById('girisForm').addEventListener('submit', async (e) => {
            e.preventDefault();
            try {
                const cevap = await fetch(API + '/api/auth/giris', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        kullaniciAdi: document.getElementById('kullaniciAdi').value,
                        sifre: document.getElementById('sifre').value
                    })
                });
                if (!cevap.ok) throw new Error('Kullanici adi veya sifre hatali.');
                const veri = await cevap.json();
                if (veri.rol !== 'yonetici') throw new Error('Bu panel sadece yoneticiler icindir.');
                localStorage.setItem(ANAHTAR, veri.token);
                location.reload();
            } catch (hata) {
                mesajGoster(hata.message, 'hata');
            }
        });
        return;
    }

    giris.style.display = 'none';
    panel.style.display = 'block';
    panelAc();
}