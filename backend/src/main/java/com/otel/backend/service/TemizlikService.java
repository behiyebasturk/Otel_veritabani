
package com.otel.backend.service;

import com.otel.backend.entity.*;
import com.otel.backend.repository.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TemizlikService {

    private final TemizlikKaydiRepository temizlikRepository;
    private final OdaRepository odaRepository;
    private final KullaniciRepository kullaniciRepository;

    public TemizlikService(
            TemizlikKaydiRepository temizlikRepository,
            OdaRepository odaRepository,
            KullaniciRepository kullaniciRepository) {

        this.temizlikRepository = temizlikRepository;
        this.odaRepository = odaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    private Kullanici yetkiKontrolEt(String kullaniciAdi) {

        Kullanici personel = kullaniciRepository
                .findByKullaniciAdi(kullaniciAdi)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kullanıcı bulunamadı"
                ));

        if (personel.getRol() != Rol.resepsiyon &&
            personel.getRol() != Rol.yonetici) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bu işlem için yetkiniz yok"
            );
        }

        return personel;
    }

    // TEMİZLİK KAYITLARINI LİSTELE
    @Transactional(readOnly = true)
    public List<TemizlikKaydi> listele(String kullaniciAdi) {

        yetkiKontrolEt(kullaniciAdi);

        return temizlikRepository.findAll(
                Sort.by(Sort.Direction.DESC, "id")
        );
    }

    // TEMİZLİĞİ TAMAMLA
    @Transactional
    public TemizlikKaydi tamamla(Integer id, String kullaniciAdi) {

        yetkiKontrolEt(kullaniciAdi);

        TemizlikKaydi kayit = temizlikRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Temizlik kaydı bulunamadı"
                ));

        if (!"bekliyor".equals(kayit.getDurum())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu temizlik kaydı zaten tamamlanmış"
            );
        }

        Oda oda = odaRepository.findById(kayit.getOdaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Oda bulunamadı"
                ));

        kayit.setDurum("yapildi");
        // Dolu veya bakimdaki oda bos yapilmamali.
        if (oda.getDurum() == OdaDurum.temizlikte) {
            oda.setDurum(OdaDurum.bos);
            odaRepository.save(oda);
        }

        return temizlikRepository.save(kayit);
    }
}
