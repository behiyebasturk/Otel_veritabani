
const API_URL = "http://localhost:8080";

/* GENEL YARDIMCI FONKSİYONLAR */

function getValue(...ids) {
    for (const id of ids) {
        const element = document.getElementById(id);
        if (element) return element.value.trim();
    }
    return "";
}

/* TARİH KONTROLLERİ */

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

/* ODA VE KAT VERİLERİ */

let bulunanOdalar = [];
let katListesi = [];
let aktifKatIndex = 0;
let katVerileri = {};

const roomResults = document.getElementById("roomResults");

/* RESEPSİYON MESAJI VE ANİMASYONU */

let receptionistTimer;

function resepsiyonMesajiGoster(mesaj, animasyon = false) {
    const receptionist = roomResults?.querySelector(".reception-character");
    const message = roomResults?.querySelector(".reception-message-text");

    if (!receptionist || !message) return;

    clearTimeout(receptionistTimer);

    message.textContent = mesaj;

    if (animasyon) {
        receptionist.classList.remove("hand-over");
        void receptionist.offsetWidth;
        receptionist.classList.add("hand-over");
    }

    receptionistTimer = setTimeout(() => {
        receptionist.classList.remove("hand-over");
        message.textContent = "Sizin için uygun odaları hazırladım.";
    }, 3500);
}

/* RESEPSİYON VE KAT EKRANI */

function odalariGoster(odalar) {
    if (!roomResults) return;

    bulunanOdalar = odalar;
    katVerileri = {};

    odalar.forEach(oda => {
        const kat = Number(oda.kat ?? 0);

        if (!katVerileri[kat]) {
            katVerileri[kat] = [];
        }

        katVerileri[kat].push(oda);
    });

    katListesi = Object.keys(katVerileri).sort(
        (a, b) => Number(a) - Number(b)
    );

    aktifKatIndex = 0;

    roomResults.innerHTML = `
        <div class="reception-layout">

            <aside class="reception-character">

                <div class="reception-brand">
                    <span class="reception-brand-name">TURKUAZ</span>
                    <span class="reception-brand-subtitle">HOTEL</span>
                </div>

                <div class="reception-scene">

                    <img
                        class="reception-avatar reception-avatar-normal"
                        src="images/resepsiyonist.png"
                        alt="Turkuaz Hotel resepsiyon görevlisi"
                    >

                    <img
                        class="reception-avatar reception-avatar-card"
                        src="images/resepsiyonist-kart.png"
                        alt="Resepsiyon görevlisi oda kartını uzatıyor"
                    >

                </div>

                <div class="reception-message">
                    <strong>Hoş geldiniz!</strong>
                    <p class="reception-message-text">
                        Sizin için uygun odaları hazırladım.
                    </p>
                </div>

            </aside>

            <section class="room-floor-panel">

                <div class="floor-selector">

                    <button
                        type="button"
                        class="floor-change-button"
                        id="previousFloor"
                        aria-label="Önceki kat">
                        ‹
                    </button>

                    <div class="floor-current">
                        <span class="floor-current-icon">▤</span>
                        <strong id="currentFloorName"></strong>
                        <span class="floor-count" id="currentFloorCount"></span>
                    </div>

                    <button
                        type="button"
                        class="floor-change-button"
                        id="nextFloor"
                        aria-label="Sonraki kat">
                        ›
                    </button>

                </div>

                <div
                    class="floor-room-list"
                    id="activeFloorRooms">
                </div>

                <div class="floor-position">
                    <span id="floorPositionText"></span>

                    <div class="floor-position-line">
                        <span id="floorPositionProgress"></span>
                    </div>
                </div>

            </section>

        </div>
    `;

    katVerileriniGoster();
}

/* ODA KARTI */

function odaKartiOlustur(oda) {
    return `
        <article class="available-room-card">

            <div class="room-key-hole"></div>

            <div class="room-key-content">

                <span class="room-type">
                    ${oda.tipAdi.toUpperCase()}
                </span>

                <h3>${oda.odaNo}</h3>

                <span class="room-key-caption">
                    ODA NUMARASI
                </span>

            </div>

            <div class="room-key-details">

                <p>♙ ${oda.kapasite} kişilik</p>
                <p>◷ ${oda.geceSayisi} gece</p>
                <p>${oda.ortGecelikFiyat} TL / gece</p>

                <div class="room-total-price">
                    Toplam: ${oda.toplamFiyat} TL
                </div>

                <button
                    type="button"
                    class="reserve-room-btn"
                    data-oda-id="${oda.odaId}">
                    Rezervasyon Yap <span>›</span>
                </button>

            </div>

        </article>
    `;
}

/* SEÇİLİ KATIN ODALARINI GÖSTER */

function katVerileriniGoster() {
    if (katListesi.length === 0) return;

    const kat = katListesi[aktifKatIndex];
    const odalar = katVerileri[kat] || [];

    const floorName = document.getElementById("currentFloorName");
    const floorCount = document.getElementById("currentFloorCount");
    const floorRooms = document.getElementById("activeFloorRooms");
    const previousButton = document.getElementById("previousFloor");
    const nextButton = document.getElementById("nextFloor");
    const positionText = document.getElementById("floorPositionText");
    const positionProgress = document.getElementById("floorPositionProgress");

    if (floorName) {
        floorName.textContent = `${kat}. KAT`;
    }

    if (floorCount) {
        floorCount.textContent = `${odalar.length} müsait oda`;
    }

    if (floorRooms) {
        floorRooms.innerHTML = odalar.map(odaKartiOlustur).join("");

        floorRooms.classList.remove("floor-changing");
        void floorRooms.offsetWidth;
        floorRooms.classList.add("floor-changing");
    }

    if (previousButton) {
        previousButton.disabled = aktifKatIndex === 0;
    }

    if (nextButton) {
        nextButton.disabled = aktifKatIndex === katListesi.length - 1;
    }

    if (positionText) {
        positionText.textContent =
            `${aktifKatIndex + 1} / ${katListesi.length} kat`;
    }

    if (positionProgress) {
        const oran = ((aktifKatIndex + 1) / katListesi.length) * 100;
        positionProgress.style.width = `${oran}%`;
    }
}

/* KAT GEÇİŞLERİ */

if (roomResults) {
    roomResults.addEventListener("click", function (event) {
        const previousButton = event.target.closest("#previousFloor");
        const nextButton = event.target.closest("#nextFloor");

        if (!previousButton && !nextButton) return;

        if (previousButton && aktifKatIndex > 0) {
            aktifKatIndex--;
        }

        if (nextButton && aktifKatIndex < katListesi.length - 1) {
            aktifKatIndex++;
        }

        katVerileriniGoster();
    });
}

/* MÜSAİTLİK ARAMA */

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
                giris,
                cikis,
                kisiSayisi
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
                bulunanOdalar = [];
                katListesi = [];
                katVerileri = {};

                if (searchMessage) {
                    searchMessage.textContent =
                        "Seçtiğiniz tarihlerde uygun oda bulunamadı.";
                }

                roomResults.innerHTML = `
                    <div class="no-available-rooms">
                        Seçtiğiniz tarihlerde müsait oda bulunamadı.
                    </div>
                `;

                return;
            }

            if (searchMessage) {
                searchMessage.textContent =
                    `${odalar.length} adet uygun oda bulundu.`;
            }

            odalariGoster(odalar);

            if (resultsSection) {
                resultsSection.scrollIntoView({
                    behavior: "smooth",
                    block: "start"
                });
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

/* REZERVASYON OLUŞTURMA */

if (roomResults) {
    roomResults.addEventListener("click", async function (event) {
        const button = event.target.closest(".reserve-room-btn");

        if (!button) return;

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

        const selectedCard = button.closest(".available-room-card");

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
                throw new Error(sonuc || "Rezervasyon oluşturulamadı.");
            }

            if (selectedCard) {
                selectedCard.classList.add("room-selected");
            }

            /* REZERVASYON BAŞARILI: KADIN KARTI UZATIYOR */

            resepsiyonMesajiGoster(
                "Rezervasyonunuz hazır! Oda kartınızı buyurun.",
                true
            );

            console.log("Rezervasyon sonucu:", sonuc);

        } catch (error) {
            console.error("Rezervasyon hatası:", error);
            alert(error.message || "Bir hata oluştu.");

        } finally {
            button.disabled = false;
            button.innerHTML = 'Rezervasyon Yap <span>›</span>';
        }
    });
}

/* KAYIT İŞLEMİ */

const registerForm = document.getElementById("registerForm");

if (registerForm) {
    registerForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const kullaniciAdi = getValue("registerUsername", "kullaniciAdi");
        const sifre = getValue("registerPassword", "sifre");
        const ad = getValue("registerName", "ad");
        const soyad = getValue("registerSurname", "soyad");
        const telefon = getValue("registerPhone", "telefon");
        const eposta = getValue("registerEmail", "eposta");
        const tcNo = getValue("registerTc", "tcNo");
        const dogumTarihi = getValue("registerBirthDate", "dogumTarihi");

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

/* GİRİŞ İŞLEMİ */

const loginForm = document.getElementById("loginForm");

if (loginForm) {
    loginForm.addEventListener("submit", async function (event) {
        event.preventDefault();

        const kullaniciAdi = getValue("loginUsername", "kullaniciAdi");
        const sifre = getValue("loginPassword", "sifre");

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
                throw new Error(sonuc.message || "Giriş başarısız.");
            }

            const token = sonuc.token || sonuc.accessToken;

            if (!token) {
                throw new Error("Giriş token bilgisi alınamadı.");
            }

            localStorage.setItem("token", token);
            localStorage.setItem("kullaniciAdi", sonuc.kullaniciAdi);
            localStorage.setItem("rol", sonuc.rol);

            alert("Giriş başarılı!");
            window.location.href = "index.html";

        } catch (error) {
            console.error("Giriş hatası:", error);
            alert(error.message);
        }
    });
}
