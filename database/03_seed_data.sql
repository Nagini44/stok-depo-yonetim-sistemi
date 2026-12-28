-- Başlangıç verileri

-- Roller
INSERT INTO roles (role_name) VALUES ('ADMIN'), ('STAFF');

-- Örnek Kullanıcılar
-- admin@stokdepo.com / admin123
-- personel@stokdepo.com / staff123
INSERT INTO users (first_name, last_name, email, password, role_id, active) VALUES
('Emre', 'Sekizsu', 'admin@stokdepo.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 1, TRUE),
('Ahmet', 'Yılmaz', 'personel@stokdepo.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 2, TRUE);

-- Kategoriler
INSERT INTO categories (category_name, description) VALUES
('Elektronik', 'Bilgisayar, çevre birimleri ve elektronik donanımlar'),
('Ofis Malzemeleri', 'Kırtasiye ve günlük ofis sarf malzemeleri'),
('Ağ ve Sunucu', 'Router, switch, kablo ve sunucu ekipmanları'),
('Ambalaj ve Kargo', 'Koli, bant, etiket ve paketleme ürünleri');

-- Depolar
INSERT INTO warehouses (warehouse_name, address, phone) VALUES
('Ankara Merkez Depo', 'Ostim OSB 100. Yıl Bulvarı No:42, Yenimahalle/Ankara', '0312 354 10 20'),
('İstanbul Anadolu Depo', 'Dudullu OSB Des Sanayi Sitesi 105. Sk No:8, Ümraniye/İstanbul', '0216 420 55 10'),
('İzmir Bölge Depo', 'Kemalpaşa OSB Atatürk Bulvarı No:19, Kemalpaşa/İzmir', '0232 877 33 40');

-- Tedarikçiler
INSERT INTO suppliers (supplier_name, phone, email, address) VALUES
('TeknoTedarik A.Ş.', '0212 555 11 22', 'satis@teknotedarik.com', 'Şişli, İstanbul'),
('Anadolu Ofis Ltd.', '0312 444 22 33', 'siparis@anadoluofis.com', 'Çankaya, Ankara'),
('Ege Lojistik ve Ambalaj', '0232 333 44 55', 'info@egeambalaj.com', 'Bornova, İzmir');

-- Ürünler
INSERT INTO products (product_name, barcode, description, unit_price, category_id) VALUES
('Dell Latitude 5440 Laptop', '8690001000011', '14 inç Intel i7 16GB RAM 512GB SSD', 34500.00, 1),
('Logitech MX Master 3S Mouse', '8690001000028', 'Kablosuz ergonomik profesyonel mouse', 3250.00, 1),
('A4 Fotokopi Kağıdı (500lü Paket)', '8690002000018', '80 gr 1. hamur beyaz fotokopi kağıdı', 145.00, 2),
('TP-Link 24 Port Gigabit Switch', '8690003000015', 'Yönetilebilir raf tipi ağ anahtarı', 4800.00, 3),
('Cat6 Patch Kablo 3m', '8690003000022', 'UTP bakır ağ bağlantı kablosu', 95.00, 3),
('Çift Oluklu Kargo Kolisi 40x30x30', '8690004000012', 'Dayanıklı sevkiyat kolisi', 28.50, 4);

-- Başlangıç stok girişleri
CALL sp_stock_entry(1, 1, 1, 1, 25, 'İlk envanter girişi');
CALL sp_stock_entry(2, 1, 1, 1, 40, 'İlk envanter girişi');
CALL sp_stock_entry(3, 1, 2, 2, 120, 'Ofis kağıdı stok girişi');
CALL sp_stock_entry(4, 2, 1, 1, 8, 'Sunucu odası switch stoğu');
CALL sp_stock_entry(5, 2, 2, 1, 60, 'Kablo stoğu');
CALL sp_stock_entry(6, 3, 2, 3, 300, 'Sevkiyat kolisi girişi');

-- Minimum stok uyarısını göstermek için örnek düşük stoklu çıkış
UPDATE stocks SET minimum_stock = 15 WHERE product_id = 4 AND warehouse_id = 2;
CALL sp_stock_exit(1, 1, 2, 18, 'Şube kurulumu için çıkış');
