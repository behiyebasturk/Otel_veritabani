
const API_URL = "http://localhost:8080";

// TARİH KONTROLÜ
const checkin = document.getElementById("checkin");
const checkout = document.getElementById("checkout");

if (checkin && checkout) {
    const today = new Date().toISOString().split("T")[0];

    checkin.min = today;
    checkout.min = today;

    checkin.addEventListener("change", function () {
        checkout.min = checkin.value;

        if (checkout.value && checkout.value <= checkin.value) {
            checkout.value = "";
        }
    });
}

// REZERVASYON FORMU
const reservationForm = document.getElementById("reservationForm");

if (reservationForm) {
    reservationForm.addEventListener("submit", function (event) {
        event.preventDefault();

        if (!checkin.value || !checkout.value) {
            alert("Lütfen giriş ve çıkış tarihlerini seçin.");
            return;
        }

        if (checkout.value <= checkin.value) {
            alert("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
            return;
        }

        const rezervasyonBilgisi = {
            girisTarihi: checkin.value,
            cikisTarihi: checkout.value,
            misafirSayisi: document.getElementById("guests").value
        };

        sessionStorage.setItem(
            "rezervasyonBilgisi",
            JSON.stringify(rezervasyonBilgisi)
        );

        alert("Bilgileriniz alındı. Müsaitlik kontrolünü backend'e bağlayacağız.");
    });
}

// KAYIT FORMU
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

// GİRİŞ FORMU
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
                alert("Giriş yanıtında token bulunamadı. Backend yanıtını kontrol etmeliyiz.");
                return;
            }

            localStorage.setItem("token", token);
            localStorage.setItem(
                "kullaniciAdi",
                sonuc.kullaniciAdi || kullanici.kullaniciAdi
            );
            localStorage.setItem("rol", sonuc.rol || "");

            alert("Giriş başarılı!");
            window.location.href = "index.html";

        } catch (error) {
            console.error("Giriş hatası:", error);
            alert("Sunucuya bağlanılamadı. Backend çalışıyor mu?");
        }
    });
}
