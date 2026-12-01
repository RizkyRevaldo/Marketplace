CREATE TABLE IF NOT EXISTS users (
    id_user INT AUTO_INCREMENT PRIMARY KEY,
    nama_lengkap VARCHAR(100) NOT NULL,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('pembeli', 'penjual') NOT NULL,
    alamat TEXT,
    saldo DECIMAL(15,2) DEFAULT 0.00
);

CREATE TABLE IF NOT EXISTS products (
    id_product INT AUTO_INCREMENT PRIMARY KEY,
    id_penjual INT NOT NULL,
    nama_produk VARCHAR(150) NOT NULL,
    deskripsi TEXT,
    harga DECIMAL(15,2) NOT NULL,
    stok INT NOT NULL DEFAULT 0,
    FOREIGN KEY (id_penjual) REFERENCES users(id_user) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS carts (
    id_cart INT AUTO_INCREMENT PRIMARY KEY,
    id_pembeli INT NOT NULL,
    id_product INT NOT NULL,
    jumlah INT NOT NULL DEFAULT 1,
    FOREIGN KEY (id_pembeli) REFERENCES users(id_user) ON DELETE CASCADE,
    FOREIGN KEY (id_product) REFERENCES products(id_product) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id_order INT AUTO_INCREMENT PRIMARY KEY,
    id_pembeli INT NOT NULL,
    id_penjual INT NOT NULL,
    total_harga DECIMAL(15,2) NOT NULL,
    alamat_pengiriman TEXT NOT NULL,
    metode_pembayaran VARCHAR(50) NOT NULL,
    status_pembayaran ENUM('pending', 'berhasil', 'gagal') DEFAULT 'pending',
    status_escrow ENUM('belum_dibayar', 'ditahan', 'cair_ke_penjual', 'refund_ke_pembeli') DEFAULT 'belum_dibayar',
    status_pesanan ENUM('menunggu_konfirmasi', 'dikemas', 'dikirim', 'selesai', 'dibatalkan', 'komplain') DEFAULT 'menunggu_konfirmasi',
    nomor_resi VARCHAR(50) DEFAULT NULL,
    tanggal_order TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (id_pembeli) REFERENCES users(id_user),
    FOREIGN KEY (id_penjual) REFERENCES users(id_user)
);

CREATE TABLE IF NOT EXISTS order_items (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    id_order INT NOT NULL,
    id_product INT NOT NULL,
    jumlah INT NOT NULL,
    subtotal DECIMAL(15,2) NOT NULL,
    FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE,
    FOREIGN KEY (id_product) REFERENCES products(id_product)
);

CREATE TABLE IF NOT EXISTS complaints (
    id_complaint INT AUTO_INCREMENT PRIMARY KEY,
    id_order INT NOT NULL,
    alasan_komplain TEXT NOT NULL,
    solusi ENUM('menunggu', 'refund', 'tukar_barang', 'lanjut_selesai') DEFAULT 'menunggu',
    FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS reviews (
    id_review INT AUTO_INCREMENT PRIMARY KEY,
    id_order INT NOT NULL,
    id_product INT NOT NULL,
    rating INT CHECK (rating BETWEEN 1 AND 5),
    komentar TEXT,
    FOREIGN KEY (id_order) REFERENCES orders(id_order) ON DELETE CASCADE,
    FOREIGN KEY (id_product) REFERENCES products(id_product) ON DELETE CASCADE
);

INSERT INTO users (nama_lengkap, username, password, role, alamat) VALUES
('Budi Pembeli', 'budi', '12345', 'pembeli', 'Jl. Merdeka No. 10, Jakarta'),
('Toko Jaya Abadi', 'tokojaya', '12345', 'penjual', 'Jl. Sudirman No. 45, Tangerang');

INSERT INTO products (id_penjual, nama_produk, deskripsi, harga, stok) VALUES
(2, 'Keyboard Mechanical RGB', 'Switch Blue, garansi 1 tahun', 350000.00, 15),
(2, 'Mouse Gaming Wireless', 'DPI hingga 16000, baterai awet', 220000.00, 20);