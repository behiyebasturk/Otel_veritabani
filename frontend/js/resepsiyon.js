const API_URL = "http://localhost:8080";

const token = localStorage.getItem("token");
const rol = (localStorage.getItem("rol") || "").toLowerCase();

const messageBox = document.getElementById("messageBox");
const dailyList = document.getElementById("dailyList");
const cleaningList = document.getElementById("cleaningList");
const reservationList = document.getElementById("reservationList");
const roomList = document.getElementById("roomList");

const reservationContent = document.getElementById("reservationContent");
const reservationToggleButton = document.getElementById("reservationToggleButton");

const roomContent = document.getElementById("roomContent");
const roomToggleButton = document.getElementById("roomToggleButton");

let reservationsCache = [];
let staysCache = [];
let servicesCache = [];

function showMessage(message, type = "info") {
    messageBox.textContent = message;
    messageBox.className = `reception-message ${type}`;
}

function escapeHtml(value) {
    return String(value ?? "-").replace(/[&<>"']/g, character => ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        '"': "&quot;",
        "'": "&#039;"
    })[character]);
}

async function apiRequest(path, options = {}) {
    const response = await fetch(`${API_URL}${path}`, {
        ...options,
        headers: {
            Authorization: `Bearer ${token}`,
            ...(options.body ? { "Content-Type": "application/json" } : {}),
            ...options.headers
        }
    });

    const text = await response.text();
    let data = text;

    try {
        data = text ? JSON.parse(text) : null;
    } catch {
    
    }

    if (!response.ok) {
        const errorMessage =
            typeof data === "string"
                ? data
                : data?.message || "İşlem gerçekleştirilemedi.";

        throw new Error(errorMessage);
    }

    return data;
}

function getField(item, ...names) {
    for (const name of names) {
        if (item?.[name] !== undefined && item[name] !== null) {
            return item[name];
        }
    }

    return "-";
}

function formatDate(value) {
    if (!value || value === "-") return "-";

    if (Array.isArray(value)) {
        value = value.join("-");
    }

    const datePart = String(value).split("T")[0];
    const parts = datePart.split("-");

    if (parts.length === 3) {
        return `${parts[2]}.${parts[1]}.${parts[0]}`;
    }

    return datePart;
}

function formatMoney(value) {
    return Number(value || 0).toLocaleString("tr-TR", {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2
    }) + " ₺";
}

function formatStatus(value) {
    const statuses = {
        beklemede: "Onay Bekliyor",
        onayli: "Onaylandı",
        tamamlandi: "Tamamlandı",
        iptal: "İptal Edildi"
    };

    return statuses[value] || value || "-";
}

function getStatusClass(value) {
    const classes = {
        beklemede: "",
        onayli: "approved",
        tamamlandi: "completed",
        iptal: "cancelled"
    };

    return classes[value] || "";
}

function formatRoomStatus(value) {
    const statuses = {
        bos: "Boş",
        dolu: "Dolu",
        temizlikte: "Temizlikte",
        bakimda: "Bakımda"
    };

    return statuses[value] || value || "-";
}

reservationToggleButton.addEventListener("click", async () => {
    const willOpen = reservationContent.hidden;

    reservationContent.hidden = !willOpen;

    reservationToggleButton.textContent = willOpen
        ? "Listeyi Kapat"
        : "Rezervasyonları Listele";

    reservationToggleButton.setAttribute(
        "aria-expanded",
        String(willOpen)
    );

    if (willOpen) {
        await loadReservations();
    }
});

roomToggleButton.addEventListener("click", async () => {
    const willOpen = roomContent.hidden;

    roomContent.hidden = !willOpen;

    roomToggleButton.textContent = willOpen
        ? "Oda Listesini Kapat"
        : "Oda Durumlarını Listele";

    roomToggleButton.setAttribute(
        "aria-expanded",
        String(willOpen)
    );

    if (willOpen) {
        await loadRoomList();
    }
});

async function loadDailyList() {
    dailyList.innerHTML = `
        <tr>
            <td colspan="6" class="reception-empty">
                Liste yükleniyor...
            </td>
        </tr>
    `;

    try {
        const data = await apiRequest(
            "/api/resepsiyon/bugun-giris-cikis"
        );

        if (!Array.isArray(data) || data.length === 0) {
            dailyList.innerHTML = `
                <tr>
                    <td colspan="6" class="reception-empty">
                        Bugün için giriş veya çıkış kaydı bulunamadı.
                    </td>
                </tr>
            `;
            return;
        }

        dailyList.innerHTML = data.map(item => {
            const ad = getField(item, "ad", "misafirAdi");
            const soyad = getField(item, "soyad", "misafirSoyadi");

            const guestName =
                `${ad === "-" ? "" : ad} ${soyad === "-" ? "" : soyad}`.trim() || "-";

            return `
                <tr>
                    <td>${escapeHtml(getField(item, "rezervasyon_id", "rezervasyonId", "id"))}</td>
                    <td>${escapeHtml(guestName)}</td>
                    <td>${escapeHtml(getField(item, "oda_no", "odaNo", "odaId"))}</td>
                    <td>${escapeHtml(formatDate(getField(item, "giris_tarihi", "girisTarihi")))}</td>
                    <td>${escapeHtml(formatDate(getField(item, "cikis_tarihi", "cikisTarihi")))}</td>
                    <td>${escapeHtml(getField(item, "islem", "durum"))}</td>
                </tr>
            `;
        }).join("");

    } catch (error) {
        dailyList.innerHTML = `
            <tr>
                <td colspan="6" class="reception-empty">
                    Liste alınamadı: ${escapeHtml(error.message)}
                </td>
            </tr>
        `;
    }
}

async function loadReservations() {
    reservationList.innerHTML = `
        <tr>
            <td colspan="9" class="reception-empty">
                Rezervasyonlar yükleniyor...
            </td>
        </tr>
    `;

    try {
        const data = await apiRequest(
            "/api/resepsiyon/rezervasyonlar"
        );

        if (!Array.isArray(data)) {
            throw new Error("Rezervasyon yanıtı beklenen biçimde değil.");
        }

        reservationsCache = data;
        renderReservations();

    } catch (error) {
        reservationList.innerHTML = `
            <tr>
                <td colspan="9" class="reception-empty">
                    Rezervasyonlar alınamadı: ${escapeHtml(error.message)}
                </td>
            </tr>
        `;

        document.getElementById("reservationCount").textContent =
            "Rezervasyon listesi yüklenemedi.";
    }
}

function renderReservations() {
    const searchText = document
        .getElementById("reservationSearch")
        .value.trim()
        .toLocaleLowerCase("tr-TR");

    const selectedStatus = document
        .getElementById("reservationStatusFilter")
        .value;

    const filtered = reservationsCache.filter(item => {
        const fullName =
            `${item.misafirAdi || ""} ${item.misafirSoyadi || ""}`;

        const searchableText = [
            item.rezervasyonId,
            item.misafirId,
            fullName,
            item.telefon,
            item.odaNo,
            item.durum
        ].join(" ").toLocaleLowerCase("tr-TR");

        return searchableText.includes(searchText) &&
            (selectedStatus === "tumu" || item.durum === selectedStatus);
    });

    filtered.sort((a, b) =>
        Number(a.rezervasyonId) - Number(b.rezervasyonId)
    );

    document.getElementById("reservationCount").textContent =
        `${filtered.length} rezervasyon gösteriliyor.`;

    if (filtered.length === 0) {
        reservationList.innerHTML = `
            <tr>
                <td colspan="9" class="reception-empty">
                    Aramanızla eşleşen rezervasyon bulunamadı.
                </td>
            </tr>
        `;
        return;
    }

    reservationList.innerHTML = filtered.map(item => `
        <tr>
            <td>#${escapeHtml(item.rezervasyonId)}</td>
            <td>${escapeHtml(item.misafirAdi)} ${escapeHtml(item.misafirSoyadi)}</td>
            <td>${escapeHtml(item.telefon)}</td>
            <td>${escapeHtml(item.odaNo)}</td>
            <td>${escapeHtml(formatDate(item.girisTarihi))}</td>
            <td>${escapeHtml(formatDate(item.cikisTarihi))}</td>
            <td>${escapeHtml(item.kisiSayisi)}</td>
            <td>
                <span class="reservation-status ${getStatusClass(item.durum)}">
                    ${escapeHtml(formatStatus(item.durum))}
                </span>
            </td>
            <td>
                <button
                    type="button"
                    class="select-reservation-button"
                    data-reservation-id="${Number(item.rezervasyonId)}">
                    Seç
                </button>
            </td>
        </tr>
    `).join("");
}

reservationList.addEventListener("click", event => {
    const button = event.target.closest("[data-reservation-id]");

    if (!button) return;

    const id = Number(button.dataset.reservationId);

    const reservation = reservationsCache.find(
        item => Number(item.rezervasyonId) === id
    );

    if (!reservation) return;

    document.getElementById("approvalId").value = id;
    document.getElementById("stayReservationId").value = id;
    document.getElementById("stayReservationId").dispatchEvent(new Event("input"));

    showMessage(`#${id} numaralı rezervasyon seçildi.`, "info");

    document.getElementById("approvalForm")
        .scrollIntoView({ behavior: "smooth", block: "center" });
});

async function loadRoomList() {
    roomList.innerHTML = `
        <tr>
            <td colspan="6" class="reception-empty">
                Oda bilgileri yükleniyor...
            </td>
        </tr>
    `;

    try {
        const data = await apiRequest("/api/resepsiyon/odalar");

        if (!Array.isArray(data)) {
            throw new Error("Oda yanıtı beklenen biçimde değil.");
        }

        data.sort((a, b) =>
            String(a.odaNo).localeCompare(
                String(b.odaNo),
                "tr",
                { numeric: true }
            )
        );

        document.getElementById("roomCount").textContent =
            `${data.length} oda listeleniyor.`;

        if (data.length === 0) {
            roomList.innerHTML = `
                <tr>
                    <td colspan="6" class="reception-empty">
                        Oda kaydı bulunamadı.
                    </td>
                </tr>
            `;
            return;
        }

        roomList.innerHTML = data.map(item => {
            const status = String(item.durum || "").toLowerCase();

            return `
                <tr>
                    <td><strong>${escapeHtml(item.odaNo)}</strong></td>
                    <td>${escapeHtml(item.kat)}. kat</td>
                    <td>${escapeHtml(item.odaTipi)}</td>
                    <td>
                        <span class="room-status ${escapeHtml(status)}">
                            ${escapeHtml(formatRoomStatus(status))}
                        </span>
                    </td>
                    <td>${escapeHtml(formatDate(item.sonTemizlikTarihi))}</td>
                    <td>${escapeHtml(item.bekleyenTemizlikSayisi)}</td>
                </tr>
            `;
        }).join("");

    } catch (error) {
        roomList.innerHTML = `
            <tr>
                <td colspan="6" class="reception-empty">
                    Oda bilgileri alınamadı: ${escapeHtml(error.message)}
                </td>
            </tr>
        `;

        document.getElementById("roomCount").textContent =
            "Oda listesi yüklenemedi.";
    }
}

document.getElementById("reservationSearch")
    .addEventListener("input", renderReservations);

document.getElementById("reservationStatusFilter")
    .addEventListener("change", renderReservations);

async function loadTransactionOptions() {
    const extraStaySelect = document.getElementById("extraStayId");
    const paymentStaySelect = document.getElementById("paymentStayId");
    const serviceSelect = document.getElementById("extraServiceId");

    try {
        const [stays, services] = await Promise.all([
            apiRequest("/api/resepsiyon/secenekler/konaklamalar"),
            apiRequest("/api/resepsiyon/secenekler/ek-hizmetler")
        ]);

        staysCache = stays;
        servicesCache = services;

        const activeStays = staysCache.filter(
            item => !item.gercekCikis
        );

        const unpaidStays = staysCache.filter(
            item => !item.odemeYapildi
        );

        extraStaySelect.innerHTML = "";

        if (activeStays.length === 0) {
            extraStaySelect.add(new Option(
                "Aktif konaklama bulunmuyor",
                ""
            ));

            extraStaySelect.disabled = true;
            document.getElementById("extraSubmitButton").disabled = true;

            document.getElementById("extraStayInfo").textContent =
                "Ek hizmet eklemek için önce check-in yapılmış bir konaklama gerekir.";

        } else {
            extraStaySelect.add(new Option("Konaklama seçin", ""));

            activeStays.forEach(item => {
                extraStaySelect.add(new Option(
                    `#${item.konaklamaId} - ${item.misafirAdi} ${item.misafirSoyadi} - Oda ${item.odaNo}`,
                    item.konaklamaId
                ));
            });

            extraStaySelect.disabled = false;
            document.getElementById("extraSubmitButton").disabled = false;

            document.getElementById("extraStayInfo").textContent =
                `${activeStays.length} aktif konaklama bulundu.`;
        }

        serviceSelect.innerHTML = "";
        serviceSelect.add(new Option("Ek hizmet seçin", ""));

        servicesCache.forEach(item => {
            serviceSelect.add(new Option(
                `${item.hizmetAdi} - ${formatMoney(item.birimFiyat)}`,
                item.id
            ));
        });

        paymentStaySelect.innerHTML = "";

        if (unpaidStays.length === 0) {
            paymentStaySelect.add(new Option(
                "Ödeme bekleyen konaklama yok",
                ""
            ));

            paymentStaySelect.disabled = true;
            document.getElementById("paymentSubmitButton").disabled = true;

            document.getElementById("paymentStayInfo").textContent =
                "Listelenecek ödemesiz konaklama bulunmuyor.";

        } else {
            paymentStaySelect.add(new Option("Konaklama seçin", ""));

            unpaidStays.forEach(item => {
                const status = item.gercekCikis
                    ? "Çıkış yapılmış"
                    : "Konaklama devam ediyor";

                paymentStaySelect.add(new Option(
                    `#${item.konaklamaId} - ${item.misafirAdi} ${item.misafirSoyadi} - Oda ${item.odaNo} (${status})`,
                    item.konaklamaId
                ));
            });

            paymentStaySelect.disabled = false;
            document.getElementById("paymentSubmitButton").disabled = false;

            document.getElementById("paymentStayInfo").textContent =
                `${unpaidStays.length} ödemesiz konaklama bulundu.`;
        }

    } catch (error) {
        extraStaySelect.innerHTML =
            '<option value="">Konaklamalar yüklenemedi</option>';

        paymentStaySelect.innerHTML =
            '<option value="">Konaklamalar yüklenemedi</option>';

        serviceSelect.innerHTML =
            '<option value="">Hizmetler yüklenemedi</option>';

        document.getElementById("extraSubmitButton").disabled = true;
        document.getElementById("paymentSubmitButton").disabled = true;

        document.getElementById("extraStayInfo").textContent = error.message;
        document.getElementById("paymentStayInfo").textContent = error.message;
    }
}

document.getElementById("extraServiceId")
    .addEventListener("change", event => {

        const serviceId = Number(event.target.value);

        const service = servicesCache.find(
            item => Number(item.id) === serviceId
        );

        document.getElementById("extraServiceInfo").textContent =
            service
                ? `Birim fiyat: ${formatMoney(service.birimFiyat)}`
                : "";
    });

async function loadCleaningList() {
    cleaningList.innerHTML = `
        <tr>
            <td colspan="6" class="reception-empty">
                Temizlik kayıtları yükleniyor...
            </td>
        </tr>
    `;

    try {
        const data = await apiRequest("/api/resepsiyon/temizlik");

        if (!Array.isArray(data) || data.length === 0) {
            cleaningList.innerHTML = `
                <tr>
                    <td colspan="6" class="reception-empty">
                        Henüz temizlik kaydı bulunmuyor.
                    </td>
                </tr>
            `;
            return;
        }

        cleaningList.innerHTML = data.map(item => {
            const completed = item.durum === "yapildi";

            return `
                <tr>
                    <td>${escapeHtml(item.id)}</td>
                    <td>${escapeHtml(item.odaId)}</td>
                    <td>${escapeHtml(item.personelId)}</td>
                    <td>${escapeHtml(formatDate(item.tarih))}</td>
                    <td>
                        <span class="cleaning-status ${completed ? "done" : ""}">
                            ${completed ? "Tamamlandı" : "Bekliyor"}
                        </span>
                    </td>
                    <td>
                        ${
                            completed
                                ? "—"
                                : `<button
                                    type="button"
                                    class="cleaning-action"
                                    data-cleaning-id="${Number(item.id)}">
                                    Temizliği Tamamla
                                   </button>`
                        }
                    </td>
                </tr>
            `;
        }).join("");

    } catch (error) {
        cleaningList.innerHTML = `
            <tr>
                <td colspan="6" class="reception-empty">
                    Temizlik kayıtları alınamadı: ${escapeHtml(error.message)}
                </td>
            </tr>
        `;
    }
}

cleaningList.addEventListener("click", async event => {
    const button = event.target.closest("[data-cleaning-id]");

    if (!button) return;

    const id = button.dataset.cleaningId;

    button.disabled = true;
    button.textContent = "İşleniyor...";

    try {
        await apiRequest(`/api/resepsiyon/temizlik/${id}/tamamla`, {
            method: "PUT"
        });

        showMessage(`Temizlik kaydı #${id} tamamlandı.`, "success");

        await loadCleaningList();

        if (!roomContent.hidden) {
            await loadRoomList();
        }

    } catch (error) {
        button.disabled = false;
        button.textContent = "Temizliği Tamamla";

        showMessage(error.message, "error");
    }
});

document.getElementById("todayDate").textContent =
    new Date().toLocaleDateString("tr-TR", {
        day: "2-digit",
        month: "long",
        year: "numeric"
    });

document.getElementById("refreshButton")
    .addEventListener("click", async () => {

        const tasks = [
            loadDailyList(),
            loadCleaningList(),
            loadTransactionOptions()
        ];

        if (!reservationContent.hidden) {
            tasks.push(loadReservations());
        }

        if (!roomContent.hidden) {
            tasks.push(loadRoomList());
        }

        await Promise.all(tasks);

        showMessage("Listeler yenilendi.", "success");
    });

document.getElementById("approvalForm")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const id = document.getElementById("approvalId").value;

        try {
            await apiRequest(
                `/api/resepsiyon/rezervasyon/${id}/onayla`,
                { method: "PUT" }
            );

            showMessage("Rezervasyon başarıyla onaylandı.", "success");

            event.target.reset();

            if (!reservationContent.hidden) {
                await loadReservations();
            }

            await loadDailyList();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

const stayActionSelect = document.getElementById("stayAction");

const stayPaymentMethodLabel = document.createElement("label");
stayPaymentMethodLabel.htmlFor = "stayPaymentMethod";
stayPaymentMethodLabel.textContent = "Check-out Ödeme Yöntemi";
stayPaymentMethodLabel.hidden = true;

const stayPaymentMethodSelect = document.createElement("select");
stayPaymentMethodSelect.id = "stayPaymentMethod";
stayPaymentMethodSelect.required = false;
stayPaymentMethodSelect.hidden = true;
stayPaymentMethodSelect.innerHTML = `
    <option value="nakit">Nakit</option>
    <option value="kart">Kart</option>
`;

stayActionSelect.insertAdjacentElement("afterend", stayPaymentMethodLabel);
stayPaymentMethodLabel.insertAdjacentElement("afterend", stayPaymentMethodSelect);

function updateStayPaymentMethodVisibility() {
    const isCheckout = stayActionSelect.value === "check-out";
    stayPaymentMethodLabel.hidden = !isCheckout;
    stayPaymentMethodSelect.hidden = !isCheckout;
    stayPaymentMethodSelect.required = isCheckout;
}

stayActionSelect.addEventListener("change", updateStayPaymentMethodVisibility);
updateStayPaymentMethodVisibility();

const stayTotalInfo = document.createElement("small");
stayTotalInfo.className = "form-hint";
document.querySelector("#stayForm button[type=submit]").before(stayTotalInfo);

let tutarIstegiNo = 0;

async function showStayTotal() {
    const istekNo = ++tutarIstegiNo;
    const id = document.getElementById("stayReservationId").value;
    stayTotalInfo.textContent = "";

    if (stayActionSelect.value !== "check-out" || !id) {
        return;
    }

    try {
        const t = await apiRequest(`/api/resepsiyon/konaklama/${id}/tutar`);
        if (istekNo === tutarIstegiNo) {
            stayTotalInfo.textContent =
                `Oda: ${t.odaUcreti} TL + Ek hizmet: ${t.ekHizmet} TL = Toplam: ${t.toplam} TL`;
        }
    } catch (error) {
        if (istekNo === tutarIstegiNo) {
            stayTotalInfo.textContent = error.message;
        }
    }
}

stayActionSelect.addEventListener("change", showStayTotal);
document.getElementById("stayReservationId").addEventListener("input", showStayTotal);
document.getElementById("stayForm").addEventListener("reset", () => {
    tutarIstegiNo++;
    stayTotalInfo.textContent = "";
});

document.getElementById("stayForm")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const id = document.getElementById("stayReservationId").value;
        const action = stayActionSelect.value;
        const paymentMethod = stayPaymentMethodSelect.value;

        let path = `/api/resepsiyon/konaklama/${id}/${action}`;

        if (action === "check-out") {
            path += `?odemeYontemi=${encodeURIComponent(paymentMethod)}`;
        }

        try {
            const result = await apiRequest(path, {
                method: "POST"
            });

            if (action === "check-in") {
                showMessage(
                    `Check-in başarılı. Konaklama ID: ${result.id}`,
                    "success"
                );
            } else {
                showMessage(
                    `Check-out, ödeme ve temizlik işlemleri tek transaction içinde tamamlandı. Konaklama ID: ${result.id}`,
                    "success"
                );
            }

            event.target.reset();
            updateStayPaymentMethodVisibility();

            await loadDailyList();
            await loadCleaningList();
            await loadTransactionOptions();

            if (!reservationContent.hidden) {
                await loadReservations();
            }

            if (!roomContent.hidden) {
                await loadRoomList();
            }

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

document.getElementById("extraForm")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const stayId = document.getElementById("extraStayId").value;
        const serviceId = Number(
            document.getElementById("extraServiceId").value
        );
        const quantity = Number(
            document.getElementById("extraQuantity").value
        );

        if (!stayId || !serviceId || quantity < 1) {
            showMessage("Lütfen geçerli konaklama, hizmet ve adet seçin.", "error");
            return;
        }

        try {
            await apiRequest(
                `/api/resepsiyon/konaklama/${stayId}/ek-hizmet`,
                {
                    method: "POST",
                    body: JSON.stringify({
                        ekHizmetId: serviceId,
                        adet: quantity
                    })
                }
            );

            showMessage("Ek hizmet başarıyla eklendi.", "success");

            event.target.reset();
            document.getElementById("extraQuantity").value = 1;

            await loadTransactionOptions();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

document.getElementById("paymentForm")
    .addEventListener("submit", async event => {
        event.preventDefault();

        const stayId = document.getElementById("paymentStayId").value;
        const method = document.getElementById("paymentMethod").value;

        if (!stayId) {
            showMessage("Lütfen ödeme alınacak konaklamayı seçin.", "error");
            return;
        }

        try {
            await apiRequest(
                `/api/resepsiyon/konaklama/${stayId}/odeme?odemeYontemi=${encodeURIComponent(method)}`,
                { method: "POST" }
            );

            showMessage("Ödeme kaydı başarıyla oluşturuldu.", "success");

            event.target.reset();

            await loadTransactionOptions();

        } catch (error) {
            showMessage(error.message, "error");
        }
    });

document.getElementById("logoutButton")
    .addEventListener("click", event => {
        event.preventDefault();

        localStorage.removeItem("token");
        localStorage.removeItem("kullaniciAdi");
        localStorage.removeItem("rol");

        window.location.href = "login.html";
    });

if (!token) {
    alert("Bu sayfayı görüntülemek için giriş yapmalısınız.");
    window.location.href = "login.html";

} else if (rol !== "resepsiyon" && rol !== "yonetici") {
    alert("Bu sayfaya erişim yetkiniz bulunmuyor.");
    window.location.href = "index.html";

} else {
    loadDailyList();
    loadCleaningList();
    loadTransactionOptions();
}