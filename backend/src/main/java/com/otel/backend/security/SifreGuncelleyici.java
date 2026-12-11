package com.otel.backend.security;

import com.otel.backend.entity.Kullanici;
import com.otel.backend.repository.KullaniciRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;


@Component
public class SifreGuncelleyici implements CommandLineRunner {
    private final KullaniciRepository kullaniciRepository;
    private final PasswordEncoder passwordEncoder;

    public SifreGuncelleyici(KullaniciRepository kullaniciRepository,
                            PasswordEncoder passwordEncoder) {
      this.kullaniciRepository = kullaniciRepository;
      this.passwordEncoder = passwordEncoder;                            
                            
}
@Override 
public void run (String... args ){
    for(Kullanici k: kullaniciRepository.findAll()){
        if(k.getSifre().startsWith("$2b$12$ornek")){
             k.setSifre(passwordEncoder.encode("Sifre123!"));
                kullaniciRepository.save(k);
                System.out.println("Sifre guncellendi: " + k.getKullaniciAdi());
        }
    }
}

}
