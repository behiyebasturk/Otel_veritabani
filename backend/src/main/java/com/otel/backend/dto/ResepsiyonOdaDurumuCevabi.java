
package com.otel.backend.dto;

import java.time.LocalDate;

public record ResepsiyonOdaDurumuCevabi(
        Integer odaId,
        String odaNo,
        Integer kat,
        String odaTipi,
        String durum,
        LocalDate sonTemizlikTarihi,
        Integer bekleyenTemizlikSayisi
) {
}
