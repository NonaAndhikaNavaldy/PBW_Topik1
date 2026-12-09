-- 1. Tabel Users
CREATE TABLE users (
    iduser SERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'PENGGUNA'
);

-- 2. Tabel Tags
CREATE TABLE tags (
    id SERIAL PRIMARY KEY,
    nama_tag VARCHAR(50) UNIQUE NOT NULL
);

-- 3. Tabel Photos (ON DELETE CASCADE ke users)
CREATE TABLE photos (
    id SERIAL PRIMARY KEY,
    title VARCHAR(150) NOT NULL,
    author_username VARCHAR(50) NOT NULL REFERENCES users(username) ON DELETE CASCADE,
    image_path TEXT NOT NULL
);

-- 4. Tabel Relasi Photo_Tags (ON DELETE CASCADE ke photos & tags)
CREATE TABLE photo_tags (
    photo_id INT NOT NULL REFERENCES photos(id) ON DELETE CASCADE,
    tag_id INT NOT NULL REFERENCES tags(id) ON DELETE CASCADE,
    PRIMARY KEY (photo_id, tag_id)
);