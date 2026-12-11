
const API_URL = "http://localhost:8080";

// Kayıt işlemi
const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const kullanici = {
            kullaniciAdi: document.getElementById("kullaniciAdi").value,
            sifre: document.getElementById("sifre").value,
            ad: document.getElementById("ad").value,
            soyad: document.getElementById("soyad").value,
            telefon: document.getElementById("telefon").value,
            eposta: document.getElementById("eposta").value,
            tcNo: document.getElementById("tcNo").value,
            dogumTarihi: document.getElementById("dogumTarihi").value
        };

        try {
            const response = await fetch(`${API_URL}/api/auth/kayit`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(kullanici)
            });

            const sonuc = await response.json();

            if (!response.ok) {
                alert(sonuc.message || sonuc.mesaj || "Kayıt işlemi başarısız.");
                return;
            }

            alert("Kayıt başarılı! Giriş sayfasına yönlendiriliyorsunuz.");
            window.location.href = "login.html";

        } catch (error) {
            console.error("Kayıt hatası:", error);
            alert("Sunucuya bağlanılamadı. Backend çalışıyor mu?");
        }
    });
}


// Giriş işlemi
const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const kullanici = {
            kullaniciAdi: document.getElementById("kullaniciAdi").value,
            sifre: document.getElementById("sifre").value
        };

        try {
            const response = await fetch(`${API_URL}/api/auth/giris`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(kullanici)
            });

            const sonuc = await response.json();

            if (!response.ok) {
                alert(sonuc.message || sonuc.mesaj || "Kullanıcı adı veya şifre hatalı.");
                return;
            }

            const token = sonuc.token || sonuc.accessToken;

            if (!token) {
                console.error("Giriş yanıtı:", sonuc);
                alert("Giriş yanıtında token bulunamadı.");
                return;
            }

            localStorage.setItem("token", token);
            localStorage.setItem("kullaniciAdi", sonuc.kullaniciAdi || kullanici.kullaniciAdi);
            localStorage.setItem("rol", sonuc.rol || "");

            alert("Giriş başarılı!");
            window.location.href = "index.html";

        } catch (error) {
            console.error("Giriş hatası:", error);
            alert("Sunucuya bağlanılamadı. Backend çalışıyor mu?");
        }
    });
}
