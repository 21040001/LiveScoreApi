package com.APi.LiveScore.config;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;

import jakarta.annotation.PostConstruct;

/**
 * Firebase gizli anahtarı artık projenin içinde DEĞİL. Sırayla şuralara bakılır:
 *
 *  1. FIREBASE_CREDENTIALS ortam değişkeni  → JSON dosyasının içeriğinin tamamı
 *  2. FIREBASE_CREDENTIALS_FILE ortam değişkeni → dosyanın yolu
 *  3. /etc/secrets/firebase-service-account.json → Render "Secret File" varsayılan yeri
 *  4. src/main/resources/firebase-service-account.json → sadece kendi bilgisayarında
 *     geliştirme için (.gitignore'da, GitHub'a gitmez)
 */
@Configuration
public class FirebaseConfig {

    private static final String FILE_NAME = "firebase-service-account.json";

    @PostConstruct
    public void initialize() {
        if (!FirebaseApp.getApps().isEmpty()) return;
        try (InputStream serviceAccount = openCredentials()) {
            if (serviceAccount == null) {
                System.err.println("⚠️ Firebase anahtarı bulunamadı: bildirimler gönderilmeyecek. "
                        + "FIREBASE_CREDENTIALS ortam değişkenini ya da Render Secret File'ı ekleyin.");
                return;
            }
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                    .build();
            FirebaseApp.initializeApp(options);
            System.out.println("Firebase bağlantısı başarıyla kuruldu!");
        } catch (IOException e) {
            System.err.println("⚠️ Firebase başlatılamadı: " + e.getMessage());
        }
    }

    private InputStream openCredentials() throws IOException {
        String json = System.getenv("FIREBASE_CREDENTIALS");
        if (json != null && !json.isBlank()) {
            System.out.println("Firebase anahtarı: FIREBASE_CREDENTIALS ortam değişkeni");
            return new ByteArrayInputStream(json.trim().getBytes(StandardCharsets.UTF_8));
        }
        String file = System.getenv("FIREBASE_CREDENTIALS_FILE");
        if (file != null && !file.isBlank() && Files.isReadable(Path.of(file.trim()))) {
            System.out.println("Firebase anahtarı: " + file.trim());
            return new FileInputStream(file.trim());
        }
        Path renderSecret = Path.of("/etc/secrets", FILE_NAME);
        if (Files.isReadable(renderSecret)) {
            System.out.println("Firebase anahtarı: " + renderSecret);
            return new FileInputStream(renderSecret.toFile());
        }
        ClassPathResource local = new ClassPathResource(FILE_NAME);
        if (local.exists()) {
            System.out.println("Firebase anahtarı: proje içindeki dosya (sadece geliştirme)");
            return local.getInputStream();
        }
        return null;
    }
}
