# Stok ve Depo Yönetim Sistemi

Java (Spring Boot) ve PostgreSQL kullanılarak geliştirilmiş rol tabanlı stok ve depo yönetim uygulaması.

## Teknolojiler
- Java 17, Spring Boot 3.3.5 (Web, Data JPA, Security, Thymeleaf)
- PostgreSQL (Stored Procedure & Trigger)
- Bootstrap 5

## Kurulum
1. PostgreSQL üzerinde `stok_depo_db` veritabanını oluşturun.
2. `database/` klasöründeki SQL dosyalarını sırasıyla çalıştırın:
   - `01_schema.sql`
   - `02_triggers_and_procedures.sql`
   - `03_seed_data.sql`
3. `app/src/main/resources/application.properties` dosyasında veritabanı kullanıcı adı ve şifrenizi ayarlayın.
4. `app/` klasörünü Maven projesi olarak açıp `StokDepoApplication` sınıfını çalıştırın.
5. Tarayıcıdan `http://localhost:8080` adresine gidin.
