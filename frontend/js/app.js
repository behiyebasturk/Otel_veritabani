const API_URL = "http://localhost:8080";

/* =====================================================
   YARDIMCI FONKSİYONLAR
===================================================== */

function getValue(...ids) {
    for (const id of ids) {
        const element = document.getElementById(id);

        if (element) {
            return element.value.trim();
        }
    }

    return "";
}

function getElement(...ids) {
    for (const id of ids) {
        const element = document.getElementById(id);

        if (element) {
            return element;
        }
    }

    return null;
}


/* =====================================================
   TARİH AYARLARI
===================================================== */

const checkin = document.getElementById("checkin");
const checkout = document.getElementById("checkout");

if (checkin && checkout) {

    const bugun = new Date();
    const yil = bugun.getFullYear();
    const ay = String(bugun.getMonth() + 1).padStart(2, "0");
    const gun = String(bugun.getDate()).padStart(2, "0");

    const bugununTarihi = `${yil}-${ay}-${gun}`;

    checkin.min = bugununTarihi;
    checkout.min = bugununTarihi;

    checkin.addEventListener("change", function () {

        checkout.min = checkin.value;

        if (checkout.value && checkout.value <= checkin.value) {
            checkout.value = "";
        }

    });

}


/* =====================================================
   MÜSAİT ODA ARAMA
===================================================== */

const reservationForm = document.getElementById("reservationForm");

if (reservationForm) {

    reservationForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const giris = checkin?.value;
        const cikis = checkout?.value;
        const kisiSayisi = document.getElementById("guests")?.value;

        if (!giris || !cikis || !kisiSayisi) {
            alert("Lütfen tüm alanları doldurun.");
            return;
        }

        if (cikis <= giris) {
            alert("Çıkış tarihi giriş tarihinden sonra olmalıdır.");
            return;
        }

        const resultsSection = document.getElementById("searchResults");
        const roomResults = document.getElementById("roomResults");
        const searchMessage = document.getElementById("searchMessage");

        if (resultsSection) {
            resultsSection.style.display = "block";
        }

        if (searchMessage) {
            searchMessage.textContent = "Uygun odalar aranıyor...";
        }

        if (roomResults) {
            roomResults.innerHTML = "";
        }

        try {

            const params = new URLSearchParams({
                giris: giris,
                cikis: cikis,
                kisiSayisi: kisiSayisi
            });

            const tipElement = document.getElementById("roomType");

            if (tipElement && tipElement.value) {
                params.append("tip", tipElement.value);
            }

            const response = await fetch(
                `${API_URL}/api/odalar/musait?${params.toString()}`
            );

            if (!response.ok) {
                throw new Error("Odalar getirilirken bir hata oluştu.");
            }

            const odalar = await response.json();

            const rezervasyonBilgisi = {
                girisTarihi: giris,
                cikisTarihi: cikis,
                misafirSayisi: kisiSayisi
            };

            sessionStorage.setItem(
                "rezervasyonBilgisi",
                JSON.stringify(rezervasyonBilgisi)
            );

            if (!odalar || odalar.length === 0) {

                if (searchMessage) {
                    searchMessage.textContent =
                        "Seçtiğiniz tarihlerde uygun oda bulunamadı.";
                }

                return;
            }

            if (searchMessage) {
                searchMessage.textContent =
                    `${odalar.length} adet uygun oda bulundu.`;
            }

            if (roomResults) {

                roomResults.innerHTML = odalar.map(oda => `

                    <article class="available-room-card">

                        <span class="room-type">
                            ${oda.tipAdi.toUpperCase()}
                        </span>

                        <h3>
                            ${oda.odaNo} Numaralı Oda
                        </h3>

                        <div class="room-details">

                            <p>
                                Kat: ${oda.kat}
                            </p>

                            <p>
                                Kapasite: ${oda.kapasite} Kişi
                            </p>

                            <p>
                                Konaklama: ${oda.geceSayisi} Gece
                            </p>

                            <p>
                                Gecelik Ortalama:
                                ${oda.ortGecelikFiyat} TL
                            </p>

                        </div>

                        <div class="room-total-price">
                            Toplam:
                            ${oda.toplamFiyat} TL
                        </div>

                        <button
                            type="button"
                            class="reserve-room-btn"
                            data-oda-id="${oda.odaId}">
                            Rezervasyon Yap
                        </button>

                    </article>

                `).join("");

            }

        } catch (error) {

            console.error("Oda arama hatası:", error);

            if (searchMessage) {
                searchMessage.textContent =
                    "Odalar aranırken bir hata oluştu.";
            }

            alert(error.message);

        }

    });

}


/* =====================================================
   REZERVASYON OLUŞTURMA
===================================================== */

const roomResults = document.getElementById("roomResults");

if (roomResults) {

    roomResults.addEventListener("click", async function (event) {

        const button = event.target.closest(".reserve-room-btn");

        if (!button) {
            return;
        }

        const token = localStorage.getItem("token");

        if (!token) {

            alert("Rezervasyon yapabilmek için önce giriş yapmalısınız.");

            window.location.href = "login.html";

            return;
        }

        const bilgi = sessionStorage.getItem("rezervasyonBilgisi");

        if (!bilgi) {

            alert("Rezervasyon bilgileri bulunamadı. Lütfen tekrar oda arayın.");

            return;
        }

        const rezervasyonBilgisi = JSON.parse(bilgi);

        const istek = {

            odaId: Number(button.dataset.odaId),

            girisTarihi: rezervasyonBilgisi.girisTarihi,

            cikisTarihi: rezervasyonBilgisi.cikisTarihi,

            kisiSayisi: Number(rezervasyonBilgisi.misafirSayisi)

        };

        button.disabled = true;
        button.textContent = "İşleniyor...";

        try {

            const response = await fetch(
                `${API_URL}/api/misafir/rezervasyon`,
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json",
                        "Authorization": `Bearer ${token}`
                    },

                    body: JSON.stringify(istek)
                }
            );

            const sonuc = await response.text();

            if (!response.ok) {
                throw new Error(
                    sonuc || "Rezervasyon oluşturulamadı."
                );
            }

            alert("Rezervasyon talebiniz başarıyla oluşturuldu!");

            console.log("Rezervasyon sonucu:", sonuc);

        } catch (error) {

            console.error("Rezervasyon hatası:", error);

            alert(error.message || "Bir hata oluştu.");

        } finally {

            button.disabled = false;
            button.textContent = "Rezervasyon Yap";

        }

    });

}


/* =====================================================
   ÜYE KAYIT
===================================================== */

const registerForm = document.getElementById("registerForm");

if (registerForm) {

    registerForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const kullaniciAdi = getValue(
            "registerUsername",
            "kullaniciAdi"
        );

        const sifre = getValue(
            "registerPassword",
            "sifre"
        );

        const ad = getValue("registerName", "ad");

        const soyad = getValue("registerSurname", "soyad");

        const telefon = getValue("registerPhone", "telefon");

        const eposta = getValue("registerEmail", "eposta");

        const tcNo = getValue("registerTc", "tcNo");

        const dogumTarihi = getValue(
            "registerBirthDate",
            "dogumTarihi"
        );

        const istek = {
            kullaniciAdi,
            sifre,
            ad,
            soyad,
            telefon,
            eposta,
            tcNo,
            dogumTarihi
        };

        try {

            const response = await fetch(
                `${API_URL}/api/auth/kayit`,
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(istek)
                }
            );

            const sonuc = await response.text();

            if (!response.ok) {
                throw new Error(sonuc || "Kayıt işlemi başarısız.");
            }

            alert("Kayıt işleminiz başarıyla tamamlandı!");

            window.location.href = "login.html";

        } catch (error) {

            console.error("Kayıt hatası:", error);

            alert(error.message);

        }

    });

}


/* =====================================================
   ÜYE GİRİŞ
===================================================== */

const loginForm = document.getElementById("loginForm");

if (loginForm) {

    loginForm.addEventListener("submit", async function (event) {

        event.preventDefault();

        const kullaniciAdi = getValue(
            "loginUsername",
            "kullaniciAdi"
        );

        const sifre = getValue(
            "loginPassword",
            "sifre"
        );

        const istek = {
            kullaniciAdi,
            sifre
        };

        try {

            const response = await fetch(
                `${API_URL}/api/auth/giris`,
                {
                    method: "POST",

                    headers: {
                        "Content-Type": "application/json"
                    },

                    body: JSON.stringify(istek)
                }
            );

            const sonuc = await response.json();

            if (!response.ok) {
                throw new Error(
                    sonuc.message || "Giriş başarısız."
                );
            }

            const token = sonuc.token || sonuc.accessToken;

            if (!token) {
                throw new Error("Giriş token bilgisi alınamadı.");
            }

            localStorage.setItem("token", token);

            localStorage.setItem(
                "kullaniciAdi",
                sonuc.kullaniciAdi
            );

            localStorage.setItem(
                "rol",
                sonuc.rol
            );

            alert("Giriş başarılı!");

            window.location.href = "index.html";

        } catch (error) {

            console.error("Giriş hatası:", error);

            alert(error.message);

        }

    });

}