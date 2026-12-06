PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS users (
    id_user INTEGER PRIMARY KEY AUTOINCREMENT,
    username TEXT UNIQUE NOT NULL,
    password TEXT NOT NULL,
    nama_lengkap TEXT NOT NULL,
    role TEXT NOT NULL -- 'pembeli' atau 'penjual'
);

CREATE TABLE IF NOT EXISTS products (
    id_product INTEGER PRIMARY KEY AUTOINCREMENT,
    id_penjual INTEGER NOT NULL,
    nama_produk TEXT NOT NULL,
    harga REAL NOT NULL,
    stok INTEGER NOT NULL,
    FOREIGN KEY(id_penjual) REFERENCES users(id_user) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS carts (
    id_cart INTEGER PRIMARY KEY AUTOINCREMENT,
    id_pembeli INTEGER NOT NULL,
    id_product INTEGER NOT NULL,
    jumlah INTEGER NOT NULL,
    FOREIGN KEY(id_pembeli) REFERENCES users(id_user) ON DELETE CASCADE,
    FOREIGN KEY(id_product) REFERENCES products(id_product) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS orders (
    id_order INTEGER PRIMARY KEY AUTOINCREMENT,
    id_pembeli INTEGER NOT NULL,
    id_penjual INTEGER NOT NULL,
    total_harga REAL NOT NULL,
    alamat TEXT NOT NULL,
    status_pesanan TEXT NOT NULL, -- 'MENUNGGU', 'DIKIRIM', 'SELESAI', 'BATAL'
    no_resi TEXT,
    FOREIGN KEY(id_pembeli) REFERENCES users(id_user),
    FOREIGN KEY(id_penjual) REFERENCES users(id_user)
);

CREATE TABLE IF NOT EXISTS reviews (
    id_review INTEGER PRIMARY KEY AUTOINCREMENT,
    id_order INTEGER NOT NULL,
    rating INTEGER NOT NULL,
    komentar TEXT,
    FOREIGN KEY(id_order) REFERENCES orders(id_order) ON DELETE CASCADE
);