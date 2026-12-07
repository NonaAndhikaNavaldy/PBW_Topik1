--jangan jalanin kalo udah ada data asli
TRUNCATE photo_tags, photos, tags, users RESTART IDENTITY CASCADE;

INSERT INTO users (username, password, name, role) VALUES
('admin', 'admin123', 'Administrator Bingkai Sunyi', 'ADMIN'),
('nadia.putri', 'user123', 'Nadia Putri', 'PENGGUNA'),
('bima.pratama', 'user123', 'Bima Pratama', 'PENGGUNA'),
('citra.lestari', 'user123', 'Citra Lestari', 'PENGGUNA'),
('dimas.saputra', 'user123', 'Dimas Saputra', 'PENGGUNA'),
('elena.wijaya', 'user123', 'Elena Wijaya', 'PENGGUNA'),
('farhan.hakim', 'user123', 'Farhan Hakim', 'PENGGUNA'),
('gita.permata', 'user123', 'Gita Permata', 'PENGGUNA');

INSERT INTO tags (nama_tag) VALUES
('sunset'),
('vacation'),
('nature'),
('city'),
('daily'),
('potret');

INSERT INTO photos (title, author_username, image_path) VALUES
('Senja di Tebing Kota', 'nadia.putri', '/image/anders-jilden-cYrMQA7a3Wc-unsplash.jpg'),
('Matahari Terbenam di Pantai', 'bima.pratama', '/image/sean-oulashin-KMn4VEeEPR8-unsplash.jpg'),
('Kereta Melintas di Perbukitan', 'nadia.putri', '/image/jack-anstey-XVoyX7l9ocY-unsplash.jpg'),
('Suasana Kota Jakarta', 'citra.lestari', '/image/Jakarta.png'),
('Pemandangan Malam di Celah Tebing', 'dimas.saputra', '/image/jonatan-pie-3l3RwQdHRHg-unsplash.jpg'),
('Suasana dalam Kereta', 'elena.wijaya', '/image/Train.jpg');

INSERT INTO photo_tags (photo_id, tag_id) VALUES
(1, 1), (1, 2), (1, 4),
(2, 1), (2, 2), (2, 3),
(3, 2), (3, 3),
(4, 4), (4, 5),
(5, 3), (5, 2),
(6, 5), (6, 4);