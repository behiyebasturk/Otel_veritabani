package com.otel.backend.service;

import com.otel.backend.dto.KayitIstegi;
import com.otel.backend.entity.Kullanici;
import com.otel.backend.entity.Misafir;
import com.otel.backend.entity.Rol;
import com.otel.backend.repository.KullaniciRepository;
import com.otel.backend.repository.MisafirRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.otel.backend.dto.GirisCevabi;
import com.otel.backend.dto.GirisIstegi;
import com.otel.backend.security.JwtService;

@Service
public class AuthService {
    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(KullaniciRepository kullaniciRepository,
                       MisafirRepository misafirRepository,
                       PasswordEncoder passwordEncoder ,
                       JwtService jwtService) {
    this.kullaniciRepository= kullaniciRepository;
    this.misafirRepository = misafirRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;

 }

@Transactional
public void kayitOl(KayitIstegi istek){
    if(bos(istek.kullaniciAdi()) || bos(istek.sifre()) || bos(istek.ad())
    || bos(istek.soyad()) || bos(istek.eposta()) || bos(istek.tcNo())){
    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
    "Kullanici adi,sifre,ad,soyad,eposta ve TC no zorunludur");
    }
    if (istek.sifre().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Sifre en az 6 karakter olmali");
        }
    if (kullaniciRepository.existsByKullaniciAdi(istek.kullaniciAdi())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu kullanici adi alinmis");
        }
    if (misafirRepository.existsByEposta(istek.eposta())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu e-posta zaten kayitli");
        }
    if (misafirRepository.existsByTcNo(istek.tcNo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Bu TC/pasaport no zaten kayitli");
        }
    
        Misafir misafir = new Misafir();
        misafir.setAd(istek.ad());
        misafir.setSoyad(istek.soyad());
        misafir.setTelefon(istek.telefon());
        misafir.setEposta(istek.eposta());
        misafir.setTcNo(istek.tcNo());
        misafir.setDogumTarihi(istek.dogumTarihi());
        misafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(istek.kullaniciAdi());
        kullanici.setSifre(passwordEncoder.encode(istek.sifre()));
        kullanici.setRol(Rol.misafir);
        kullanici.setMisafirId(misafir.getId());
        kullaniciRepository.save(kullanici);
    }
    public GirisCevabi giris(GirisIstegi istek) {
        Kullanici kullanici = kullaniciRepository
                .findByKullaniciAdi(istek.kullaniciAdi())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali"));

        if (!passwordEncoder.matches(istek.sifre(), kullanici.getSifre())) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Kullanici adi veya sifre hatali");
        }

        String token = jwtService.tokenUret(kullanici.getKullaniciAdi(), kullanici.getRol());
        return new GirisCevabi(token, kullanici.getKullaniciAdi(), kullanici.getRol().name());
    }
    private boolean bos(String s) {
        return s == null || s.isBlank();
    }


}



    
