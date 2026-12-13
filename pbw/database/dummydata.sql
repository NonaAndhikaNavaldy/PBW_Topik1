-- 0. Kosongkan semua data lama & reset ID kembali ke 1 (urut anak -> induk)
TRUNCATE TABLE photo_tags, photos, tags, users RESTART IDENTITY CASCADE;

-- 1. Data Dummy Users
INSERT INTO users (username, password, name, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Administrator Bingkai Sunyi', 'ADMIN'),
('nadia.putri', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Nadia Putri', 'PENGGUNA'),
('bima.pratama', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Bima Pratama', 'PENGGUNA'),
('citra.lestari', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Citra Lestari', 'PENGGUNA'),
('dimas.saputra', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Dimas Saputra', 'PENGGUNA'),
('elena.wijaya', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Elena Wijaya', 'PENGGUNA'),
('farhan.hakim', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Farhan Hakim', 'PENGGUNA'),
('gita.permata', '$2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.AQubh4a', 'Gita Permata', 'PENGGUNA');

-- 2. Data Dummy Tags
INSERT INTO tags (nama_tag) VALUES
('sunset'),
('vacation'),
('nature'),
('city'),
('daily'),
('potret');

-- 3. Data Dummy Photos
INSERT INTO photos (title, author_username, image_path) VALUES
('Senja di Tebing Kota', 'nadia.putri', '/image/anders-jilden-cYrMQA7a3Wc-unsplash.jpg'),
('Matahari Terbenam di Pantai', 'bima.pratama', '/image/sean-oulashin-KMn4VEeEPR8-unsplash.jpg'),
('Kereta Melintas di Perbukitan', 'nadia.putri', '/image/jack-anstey-XVoyX7l9ocY-unsplash.jpg'),
('Suasana Kota Jakarta', 'citra.lestari', '/image/Jakarta.png'),
('Pemandangan Malam di Celah Tebing', 'dimas.saputra', '/image/jonatan-pie-3l3RwQdHRHg-unsplash.jpg'),
('Suasana dalam Kereta', 'elena.wijaya', '/image/Train.jpg');

-- 4. Data Dummy Relasi Photo_Tags
INSERT INTO photo_tags (photo_id, tag_id) VALUES
(1, 1), (1, 2), (1, 4), 
(2, 1), (2, 2), (2, 3), 
(3, 2), (3, 3),         
(4, 4), (4, 5),         
(5, 3), (5, 2),         
(6, 5), (6, 4);