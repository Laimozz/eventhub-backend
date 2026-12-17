-- EventHub • PostgreSQL 16 • sau Flyway V19 • chỉ dùng trong môi trường demo.
-- Compose mặc định gắn chính file này làm afterMigrate.sql. Có thể chạy độc lập
-- bằng psql -X -v ON_ERROR_STOP=1 -f seeddata.sql sau khi backend migrate xong.
-- demo20.{admin,organizer1,staff1,customer1}@example.test • EventHub@123
-- customer12 bị khóa, customer14 chưa có lịch sử. Mốc thời gian tính từ lần nạp đầu.
-- Ảnh đã tải lên bằng cấu hình Cloudinary của backend, overwrite=false. Dùng trực tiếp
-- secure_url để khởi động lại không tốn lượt upload và không cần khóa API trong SQL.
-- Ảnh sự kiện: https://unsplash.com/ (mã ảnh ở từng sự kiện). Chân dung: https://randomuser.me/photos/
-- Sơ đồ: Jucasex, Plan seats, bản PNG nguyên gốc do Wikimedia kết xuất, CC BY-SA 3.0
-- https://commons.wikimedia.org/wiki/File:Plan_seats.svg • https://creativecommons.org/licenses/by-sa/3.0/

DO $eventhub$
DECLARE
    t0 CONSTANT timestamp := date_trunc('second', CURRENT_TIMESTAMP AT TIME ZONE 'UTC');
    local_day CONSTANT timestamp := date_trunc('day', t0 + interval '7 hours') - interval '7 hours';
    plan_image CONSTANT text := 'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/events/afbdd575-2b12-42b4-8f59-6b2321af2ebc.png';
    admin_id integer;
    orgs integer[] := '{}';
    staff integer[] := '{}';
    customers integer[] := '{}';
    cats integer[] := '{}';
    places integer[] := '{}';
    shows integer[] := '{}';
    primary_types integer[] := '{}';
    premium_types integer[] := '{}';
    wallets integer[] := '{}';
    person record;
    rec record;
    ev record;
    item record;
    uid integer;
    cid integer;
    vid integer;
    eid integer;
    tid integer;
    bid integer;
    pid integer;
    wid integer;
    rid integer;
    chat_id integer;
    plan_id integer;
    i integer;
    j integer;
    k integer;
    price_vnd numeric;
    gross numeric;
    fee numeric;
    capacity_n integer;
    quantity_n integer;
    sale_open timestamp;
    sale_close timestamp;
    begins timestamp;
    ends timestamp;
    created timestamp;
    reviewed timestamp;
    last_edit timestamp;
    placed timestamp;
    paid timestamp;
    scanned timestamp;
    resolved timestamp;
    assigned integer;
    canceled boolean;
    refunded boolean;
    answer text;
    query_text text;
    result_rows jsonb;
BEGIN
    -- Khóa trong giao dịch. Mã chi trả đã duyệt không đổi khi sửa hồ sơ hoặc đổi mật khẩu.
    PERFORM pg_advisory_xact_lock(20261023, 810);
    IF EXISTS (SELECT FROM payout_transactions WHERE transaction_code = 'EHDEMO19-PAYOUT-01') THEN
        RAISE NOTICE 'EventHub V19 đã có dữ liệu mẫu. Giữ nguyên mọi thay đổi sau lần nạp đầu.';
        RETURN;
    END IF;

    -- Không ghi đè tài khoản đã có, kể cả khi trùng email khác chữ hoa / thường.
    IF EXISTS (SELECT FROM users WHERE lower(btrim(email)) LIKE 'demo20.%@example.test'
                                 OR lower(btrim(email)) = 'seed.staff1@eventhub.local') THEN
        RAISE EXCEPTION 'Email demo đã tồn tại nhưng thiếu mốc nạp V19. Hãy dùng DB demo riêng để tránh trộn dữ liệu.';
    END IF;

    -- 1. Hồ sơ, BCrypt cost 12, phiên đã thu hồi và lịch sử đổi mật khẩu.
    -- Số thứ tự chỉ dùng để nối dữ liệu trong file. Mọi khóa chính lấy từ RETURNING.
    FOR person IN SELECT * FROM (VALUES
        (1, 'demo20.admin@example.test', 'Lê Nhật Minh', 'ADMIN',
         '$2a$12$UVAQRaMmuk4tggCWtGcEluE2mjEUKFoNtptU0hc8uXmod8UjL1F/.',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/avatars/avatar_1_79564fb3193946b99349a88bc65ed14e.jpg'),
        (2, 'demo20.organizer1@example.test', 'Nguyễn Minh Anh', 'ORGANIZER',
         '$2a$12$IgLKrtNaEuo5DdHQK2P29uw6vwhrvXXzMslrLVwfxSfHZEvalR.k6',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/avatars/avatar_2_c13a9ed7cd2345509d2a5ff82a45e17c.jpg'),
        (3, 'demo20.organizer2@example.test', 'Trần Hoàng Nam', 'ORGANIZER',
         '$2a$12$k7mkw0pBht1c994r54GE1.31X7k63S/MPG4Az6JIpwTyBP3z/Ksdm',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/avatars/avatar_3_e97e60b8992a4afa99b9d0ceb75bd2c0.jpg'),
        (4, 'demo20.organizer3@example.test', 'Lê Thảo Vy', 'ORGANIZER',
         '$2a$12$uCNa8KJShWUCKrLWndSw/Oe09kk5X804MiJxLVuLrC2l9HhBtv0k2',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/avatars/avatar_4_af8fc301baa54128841f4b6d57cabe58.jpg'),
        (5, 'demo20.staff1@example.test', 'Phạm Quốc Huy', 'STAFF',
         '$2a$12$Fl19ur.6o76gi0wUW44Xe.bnN5K1qubH.7fBu4b28fjnTWwKGbeDa',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/avatars/avatar_5_2595338f7fe648dba4a8d5c48b3ae26b.jpg'),
        (6, 'demo20.staff2@example.test', 'Võ Ngọc Mai', 'STAFF',
         '$2a$12$aBUSMPTb9uzbxb0i8u5VZO9hxkqJQcbTpzsZ8QcMikv/dji7yidQq',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429172/eventhub/avatars/avatar_6_37b72a1607ea49b5a3a615ffb0098dd7.jpg'),
        (7, 'demo20.staff3@example.test', 'Đặng Tuấn Kiệt', 'STAFF',
         '$2a$12$HDrhZQ/wcCqx7fdLkW7y4uFVqXWGgXd/AI9vPb.2SEy2Ut3AdvfOG',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429172/eventhub/avatars/avatar_7_e6fc080fa740458d9be204dcd88415cb.jpg'),
        (8, 'demo20.staff4@example.test', 'Bùi Khánh Linh', 'STAFF',
         '$2a$12$bJn.3T20odS8JXecVKXbbevcmdDVWfyav5DWP0qpP8Gu3EMPAN9X2',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429172/eventhub/avatars/avatar_8_729d27dca04443f0b62b612fbaeadd82.jpg'),
        (9, 'demo20.customer1@example.test', 'Nguyễn Gia Bảo', 'CUSTOMER',
         '$2a$12$4H6zIkD9rugUIA7/EEyCh.HUsepAwPZv9aHglx6u4iLBS..eUMDQG',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429172/eventhub/avatars/avatar_9_0a87b194f48f4f589d34332e33415add.jpg'),
        (10, 'demo20.customer2@example.test', 'Trần Minh Châu', 'CUSTOMER',
         '$2a$12$ucu01NPkCGmkcNWT5FjiG.PnH2Z2qSONV1OA9Y4FSURMatjo9Cq7W',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429172/eventhub/avatars/avatar_10_c85c322fce4a4da9a40a37ceca4bb4e1.jpg'),
        (11, 'demo20.customer3@example.test', 'Lê Đức Phúc', 'CUSTOMER',
         '$2a$12$dsJkr5Gtb98vurGBu962FeSmFg6ynvdug/ILrrIY0HRgIDkCS.Sue',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_11_b446df8ba97844a2beac8fae2b278576.jpg'),
        (12, 'demo20.customer4@example.test', 'Phạm Hà My', 'CUSTOMER',
         '$2a$12$rOsRHNdG9wse6BwW6Bd.YeWq.O2jZpiwLNTxccdVydNw.A6DiqF5C',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_12_2886f86b227a48c1ac12fb56e4c9bc42.jpg'),
        (13, 'demo20.customer5@example.test', 'Hoàng Thanh Tùng', 'CUSTOMER',
         '$2a$12$z8LyCqReuBl6Unpv9oZvqu86xLNwN8qwVLSPn8gfJKk1YsPcxHnFK',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_13_11e2ce4b0e1a44e98803ffc4052efb34.jpg'),
        (14, 'demo20.customer6@example.test', 'Vũ Bảo Ngọc', 'CUSTOMER',
         '$2a$12$gZe15uRCwoxvEOfmmZLxwOTO04QppqCkxdL8FlZ9u8m7XekXATjpy',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_14_2b4ab6ac676c4dbf97f5ebc9f86cc6a0.jpg'),
        (15, 'demo20.customer7@example.test', 'Đỗ Anh Khoa', 'CUSTOMER',
         '$2a$12$vblWZskADeSk/MP1oLzlWen2cPLwDYRGW.PsNwLRUT3vtp53wruui',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_15_d3ca2bd7c1f649c28753a7d1629dc156.jpg'),
        (16, 'demo20.customer8@example.test', 'Phan Quỳnh Anh', 'CUSTOMER',
         '$2a$12$H0IdXfMrl8pWKwH8KVpZ/O7Spr3wniRbNigiAR7t8pIcNzM2omQq.',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429173/eventhub/avatars/avatar_16_f4fd142dcd9946b9a61d023af565e15c.jpg'),
        (17, 'demo20.customer9@example.test', 'Đặng Hải Đăng', 'CUSTOMER',
         '$2a$12$DqRu12B8T3vFrSVEAd/s7ulgtvJ/L/815ByC4D3Y4Gu2pzT.w0Q82',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_17_eb0b1d979dd9474d91c9370b95ed4c83.jpg'),
        (18, 'demo20.customer10@example.test', 'Bùi Ngọc Hân', 'CUSTOMER',
         '$2a$12$AThDZ9NqW4WYKAUMfz7KSeeHnOT.zt/y/rSuo1/mrXY2GRZ505vaG',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_18_6a779173388e4d9abb25724736812ed1.jpg'),
        (19, 'demo20.customer11@example.test', 'Ngô Minh Quân', 'CUSTOMER',
         '$2a$12$biB1sATnLsaVPgYdNI3w.eKV.xWMMl0NV79UnQf4hINY7sh6aNvqa',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_19_ade80f93b0cd4ac3aa15ad44c8d2c4f5.jpg'),
        (20, 'demo20.customer12@example.test', 'Lý Hoài An', 'CUSTOMER',
         '$2a$12$NijuYbB3sSMuLELa8g/3GeduvGVg/xhxbS4dsVfewoMsWtYSeT./G',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_20_c30c07cde77944109139710e30af0869.jpg'),
        (21, 'demo20.admin1@example.test', 'Phạm Quang Vinh', 'ADMIN',
         '$2a$12$VDo4PE5eHwLf29yC2QeAuu0AEmLd5csVW2HQndaMFJZaVm1nH5Yna',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_21_fc9702ea596548bdbb752c83e3f76901.jpg'),
        (22, 'seed.staff1@eventhub.local', 'Nguyễn Bích Trâm', 'STAFF',
         '$2a$12$L4sttSIWzUMiVkL4ohZBv.MENh9vV5n/gT.sYAmhwAObdiKBdIxq2',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_22_9cbdc7fcd9e54bcaa8ce7871658ad565.jpg'),
        (23, 'demo20.customer13@example.test', 'Hà Quốc Trung', 'CUSTOMER',
         '$2a$12$DqbwIHJAKktg4eDTTyQOmOWeOwyuVPXq01YamlM6Qf3uiGI11uKTq',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_23_abd6d38a256a4efcbe28cfb61d72d896.jpg'),
        (24, 'demo20.customer14@example.test', 'Lê Thùy Dương', 'CUSTOMER',
         '$2a$12$inkeM0ATSoM65yR9.WhS9e/KS0sr36ZKBeMgN1bS5L23WO0jG6QVy',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/avatars/avatar_24_eefbecc832d54cfb9e4612217e5b535c.jpg')
    ) AS p(n, email, full_name, user_role, hash_value, avatar) ORDER BY n LOOP
        INSERT INTO users (email, password, full_name, phone, role, status, date_of_birth, gender,
                           avatar_url, city, created_at, updated_at)
        VALUES (person.email, person.hash_value, person.full_name, '0908' || lpad(person.n::text, 6, '0'),
                person.user_role, CASE WHEN person.n = 20 THEN 'LOCKED' ELSE 'ACTIVE' END,
                date '1987-03-18' + person.n * 237, CASE WHEN person.n % 2 = 0 THEN 'Nữ' ELSE 'Nam' END,
                person.avatar, (ARRAY['TP. Hồ Chí Minh','Hà Nội','Đà Nẵng','Cần Thơ'])[1 + (person.n - 1) % 4],
                t0 - interval '240 days' + person.n * interval '1 day', t0 - interval '2 days')
        RETURNING id INTO uid;

        CASE person.user_role
            WHEN 'ADMIN' THEN admin_id := coalesce(admin_id, uid);
            WHEN 'ORGANIZER' THEN orgs := array_append(orgs, uid);
            WHEN 'STAFF' THEN staff := array_append(staff, uid);
            ELSE customers := array_append(customers, uid);
        END CASE;
        IF person.n <> 24 THEN
            INSERT INTO refresh_tokens (users_id, token_hash, created_at, expires_at, revoked)
            VALUES (uid, encode(sha256(gen_random_uuid()::text::bytea), 'hex'),
                    t0 - interval '15 days', t0 - interval '8 days', true);
        END IF;
    END LOOP;
    -- customer1 có thể thử chặn dùng lại EventHub@111 trong 45 ngày, EventHub@099 đã ngoài hạn.
    INSERT INTO last_change_passwords (users_id, password_hash, changed_at) VALUES
        (customers[1], '$2a$12$dnmBTbWlCMfyszgIiKweiOZsUk1zbIpAGExB2lEJoc9FcS/a92ZBS', t0 - interval '65 days'),
        (customers[1], '$2a$12$cdeYA36GHJD8Y4VQftTCveJutsitMNIXgFjp1FEfgV0hNAQR8KKm2', t0 - interval '10 days');

    -- 2. Dùng lại tên đã có theo chỉ mục chuẩn hóa ở V4.
    FOR rec IN SELECT * FROM (VALUES
        (1, 'Âm nhạc', 'Live concert, đêm nhạc acoustic, jazz và sân khấu ngoài trời.'),
        (2, 'Công nghệ', 'Hội thảo, lập trình, trí tuệ nhân tạo và điện tử.'),
        (3, 'Kinh doanh', 'Khởi nghiệp, nghề nghiệp và kết nối doanh nghiệp.'),
        (4, 'Thể thao', 'Chạy bộ, đạp xe và vận động cộng đồng.'),
        (5, 'Nghệ thuật', 'Hội họa, nhiếp ảnh và thiết kế.'),
        (6, 'Cộng đồng', 'Đổi sách, giáo dục và hoạt động tình nguyện.'),
        (7, 'Ẩm thực', 'Chợ phiên, lớp nấu ăn và trải nghiệm cà phê.'),
        (8, 'Du lịch', 'Khám phá thiên nhiên và kỹ năng đi bộ đường dài.')
    ) AS c(n, title, details) ORDER BY n LOOP
        SELECT id INTO cid FROM categories WHERE lower(btrim(name)) = lower(btrim(rec.title));
        IF cid IS NULL THEN
            INSERT INTO categories (name, description) VALUES (rec.title, rec.details) RETURNING id INTO cid;
        END IF;
        cats := array_append(cats, cid);
    END LOOP;

    FOR rec IN SELECT * FROM (VALUES
        (1, 'Hồ Chí Minh', 'Nhà Văn hóa Thanh niên, 4 Phạm Ngọc Thạch, Quận 1', 1500),
        (2, 'Hà Nội', 'Trung tâm Hội nghị Quốc gia, 57 Phạm Hùng, Nam Từ Liêm', 2000),
        (3, 'Đà Nẵng', 'Cung hội nghị Ariyana, 107 Võ Nguyên Giáp, Ngũ Hành Sơn', 1200),
        (4, 'Hồ Chí Minh', 'Công viên Gia Định, đường Hoàng Minh Giám, Gò Vấp', 3000),
        (5, 'Hà Nội', 'Xưởng Sáng Tạo, 22 Tôn Thất Tùng, Đống Đa', 120),
        (6, 'Đà Nẵng', 'Phòng hòa nhạc Sông Hàn, 62 Bạch Đằng, Hải Châu', 180),
        (7, 'Hồ Chí Minh', 'Không gian Mộc, 12 Nguyễn Huệ, Quận 1', 120),
        (8, 'Cần Thơ', 'Công viên Sông Hậu, Cái Khế, Ninh Kiều', 1000),
        (9, 'Lâm Đồng', 'Trạm dã ngoại Đan Kia, Lạc Dương', 100),
        (10, 'Hà Nội', 'Không gian đi bộ hồ Hoàn Kiếm, phố Đinh Tiên Hoàng', 600),
        (11, 'Hải Phòng', 'Nhà văn hóa Thanh niên, 45 Lạch Tray, Ngô Quyền', 500),
        (12, 'Khánh Hòa', 'Quảng trường 2/4, Trần Phú, Nha Trang', 1800)
    ) AS v(n, city, address, capacity) ORDER BY n LOOP
        SELECT id INTO vid FROM venues WHERE city = rec.city AND address = rec.address
            AND capacity = rec.capacity ORDER BY id LIMIT 1;
        IF vid IS NULL THEN
            INSERT INTO venues (city, address, capacity) VALUES (rec.city, rec.address, rec.capacity)
            RETURNING id INTO vid;
        END IF;
        places := array_append(places, vid);
    END LOOP;

    -- 3. Giờ trong danh mục là giờ Việt Nam. DB của Spring và AI lưu timestamp UTC.
    -- Mỗi sự kiện có hai hạng vé dùng chung mẫu vé của chương trình.
    FOR ev IN SELECT * FROM (VALUES
        -- 1. https://images.unsplash.com/photo-1470229722913-7c0e2dbbafd3
        (1, 1, 1, 1, 'Đêm nhạc Thành phố lên đèn',
         'Live concert pop và indie giữa trung tâm Sài Gòn. Ba ban nhạc trẻ cùng phối lại những ca khúc viết về thành phố.',
         'APPROVED', 14, 19, 3, 350000, 380, 100, 15,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429123/eventhub/events/f27a2c20-9cbe-423c-b52c-6751a9265db4.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429130/eventhub/events/43dfb263-593d-499c-920e-8aaa38c6736d.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429130/eventhub/events/41ffacd7-9203-4620-848b-b6928ab1c452.jpg'),
        -- 2. https://images.unsplash.com/photo-1540575467063-178a50c2df87
        (2, 2, 2, 2, 'Vietnam AI & Developer Day',
         'Hội thảo về tìm kiếm ngữ nghĩa và trợ lý AI tiếng Việt. Mang laptop để cùng thử nghiệm mô hình gợi ý trong phiên chiều.',
         'APPROVED', 21, 9, 8, 250000, 260, 80, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429130/eventhub/events/cf30b57a-d9fa-47c0-86fb-1de71db02d5b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429130/eventhub/events/77bce695-935b-4a19-8ffd-337a96ae2195.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429130/eventhub/events/4aa50977-29a7-41c8-8475-14bf665ef6a0.jpg'),
        -- 3. https://images.unsplash.com/photo-1511795409834-ef04bbd61622
        (3, 2, 3, 3, 'Startup Connect Việt Nam',
         'Tiệc kết nối nhà sáng lập với nhà đầu tư. Mỗi đội có ba phút giới thiệu sản phẩm trước khi gặp trực tiếp cố vấn.',
         'APPROVED', 28, 17, 4, 300000, 120, 48, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429132/eventhub/events/11004a20-c5f9-4771-8830-7b0c678e3b2c.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429132/eventhub/events/4b8f7eb1-ef34-4d33-b748-874d5420e43b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429132/eventhub/events/b89bd404-9f48-4622-8e8a-7a24b2484873.jpg'),
        -- 4. https://images.unsplash.com/photo-1507842217343-583bb7270b66
        (4, 3, 6, 8, 'Ngày hội Sách và Sống xanh',
         'Đổi một cuốn sách đã đọc lấy một cuốn sách mới, làm giấy tái chế và nghe kể chuyện dưới tán cây. Miễn phí cho cả gia đình.',
         'APPROVED', 10, 8, 8, 0, 200, 60, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429133/eventhub/events/cd31869c-0883-4bc9-8197-8bec47ef738f.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429132/eventhub/events/82e29b89-f695-4757-8ace-5b0923dfc053.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429133/eventhub/events/23f25732-1c17-4c03-bab5-506ed9ace097.jpg'),
        -- 5. https://images.unsplash.com/photo-1552674605-db6ffd4facb5
        (5, 1, 4, 4, 'Run Together - Chạy vì cộng đồng',
         'Ngày hội chạy tiếp sức, gian hàng câu lạc bộ và lớp giãn cơ. Nhận số đeo tại cổng Hoàng Minh Giám.',
         'ONGOING', 0, 0, 10, 150000, 320, 120, 18,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429133/eventhub/events/c8c8dbc8-b215-4597-add5-82d102556298.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429134/eventhub/events/da2618eb-6174-49ba-a288-8ee3939ebe29.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429134/eventhub/events/74687325-833d-4be3-ac10-dcede846fdb4.jpg'),
        -- 6. https://images.unsplash.com/photo-1516280440614-37939bbacd81
        (6, 1, 1, 6, 'Acoustic Cuối tuần bên nhau',
         'Guitar, cajón và những ca khúc do khán giả yêu cầu trong phòng hòa nhạc nhỏ ven sông Hàn.',
         'COMPLETED', -14, 19, 3, 200000, 66, 42, 21,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429134/eventhub/events/08c23188-3707-4266-bb95-4d653f363a08.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429134/eventhub/events/bae2ae32-91c0-4935-9b35-fc3878bdadd3.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429135/eventhub/events/78920bee-ce24-49bc-a6d7-f19b38934fc0.jpg'),
        -- 7. https://images.unsplash.com/photo-1519389950473-47ba0277781c
        (7, 2, 2, 5, 'Workshop Spring Boot thực chiến',
         'Xây API đặt chỗ, kiểm thử giao dịch và đóng gói ứng dụng bằng Docker trong một ngày.',
         'COMPLETED', -7, 9, 7, 400000, 48, 24, 15,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429135/eventhub/events/4c8ce02b-9c89-409a-92d9-0085063cffa1.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429135/eventhub/events/58565315-eb28-4593-a9b7-bc97efb521b4.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429136/eventhub/events/99097eb0-3971-4ae1-a5db-63fbf98627e7.jpg'),
        -- 8. https://images.unsplash.com/photo-1415201364774-f6f0bb35f28f
        (8, 1, 1, 6, 'Jazz Night - Giai điệu mùa thu',
         'Saxophone và piano đối thoại qua các bản jazz kinh điển. Phần cuối là một buổi hòa tấu ngẫu hứng.',
         'PENDING_APPROVAL', 35, 19, 3, 280000, 66, 42, 0,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429136/eventhub/events/44a7016d-c8c9-4adc-8b98-25db1b07e15e.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429136/eventhub/events/1cb1256f-c25a-4bc4-830e-4998ea21bbfe.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429137/eventhub/events/36087d8e-7ffa-4aaa-8563-c60f6b908728.jpg'),
        -- 9. https://images.unsplash.com/photo-1414235077428-338989a2e8c0
        (9, 1, 7, 7, 'Bếp mở - Hương vị miền Trung',
         'Thực hành cuốn bánh tráng, pha nước chấm và trình bày món ăn cùng đầu bếp khách mời.',
         'REJECTED', 40, 10, 3, 180000, 40, 16, 0,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429136/eventhub/events/c3c1653a-010d-460f-8cb8-58620603f592.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429137/eventhub/events/c8de0c7f-6d5f-44e5-aea5-b7a458ed2ffd.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429137/eventhub/events/b3a8c6d4-0ce9-418e-8ac1-0d50126b5ae2.jpg'),
        -- 10. https://images.unsplash.com/photo-1513364776144-60967b0f800f
        (10, 1, 5, 5, 'Art & Light - Không gian sắc màu',
         'Thử nghiệm màu acrylic và ánh sáng trên toan. Học viên được chuẩn bị đầy đủ cọ, màu và khung tranh.',
         'CANCELED', 30, 10, 5, 180000, 40, 20, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429137/eventhub/events/86c9ef57-6315-4fea-b7dc-6d584f2a380b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429138/eventhub/events/f58af0e9-a1c1-45d9-875c-62c36bc0b6be.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429141/eventhub/events/90d37a99-e582-49d9-8700-5b60d5ad4818.jpg'),
        -- 11. https://images.unsplash.com/photo-1518770660439-4636190af475
        (11, 2, 2, 11, 'Ngày hội Robot học đường',
         'Lắp cảm biến, lập trình xe bám vạch và tham gia thử thách theo đội với bộ linh kiện có sẵn.',
         'APPROVED', 18, 9, 7, 160000, 90, 32, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429141/eventhub/events/61c05202-0b16-480c-9723-d7d233005912.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429141/eventhub/events/a8844adf-5794-48c6-80fa-babd86ba603b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429142/eventhub/events/79141fd4-b430-4777-afee-d6a0eb198f8f.jpg'),
        -- 12. https://images.unsplash.com/photo-1516035069371-29a1b244cc32
        (12, 3, 5, 10, 'Dạo phố cùng máy ảnh',
         'Đi bộ quanh hồ Hoàn Kiếm, thực hành bố cục và chọn ánh sáng tự nhiên để chụp ảnh đường phố.',
         'APPROVED', 9, 7, 3, 120000, 36, 16, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429141/eventhub/events/c04b9465-e61f-413a-8c0a-902abf91089f.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429142/eventhub/events/9f5e9e2d-9674-4186-ac82-07c947af4040.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429143/eventhub/events/3c36541f-be16-431d-8cbf-2f75e87da894.jpg'),
        -- 13. https://images.unsplash.com/photo-1524758631624-e2822e304c36
        (13, 2, 5, 7, 'Nhà nhỏ nhiều nắng',
         'Workshop thiết kế nội thất cho căn hộ nhỏ. Dựng bảng vật liệu và thử các cách bố trí ánh sáng.',
         'APPROVED', 23, 14, 4, 80000, 45, 20, 3,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429143/eventhub/events/9e230c64-c56d-4942-b094-cfb7b2e92b87.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429143/eventhub/events/ed9f54c2-ade4-45b7-92df-a6502c57235c.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429143/eventhub/events/9c79bdac-d464-405f-b8d8-39b5f148c844.jpg'),
        -- 14. https://images.unsplash.com/photo-1544367567-0f2fcb009e0b
        (14, 3, 4, 12, 'Yoga đón bình minh',
         'Buổi tập thở và giãn cơ trên bãi biển Nha Trang. Người mới có thể mượn thảm tại quầy đón khách.',
         'APPROVED', 5, 6, 2, 0, 120, 40, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429144/eventhub/events/38c60b2f-fe10-43db-85e2-71a75be6ae56.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429144/eventhub/events/27985305-597e-4ea7-bc68-a74c4ece06eb.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429144/eventhub/events/b6e480ae-0589-4cec-9dee-4bbb2d8aed1b.jpg'),
        -- 15. https://images.unsplash.com/photo-1455390582262-044cdead277a
        (15, 1, 6, 5, 'Xưởng viết Những lá thư',
         'Viết tản văn ngắn, đọc bản thảo cho nhóm và gửi một lá thư cho chính mình sau sáu tháng.',
         'APPROVED', 16, 13, 3, 90000, 34, 14, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429145/eventhub/events/74bb4076-d227-4068-b298-81154166c904.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429144/eventhub/events/a9d5f600-7fb9-4dce-9f9b-8cf28fcbefbe.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429145/eventhub/events/8043e402-54ac-4a2b-b2d9-e39c02e2e256.jpg'),
        -- 16. https://images.unsplash.com/photo-1500534623283-312aade485b7
        (16, 3, 8, 9, 'Bình minh trên đồi cỏ',
         'Đi bộ theo đường mòn, nhận diện cây bản địa và thực hành chụp ảnh bình minh cùng hướng dẫn viên.',
         'COMPLETED', -38, 5, 4, 160000, 50, 22, 15,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429145/eventhub/events/d05798d8-093a-4469-baaf-e168fc5e286e.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429145/eventhub/events/6773c457-140a-4224-b2a1-47151ec6a023.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429146/eventhub/events/81413a09-8f34-4839-8143-a39b88da6020.jpg'),
        -- 17. https://images.unsplash.com/photo-1519681393784-d120267933ba
        (17, 2, 2, 9, 'Đêm quan sát bầu trời',
         'Nhận diện chòm sao và thực hành căn chỉnh kính thiên văn ngoài trời. Có khu vực riêng cho người mới.',
         'APPROVED', 32, 19, 3, 110000, 45, 18, 0,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429147/eventhub/events/bc2f385d-fa6f-4cfe-9bac-4687c4bca7c5.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429147/eventhub/events/238b223b-8dcd-4ea0-a6e0-b9a1f638d148.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429147/eventhub/events/41c8cdeb-b56f-4e05-b282-d9efe8f60e4b.jpg'),
        -- 18. https://images.unsplash.com/photo-1500530855697-b586d89ba3ee
        (18, 3, 8, 3, 'Hành trang xuyên Việt',
         'Chia sẻ kinh nghiệm chọn cung đường, chuẩn bị hành lý và lập ngân sách cho chuyến đi dài ngày.',
         'APPROVED', 4, 8, 3, 70000, 64, 24, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429147/eventhub/events/0163b417-fa03-4824-af21-d824d1aca2ab.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429148/eventhub/events/6da89c62-071f-4058-9d00-91a3b85c6004.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429148/eventhub/events/ed8fac25-96ad-4991-8520-f241cc88c27c.jpg'),
        -- 19. https://images.unsplash.com/photo-1506157786151-b8491531f063
        (19, 1, 1, 7, 'Sân khấu Ban nhạc trẻ',
         'Đêm diễn giới hạn 24 chỗ. Các nhóm nhạc sinh viên trình bày sáng tác đầu tay và kể chuyện hậu trường.',
         'APPROVED', 27, 19, 3, 210000, 12, 12, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429149/eventhub/events/70d58aea-03c1-4f6d-9d98-09d945f6638e.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429149/eventhub/events/5ae6aba9-191e-432b-819f-8f99846ec9fa.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429149/eventhub/events/01dba751-8fd6-472e-a74f-6f25b329117c.jpg'),
        -- 20. https://images.unsplash.com/photo-1540039155733-5bb30b53aa14
        (20, 1, 1, 1, 'Đêm diễn Giao mùa',
         'Chương trình thử nghiệm kết hợp đàn tranh, sáo trúc và âm thanh điện tử với màn trình chiếu ánh sáng.',
         'PENDING_CANCELLATION', 22, 19, 3, 240000, 200, 60, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429153/eventhub/events/afcdccfd-0fe4-40b1-80a7-f2845310d404.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429155/eventhub/events/49cea542-f183-47eb-9d20-d50986f53c62.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429153/eventhub/events/35f699e0-e902-4780-bc70-286278f21a6a.jpg'),
        -- 21. https://images.unsplash.com/photo-1495474472287-4d71bcdd2085
        (21, 1, 7, 7, 'Từ hạt đến ly - Cà phê Việt',
         'Nếm thử ba dòng hạt, so sánh cách rang và tự pha một ly cà phê phin theo khẩu vị của bạn.',
         'APPROVED', 2, 9, 3, 180000, 24, 12, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429153/eventhub/events/b81a66d7-6108-4d74-8028-e05d743bb2ba.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429153/eventhub/events/e1adc44c-f9b5-4047-b7b9-957a1e0001cc.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429154/eventhub/events/50ef5ff7-a6ec-44ea-8266-03d19bf97d57.jpg'),
        -- 22. https://images.unsplash.com/photo-1528605248644-14dd04022da1
        (22, 3, 7, 8, 'Mâm cơm miền Tây',
         'Gặp gỡ các bếp gia đình, tìm hiểu sản vật địa phương và cùng nấu bữa trưa bên bờ sông Hậu.',
         'APPROVED', 17, 10, 4, 190000, 70, 28, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429155/eventhub/events/e4ef4e18-d056-4f30-b69d-0ba582f08d59.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429155/eventhub/events/3cdd9ead-11c2-479e-b579-f3307383518d.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429156/eventhub/events/9b82b210-151e-4aa3-9e50-421eed47e9b8.jpg'),
        -- 23. https://images.unsplash.com/photo-1511379938547-c1f69419868d
        (23, 1, 1, 6, 'Guitar mộc - Lời của dây đàn',
         'Độc tấu guitar cổ điển và giao lưu kỹ thuật fingerstyle. Khán giả có thể đăng ký biểu diễn một đoạn nhạc ngắn.',
         'APPROVED', 11, 19, 3, 230000, 66, 42, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429156/eventhub/events/17d1e63e-42a5-45ee-bcae-4fbab2dc3ada.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429156/eventhub/events/1c1a9da7-2004-483f-ae75-721f22f46fed.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429157/eventhub/events/4cb4c69f-810e-465d-9f68-1dba8e9d3032.jpg'),
        -- 24. https://images.unsplash.com/photo-1498050108023-c5249f4df085
        (24, 2, 2, 5, 'Web Lab - Lập trình cuối tuần',
         'Thực hành React và TypeScript từ giao diện đến tích hợp API. Mang laptop đã cài Node.js.',
         'APPROVED', 6, 9, 6, 0, 52, 16, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429158/eventhub/events/127e08ed-0b13-4c2f-bd97-480ff5197afc.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429157/eventhub/events/12e9c02a-c90b-462d-b1fc-cd7e0f7f3f2f.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429157/eventhub/events/8a814617-9571-403c-a99c-2ef71012ca03.jpg'),
        -- 25. https://images.unsplash.com/photo-1492684223066-81342ee5ff30
        (25, 1, 1, 12, 'Biển hát - Đại nhạc hội mùa hè',
         'Sân khấu ngoài trời với pop, rock và DJ. Khu trải nghiệm mở cửa trước phần biểu diễn chính.',
         'COMPLETED', -92, 18, 4, 380000, 600, 160, 27,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429158/eventhub/events/0d4fb407-c825-4dc4-9934-69cbf813d285.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429158/eventhub/events/2d612986-0e25-46c7-b1a9-19c4ac89be96.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429159/eventhub/events/3d49b9eb-d260-4f13-85ba-f45cbbc8ac98.jpg'),
        -- 26. https://images.unsplash.com/photo-1517649763962-0c623066013b
        (26, 3, 4, 8, 'Đạp xe dọc bến Ninh Kiều',
         'Đạp xe theo đoàn, khám phá các bến sông và dừng chân tại trạm tiếp nước của câu lạc bộ.',
         'APPROVED', 13, 6, 4, 130000, 100, 32, 9,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429159/eventhub/events/40e0098c-d62b-4867-bebb-c53225f61377.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429159/eventhub/events/93f3ab60-abe0-4728-a958-b45a7af295c6.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429161/eventhub/events/f65a3d3f-0ff5-45df-8e17-9a9ccefb7e10.jpg'),
        -- 27. https://images.unsplash.com/photo-1464822759023-fed622ff2c3b
        (27, 3, 8, 9, 'Trekking - Bước đầu lên núi',
         'Học cách đọc bản đồ địa hình, chia đồ dùng trong nhóm và đi bộ theo lộ trình dành cho người mới.',
         'PENDING_APPROVAL', 43, 7, 8, 320000, 30, 12, 0,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429160/eventhub/events/2f9d1f93-24e0-4171-a386-39a5aa6e8b8e.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429160/eventhub/events/d93fc084-96f0-454c-826b-4bf3299f6789.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429161/eventhub/events/4714156a-76b0-49e9-82a5-36912e4b213b.jpg'),
        -- 28. https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b
        (28, 3, 5, 3, 'Trạm màu - Vẽ cùng bạn',
         'Thử chất liệu màu nước trên giấy nhám và hoàn thành một bức phong cảnh để mang về nhà.',
         'CANCELED', 34, 14, 3, 130000, 60, 20, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429161/eventhub/events/dd807106-e875-447c-bc98-4821d5140d99.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429161/eventhub/events/ebf0bfd4-8723-4be1-a6b4-979441cb0d84.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429161/eventhub/events/ae0aa3e0-2deb-4762-907a-0434f7d9f9f6.jpg'),
        -- 29. https://images.unsplash.com/photo-1514525253161-7a46d19cd819
        (29, 1, 1, 1, 'Neon Live Concert',
         'Bốn giờ nhạc điện tử, màn hình LED và các bản phối mới từ nghệ sĩ độc lập. Đón khách từ 17 giờ.',
         'APPROVED', 37, 18, 4, 480000, 700, 200, 18,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429165/eventhub/events/f2ce4871-3b05-4402-8de4-3b8ffe67245f.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429168/eventhub/events/48ed2533-a89d-442e-8b56-db0023ce6c24.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429168/eventhub/events/6fa65b2b-1fc9-4442-9d62-8106ce19bb67.jpg'),
        -- 30. https://images.unsplash.com/photo-1523580494863-6f3031224c94
        (30, 2, 3, 2, 'Diễn đàn nghề nghiệp số',
         'Hỏi đáp cùng nhà tuyển dụng, góp ý hồ sơ và phỏng vấn thử cho sinh viên năm cuối.',
         'APPROVED', 8, 8, 8, 0, 300, 60, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429168/eventhub/events/134805e2-5b1b-49dc-bf89-e250ded7f969.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429168/eventhub/events/73c824f7-8d9f-41b2-b3f6-014bb12adc8d.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429168/eventhub/events/0056d6c6-ac04-44da-bbe1-1f9c0a8437ce.jpg'),
        -- 31. https://images.unsplash.com/photo-1517245386807-bb43f82c33c4
        (31, 2, 3, 7, 'Tài chính cho startup',
         'Từ bảng dòng tiền đầu tiên đến kế hoạch gọi vốn. Thảo luận tình huống theo nhóm nhỏ cùng cố vấn.',
         'COMPLETED', -61, 9, 5, 280000, 40, 20, 12,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429169/eventhub/events/bca08570-5993-4ee9-b5d8-6f517057967f.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429169/eventhub/events/e046024b-7b42-4209-b2b3-06d67cb3fb4a.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429170/eventhub/events/439e8900-e75c-4c3f-95f2-0a555526e9ca.jpg'),
        -- 32. https://images.unsplash.com/photo-1519167758481-83f550bb49b3
        (32, 2, 3, 3, 'Kết nối doanh nghiệp miền Trung',
         'Giao lưu giữa doanh nghiệp địa phương và các đội dự án sáng tạo trong không gian tiệc tối.',
         'APPROVED', 26, 18, 3, 520000, 220, 50, 6,
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429170/eventhub/events/5e4617d5-74b8-4136-8ac0-149027b6000b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429170/eventhub/events/e5bab075-e0c8-404f-b5b0-091244ae2a7b.jpg',
         'https://res.cloudinary.com/du5pmld46/image/upload/v1797429171/eventhub/events/6bc7437b-e21f-4f44-be03-3c23bc531d88.jpg')
    ) AS e(n, org, cat, place, title, details, state, days_away, vn_hour, hours_long, base_price,
           standard_qty, premium_qty, paid_orders, banner, thumb, pass_image) ORDER BY n LOOP
        i := ev.n;
        begins := local_day + make_interval(days => ev.days_away, hours => ev.vn_hour);
        IF ev.state = 'ONGOING' THEN begins := t0 - interval '1 hour'; END IF;
        ends := begins + make_interval(hours => ev.hours_long);
        canceled := ev.state = 'CANCELED';
        created := CASE WHEN ev.state IN ('PENDING_APPROVAL', 'REJECTED') THEN t0 - (i % 4 + 1) * interval '1 day'
                        ELSE least(t0, begins) - interval '42 days' END;
        reviewed := CASE WHEN ev.state <> 'PENDING_APPROVAL' THEN created + interval '12 hours' END;
        last_edit := CASE WHEN canceled OR ev.state = 'PENDING_CANCELLATION' THEN t0 - interval '1 day'
                          WHEN ev.state = 'COMPLETED' THEN ends
                          WHEN ev.state = 'ONGOING' THEN begins
                          ELSE coalesce(reviewed, created) END;

        INSERT INTO events (organizer_id, reviewed_by, venues_id, categories_id, name, description,
                            thumbnail_image_url, banner_image_url, image_zone_url, start_time, end_time,
                            status, cancel_reason, canceled_at, reject_reason, reviewed_at, created_at, updated_at, version)
        VALUES (orgs[ev.org], CASE WHEN reviewed IS NOT NULL THEN admin_id END, places[ev.place], cats[ev.cat],
                ev.title, ev.details, ev.thumb, ev.banner, CASE WHEN ev.place = 6 THEN plan_image END, begins, ends,
                ev.state, CASE WHEN canceled OR ev.state = 'PENDING_CANCELLATION'
                               THEN 'Địa điểm thông báo bảo trì đột xuất, ban tổ chức chưa tìm được địa điểm thay thế.' END,
                CASE WHEN canceled THEN last_edit END,
                CASE WHEN ev.state = 'REJECTED' THEN 'Vui lòng bổ sung thông tin về nguyên liệu và quy trình vệ sinh bếp.' END,
                reviewed, created, last_edit, CASE ev.state WHEN 'PENDING_APPROVAL' THEN 0 WHEN 'APPROVED' THEN 1
                    WHEN 'REJECTED' THEN 1 WHEN 'COMPLETED' THEN 3 ELSE 2 END)
        RETURNING id INTO eid;
        shows[i] := eid;

        -- V19 đã bỏ trigger. Gửi cả sự kiện chưa bán để AI có dữ liệu khi duyệt lại.
        INSERT INTO event_ai_sync_logs (event_id, action_type, status, edit_count, updated_at)
        VALUES (eid, CASE ev.state WHEN 'PENDING_APPROVAL' THEN 'INSERT' WHEN 'REJECTED' THEN 'REJECTED'
                          WHEN 'CANCELED' THEN 'CANCELED' WHEN 'PENDING_CANCELLATION' THEN 'UPDATE' ELSE 'APPROVED' END,
                'PENDING', CASE WHEN canceled OR ev.state = 'PENDING_CANCELLATION' THEN 3
                                WHEN reviewed IS NULL THEN 1 ELSE 2 END,
                CASE WHEN canceled OR ev.state = 'PENDING_CANCELLATION' THEN last_edit ELSE coalesce(reviewed, created) END);

        INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
        VALUES (admin_id, 'Có sự kiện mới chờ duyệt', 'Sự kiện #' || eid || ' “' || ev.title || '” vừa được gửi duyệt.',
                'EVENT_PENDING_APPROVAL', reviewed IS NOT NULL, created);
        IF reviewed IS NOT NULL THEN
            INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
            SELECT organizer_id, 'Sự kiện #' || eid || CASE WHEN reject_reason IS NULL THEN ' đã được duyệt' ELSE ' bị từ chối' END,
                   coalesce(reject_reason, '“' || name || '” đã được phê duyệt.'),
                   CASE WHEN reject_reason IS NULL THEN 'EVENT_APPROVED' ELSE 'EVENT_REJECTED' END,
                   reject_reason IS NULL, reviewed FROM events WHERE id = eid;
        END IF;
        IF canceled THEN
            INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
            SELECT recipient, 'Sự kiện đã hủy', 'Sự kiện #' || eid || ' “' || ev.title || '” đã hủy. Vui lòng kiểm tra các khoản hoàn tiền.',
                   'EVENT_CANCELED', false, last_edit FROM unnest(ARRAY[admin_id, orgs[ev.org]]) AS recipient;
        END IF;

        sale_open := CASE WHEN i = 17 OR ev.state IN ('PENDING_APPROVAL', 'REJECTED') THEN t0 + interval '3 days'
                          ELSE created + interval '2 days' END;
        sale_close := CASE WHEN i = 18 THEN t0 - interval '1 day' ELSE begins - interval '2 hours' END;
        FOR k IN 1..2 LOOP
            capacity_n := CASE WHEN k = 1 THEN ev.standard_qty ELSE ev.premium_qty END;
            price_vnd := ev.base_price * CASE WHEN k = 1 THEN 1 ELSE 1.5 END;
            INSERT INTO ticket_types (events_id, name, description, image_url, price, quantity, reserved_quantity,
                                      remaining_quantity, sale_start_time, sale_end_time, status)
            VALUES (eid,
                    CASE WHEN ev.place = 6 THEN (ARRAY['Khán đài hai bên', 'Trung tâm'])[k]
                         WHEN ev.base_price = 0 THEN (ARRAY['Vào cửa tự do', 'Suất trải nghiệm'])[k]
                         WHEN i = 5 THEN (ARRAY['Cự ly 5 km', 'Cự ly 10 km'])[k]
                         ELSE (ARRAY['Tiêu chuẩn', 'Ưu tiên'])[k] END,
                    CASE WHEN ev.place = 6 THEN (ARRAY['Ghế ở hai cánh màu đỏ.', 'Ghế chính diện sân khấu, khu màu xanh.'])[k]
                         WHEN ev.base_price = 0 THEN (ARRAY['Đăng ký vào cửa miễn phí.', 'Miễn phí, bao gồm một suất tham gia hoạt động nhóm.'])[k]
                         ELSE (ARRAY['Tham gia chương trình chính theo lịch.', 'Lối vào ưu tiên và quà lưu niệm của ban tổ chức.'])[k] END,
                    ev.pass_image, price_vnd, capacity_n, 0, capacity_n, sale_open, sale_close,
                    CASE WHEN ev.state IN ('APPROVED','ONGOING','COMPLETED') THEN 'ACTIVE' ELSE 'INACTIVE' END)
            RETURNING id INTO tid;
            IF k = 1 THEN primary_types[i] := tid; ELSE premium_types[i] := tid; END IF;
        END LOOP;

        -- Khách mời định kỳ theo chuyên môn, dùng lại chân dung của đúng người.
        INSERT INTO event_guests (events_id, name, role, description, image_url, created_at, updated_at)
        SELECT eid, g.guest_name, g.guest_role, g.bio, g.portrait, created, created FROM (VALUES
            (1, 'Nguyễn Hoàng Minh', 'Nghệ sĩ', 'Biểu diễn trực tiếp và chia sẻ cách phối nhạc.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429176/eventhub/events/48db0bc9-3c65-4b3f-912f-d9446f958da5.jpg'),
            (1, 'Trần Ngọc Anh', 'MC âm nhạc', 'Kết nối nghệ sĩ và khán giả trong phần giao lưu.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/04dd4011-9482-4ac7-a943-9181e4c4dc58.jpg'),
            (2, 'Lưu Mạnh Dũng', 'Kỹ sư', 'Minh họa kỹ thuật qua ví dụ thực tế và hướng dẫn thực hành.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/df8806ec-b1cb-413d-8a86-de9f743bab3c.jpg'),
            (2, 'Đào Mai Chi', 'Điều phối viên kỹ thuật', 'Hỗ trợ người tham dự và tổng hợp câu hỏi cho diễn giả.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/af2de4b3-a6ab-497a-97b1-5a046fec52e2.jpg'),
            (3, 'Lê Khánh An', 'Nhà sáng lập', 'Chia sẻ kinh nghiệm phát triển đội ngũ từ giai đoạn đầu.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/0ace9c26-2912-4748-8af3-46d517a83766.jpg'),
            (3, 'Đỗ Thùy Trang', 'Cố vấn doanh nghiệp', 'Điều phối phần đối thoại và kết nối các nhóm tham dự.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/bb2f4a1f-407a-4034-9274-688c861035ee.jpg'),
            (4, 'Võ Nhật Quang', 'Huấn luyện viên', 'Hướng dẫn khởi động và kỹ thuật vận động cho người mới.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429177/eventhub/events/ea0b706d-d150-4ca3-b25b-7652a08f8ba0.jpg'),
            (4, 'Lý Hà My', 'Điều phối viên thể thao', 'Giới thiệu lịch trình và hỗ trợ các nhóm tham gia.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/485e0ef2-1728-44da-8ad2-84c83bd76798.jpg'),
            (5, 'Phạm Nam Sơn', 'Giám đốc sáng tạo', 'Hướng dẫn cách dùng màu sắc và bố cục để kể chuyện.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/7086e022-9ab7-40d4-8cd4-2a820fb82a06.jpg'),
            (5, 'Ngô Cẩm Tú', 'Nghệ sĩ thị giác', 'Góp ý cho các tác phẩm trong phần thực hành.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/ac6c8cad-10a1-49c4-bfa7-8372cefb71e7.jpg'),
            (6, 'Đinh Anh Vũ', 'Tác giả', 'Chia sẻ thói quen đọc và cách ghi lại ý tưởng.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/4e409e03-a27e-4621-bcb5-40c573c4577a.jpg'),
            (6, 'Vũ Hoài Thương', 'Thủ thư', 'Phụ trách hoạt động kết nối độc giả và tác giả.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/b8b73161-5199-4781-9679-06c2b4ad95ea.jpg'),
            (7, 'Trần Quốc Bảo', 'Chuyên gia ẩm thực', 'Giới thiệu nguồn gốc nguyên liệu và hướng dẫn nếm thử.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429178/eventhub/events/dfe9c0ec-2662-4e98-b01b-02f6aa38d40d.jpg'),
            (7, 'Mai Hồng Vân', 'Người dẫn chương trình', 'Điều phối các bàn trải nghiệm và phần hỏi đáp.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429179/eventhub/events/5ac7014f-fe38-4eec-9538-54bd006bc060.jpg'),
            (8, 'Phan Hải Đăng', 'Hướng dẫn viên', 'Chia sẻ kinh nghiệm chuẩn bị cho các chuyến đi thực tế.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429179/eventhub/events/9c3ecb2b-c4cb-4091-aa0c-1eabade6de6e.jpg'),
            (8, 'Hồ An Nhiên', 'Nhiếp ảnh gia du lịch', 'Chỉ dẫn cách ghi lại phong cảnh bằng điện thoại.',
             'https://res.cloudinary.com/du5pmld46/image/upload/v1797429179/eventhub/events/d0cd6609-321f-482d-9be1-f0f1f6e59865.jpg')
        ) AS g(cat, guest_name, guest_role, bio, portrait) WHERE g.cat = ev.cat;

        -- Chỉ những sự kiện từng được duyệt mới có phân công. Ca 5 có vé chờ soát cho staff1.
        IF ev.state IN ('PENDING_APPROVAL', 'REJECTED') THEN CONTINUE; END IF;
        assigned := staff[1 + (i - 1) % 4];
        INSERT INTO event_staffs (events_id, staff_id, assigned_by, status, created_at) VALUES
            (eid, assigned, orgs[ev.org], 'ACTIVE', reviewed + interval '2 hours'),
            (eid, CASE WHEN i = 5 THEN staff[5] ELSE staff[1 + i % 4] END, orgs[ev.org],
             CASE WHEN i IN (11, 23) THEN 'LOCKED' ELSE 'ACTIVE' END, reviewed + interval '3 hours');

        -- 4. Đơn đã trả tiền. Mỗi nhóm 3 đơn dùng 3 vé thường và 3 vé ưu tiên.
        -- Sự kiện 19 bán hết 12 + 12. Giá lấy từ hạng vé và chốt vào từng dòng đơn.
        FOR j IN 1..ev.paid_orders LOOP
            uid := CASE WHEN j = 1 AND i IN (1, 4, 5, 6, 10, 19, 23, 28) THEN customers[1]
                        ELSE customers[2 + (i * 3 + j - 1) % 10] END;
            placed := least(t0, sale_close, CASE WHEN canceled OR ev.state = 'PENDING_CANCELLATION' THEN last_edit ELSE t0 END)
                      - interval '15 minutes' - (j - 1) * interval '23 hours' - (i % 7) * interval '10 minutes';
            paid := placed + CASE WHEN ev.base_price = 0 THEN interval '0' ELSE interval '2 minutes' END;

            INSERT INTO bookings (users_id, events_id, total_amount, status, expired_at, created_at, updated_at)
            VALUES (uid, eid, 0, 'PAID', placed + interval '5 minutes', placed, paid) RETURNING id INTO bid;
            IF j % 3 <> 0 THEN
                INSERT INTO booking_items (bookings_id, ticket_types_id, quantity, unit_price)
                SELECT bid, id, 1 + j % 2, price FROM ticket_types WHERE id = primary_types[i];
            END IF;
            IF j % 3 <> 1 THEN
                INSERT INTO booking_items (bookings_id, ticket_types_id, quantity, unit_price)
                SELECT bid, id, CASE WHEN j % 3 = 0 THEN 2 ELSE 1 END, price FROM ticket_types WHERE id = premium_types[i];
            END IF;
            SELECT sum(quantity * unit_price) INTO gross FROM booking_items WHERE bookings_id = bid;
            UPDATE bookings SET total_amount = gross WHERE id = bid;
            INSERT INTO payments (bookings_id, transaction_id, payment_method, amount, status, paid_at,
                                  created_at, gateway_transaction_id, response_code)
            VALUES (bid, replace(gen_random_uuid()::text, '-', ''), CASE WHEN gross = 0 THEN 'FREE' ELSE 'VNPAY' END,
                    gross, 'SUCCESS', paid, placed, CASE WHEN gross > 0 THEN '9919' || lpad(bid::text, 10, '0') END,
                    CASE WHEN gross > 0 THEN '00' END) RETURNING id INTO pid;
            fee := round(gross * 0.05);
            refunded := canceled AND (i = 28 OR j % 3 = 0);
            INSERT INTO payment_finances (payments_id, gross_amount, platform_fee, organizer_amount,
                                          credited, settled, reversed, created_at)
            VALUES (pid, gross, fee, gross - fee, true, ev.state = 'COMPLETED', refunded, paid);

            -- Có cả khách vắng mặt, vé hợp lệ và vé đã quét. Không phát QR cho đơn chưa thanh toán.
            FOR item IN SELECT id, quantity FROM booking_items WHERE bookings_id = bid ORDER BY id LOOP
                FOR k IN 1..item.quantity LOOP
                    scanned := CASE WHEN (ev.state = 'COMPLETED' AND j % 7 <> 0)
                                         OR (ev.state = 'ONGOING' AND j % 3 <> 1)
                                    THEN begins + make_interval(mins => j + k, secs => item.id % 60) END;
                    INSERT INTO tickets (booking_items_id, ticket_code, qr_token, status, checked_in_by, checked_in_at, created_at)
                    VALUES (item.id, 'EH' || replace(gen_random_uuid()::text, '-', ''), gen_random_uuid()::text,
                            CASE WHEN canceled THEN 'CANCELED' WHEN scanned IS NULL THEN 'VALID' ELSE 'USED' END,
                            CASE WHEN scanned IS NOT NULL THEN assigned END, scanned, paid);
                END LOOP;
            END LOOP;
            INSERT INTO notifications (users_id, title, content, type, is_read, created_at) VALUES
                (uid, 'Đặt vé thành công', 'Đơn #' || bid || ' cho “' || ev.title || '” đã được xác nhận.',
                 'BOOKING_CONFIRMED', j % 2 = 0, paid),
                (orgs[ev.org], 'Có đơn đặt vé mới', 'Đơn #' || bid || ' cho “' || ev.title || '” đã được xác nhận.',
                 'BOOKING_CONFIRMED', j > 3, paid);

            -- Hoàn nội bộ theo RefundWorkflowService. Không gửi yêu cầu đến cổng thanh toán.
            IF canceled AND gross > 0 THEN
                resolved := CASE WHEN refunded THEN last_edit + interval '6 hours' END;
                INSERT INTO refunds (payments_id, refund_transaction_id, amount, status, method, requested_by,
                                     provider_reference, refunded_at, retry_count, created_at, updated_at)
                VALUES (pid, 'refund-' || pid, gross, CASE WHEN refunded THEN 'COMPLETED' ELSE 'WAITING' END,
                        CASE WHEN refunded THEN 'INTERNAL' END, CASE WHEN refunded THEN admin_id END,
                        CASE WHEN refunded THEN 'RF-' || replace(gen_random_uuid()::text, '-', '') END,
                        resolved, 0, last_edit, coalesce(resolved, last_edit));
                IF refunded THEN
                    INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
                    VALUES (uid, 'Hoàn tiền thành công', 'Đã hoàn toàn bộ giao dịch #' || pid || '.',
                            'REFUND_COMPLETED', false, resolved);
                END IF;
            END IF;
        END LOOP;
        IF canceled THEN
            INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
            SELECT DISTINCT users_id, 'Sự kiện đã hủy', '“' || ev.title || '” đã hủy do địa điểm bảo trì. Vui lòng theo dõi thông tin hoàn tiền.',
                   'EVENT_CANCELED', false, last_edit FROM bookings WHERE events_id = eid;
        END IF;
    END LOOP;

    -- 5. Giữ chỗ 5 phút, chờ IPN thêm 120 giây, hết hạn, thanh toán thất bại và tiền đến muộn.
    -- PAYMENT_CONFIRMING là trạng thái API tính ra từ PENDING, không lưu trực tiếp vào DB.
    FOR rec IN SELECT * FROM (VALUES
        (1, 1, 'PENDING', NULL, interval '0 seconds'),
        (2, 2, 'PENDING', 'PENDING', interval '20 seconds'),
        (3, 3, 'PENDING', 'PENDING', interval '5 minutes 5 seconds'),
        (1, 2, 'EXPIRED', 'EXPIRED', interval '2 days'),
        (2, 3, 'EXPIRED', 'FAILED', interval '1 day'),
        (1, 1, 'EXPIRED', 'FAILED', interval '4 days'),
        (1, 3, 'PAYMENT_REVIEW', 'SUCCESS', interval '3 days'),
        (2, 1, 'PAYMENT_REVIEW', 'SUCCESS', interval '5 days')
    ) AS b(customer_no, event_no, bstate, pstate, age) LOOP
        i := rec.event_no;
        placed := t0 - rec.age;
        SELECT price INTO STRICT gross FROM ticket_types WHERE id = primary_types[i];
        INSERT INTO bookings (users_id, events_id, total_amount, status, expired_at, created_at, updated_at)
        VALUES (customers[rec.customer_no], shows[i], gross, rec.bstate, placed + interval '5 minutes', placed,
                placed + CASE rec.bstate WHEN 'PENDING' THEN interval '0' WHEN 'EXPIRED' THEN interval '7 minutes'
                                   ELSE interval '9 minutes' END)
        RETURNING id INTO bid;
        INSERT INTO booking_items (bookings_id, ticket_types_id, quantity, unit_price)
        VALUES (bid, primary_types[i], 1, gross);
        IF rec.pstate IS NULL THEN CONTINUE; END IF;
        INSERT INTO payments (bookings_id, transaction_id, payment_method, amount, status, paid_at,
                              created_at, gateway_transaction_id, response_code)
        VALUES (bid, replace(gen_random_uuid()::text, '-', ''), 'VNPAY', gross, rec.pstate,
                CASE WHEN rec.pstate = 'SUCCESS' THEN placed + interval '8 minutes' END, placed + interval '10 seconds',
                CASE WHEN rec.pstate = 'SUCCESS' THEN '9919' || lpad(bid::text, 10, '0') END,
                CASE rec.pstate WHEN 'SUCCESS' THEN '00' WHEN 'FAILED' THEN '24' END)
        RETURNING id INTO pid;

        IF rec.bstate = 'PAYMENT_REVIEW' THEN
            fee := round(gross * 0.05);
            INSERT INTO payment_finances (payments_id, gross_amount, platform_fee, organizer_amount,
                                          credited, settled, reversed, created_at)
            VALUES (pid, gross, fee, gross - fee, false, false, false, placed + interval '9 minutes');
            INSERT INTO refunds (payments_id, refund_transaction_id, amount, status, created_at, updated_at)
            VALUES (pid, 'refund-' || pid, gross, 'WAITING', placed + interval '9 minutes', placed + interval '9 minutes');
        END IF;
    END LOOP;

    -- Chỉ cập nhật hạng vé vừa tạo. Vé hủy không được đưa trở lại quầy bán.
    WITH allocated AS (
        SELECT bi.ticket_types_id,
               sum(bi.quantity) FILTER (WHERE b.status = 'PENDING') AS held,
               sum(bi.quantity) FILTER (WHERE b.status IN ('PENDING','PAID')) AS taken
        FROM booking_items bi JOIN bookings b ON b.id = bi.bookings_id
        WHERE b.events_id = ANY(shows) GROUP BY bi.ticket_types_id
    )
    UPDATE ticket_types tt SET reserved_quantity = coalesce(a.held, 0),
                               remaining_quantity = tt.quantity - coalesce(a.taken, 0)
    FROM allocated a WHERE a.ticket_types_id = tt.id AND tt.events_id = ANY(shows);

    -- 6. Tách ví theo nhà tổ chức. Tiền về muộn, khoản đã đảo và lệnh rút bị từ chối
    -- không được cộng vào tiền chờ đối soát hay trừ khỏi tiền khả dụng.
    FOR i IN 1..cardinality(orgs) LOOP
        INSERT INTO organizer_wallets (organizer_id, pending_balance, available_balance, created_at, updated_at)
        SELECT orgs[i],
               coalesce(sum(f.organizer_amount) FILTER (WHERE f.credited AND NOT f.reversed AND NOT f.settled), 0),
               coalesce(sum(f.organizer_amount) FILTER (WHERE f.credited AND NOT f.reversed AND f.settled), 0),
               min(f.created_at), t0
        FROM payment_finances f JOIN payments p ON p.id = f.payments_id
        JOIN bookings b ON b.id = p.bookings_id JOIN events e ON e.id = b.events_id
        WHERE e.organizer_id = orgs[i] RETURNING id INTO wid;
        wallets[i] := wid;
        FOR rec IN SELECT * FROM (VALUES
            ('APPROVED', 500000, 6), ('REJECTED', 300000, 4), ('CANCELLED', 150000, 2), ('PENDING', 250000, 1)
        ) AS w(state, amount, ago) LOOP
            placed := t0 - make_interval(days => rec.ago);
            resolved := CASE WHEN rec.state IN ('APPROVED','REJECTED') THEN placed + interval '8 hours' END;
            INSERT INTO withdrawal_requests (organizer_wallets_id, processed_by, amount, bank_name, account_number,
                                             status, requested_at, processed_at, reject_reason, created_at, updated_at)
            VALUES (wid, CASE WHEN resolved IS NOT NULL THEN admin_id END, rec.amount,
                    (ARRAY['Vietcombank','BIDV','ACB'])[i], '00001900000' || i, rec.state, placed, resolved,
                    CASE WHEN rec.state = 'REJECTED' THEN 'Vui lòng xác minh lại số tài khoản nhận tiền.' END,
                    placed, coalesce(resolved, CASE WHEN rec.state = 'CANCELLED' THEN placed + interval '1 hour' ELSE placed END))
            RETURNING id INTO rid;
            IF rec.state = 'APPROVED' THEN
                INSERT INTO payout_transactions (withdrawal_requests_id, amount, transaction_code, status,
                                                 initiated_at, completed_at, created_at, updated_at)
                VALUES (rid, rec.amount, 'EHDEMO19-PAYOUT-' || lpad(i::text, 2, '0'), 'COMPLETED',
                        resolved, resolved, resolved, resolved);
            END IF;
            IF resolved IS NOT NULL THEN
                INSERT INTO notifications (users_id, title, content, type, is_read, created_at)
                VALUES (orgs[i], CASE WHEN rec.state = 'APPROVED' THEN 'Đã duyệt rút tiền' ELSE 'Từ chối rút tiền' END,
                        'Đã xử lý yêu cầu rút tiền #' || rid || '. Xem chi tiết trong ví nhà tổ chức.',
                        'WITHDRAWAL_' || rec.state, rec.state = 'APPROVED', resolved);
            END IF;
        END LOOP;
        WITH totals AS (
            SELECT sum(amount) FILTER (WHERE status = 'APPROVED') AS withdrawn,
                   sum(amount) FILTER (WHERE status = 'PENDING') AS held
            FROM withdrawal_requests WHERE organizer_wallets_id = wid
        )
        UPDATE organizer_wallets SET available_balance = available_balance - withdrawn - held,
            total_withdrawn = withdrawn, withdrawal_pending_balance = held FROM totals WHERE id = wid;
    END LOOP;

    -- 7. Gợi ý. Worker dùng giây Unix, cặp (user_id,event_id) và trạng thái phiên JSONB.
    -- customer13 chỉ xem, customer14 là khách mới. Không giả lập tên batch đang chờ xử lý.
    INSERT INTO user_event_scores (user_id, event_id, score_value, score_time, bought, bought_time)
    SELECT users_id, events_id, CASE WHEN bool_or(status = 'PAID') THEN 10.0 ELSE 4.0 END,
           extract(epoch FROM max(updated_at)), bool_or(status = 'PAID'),
           extract(epoch FROM max(updated_at) FILTER (WHERE status = 'PAID'))
    FROM bookings WHERE events_id = ANY(shows) GROUP BY users_id, events_id;

    INSERT INTO user_event_scores (user_id, event_id, score_value, score_time, view_window_start, view_window_best)
    SELECT customers[s.customer_no], shows[s.event_no], s.points, extract(epoch FROM t0 - interval '1 hour'),
           extract(epoch FROM t0 - interval '1 hour'), s.points
    FROM (VALUES (1,29,3.0),(1,21,2.0),(1,12,1.5),(2,24,3.0),(3,14,2.5),
                 (13,11,3.0),(13,24,2.8),(13,2,2.2),(13,30,1.5)) AS s(customer_no,event_no,points)
    ON CONFLICT (user_id, event_id) DO NOTHING;

    INSERT INTO user_score_states (user_id)
    SELECT DISTINCT user_id FROM user_event_scores WHERE user_id = ANY(customers);
    UPDATE user_score_states SET sessions = jsonb_build_object(
        replace(gen_random_uuid()::text, '-', ''),
        jsonb_build_object('time', extract(epoch FROM t0 - interval '3 minutes'), 'kind', 'FEED',
                           'shown', ARRAY[shows[11],shows[2],shows[24]], 'pages', ARRAY[0,0,0],
                           'clicked', ARRAY[shows[11]]))
    WHERE user_id = customers[13];

    -- 8. Gói giống ai_service/sql/chat_setup.sql. Dùng lại gói đã có khi chạy sau setup_chat_db.
    FOR rec IN SELECT * FROM (VALUES
        ('Gói AI Cơ bản', 1000000, 99000, 2),
        ('Gói AI Nâng cao', 5000000, 399000, 1)
    ) AS a(title, token_limit, amount, org) LOOP
        SELECT id INTO plan_id FROM ai_plans WHERE name = rec.title AND monthly_token_limit = rec.token_limit
            AND price = rec.amount ORDER BY id LIMIT 1;
        IF plan_id IS NULL THEN
            INSERT INTO ai_plans (name, monthly_token_limit, price, created_at)
            VALUES (rec.title, rec.token_limit, rec.amount, t0 - interval '120 days') RETURNING id INTO plan_id;
        END IF;
        INSERT INTO organizer_ai_subscriptions (organizer_id, ai_plans_id, status, start_time, end_time, created_at)
        VALUES (orgs[rec.org], plan_id, 'ACTIVE', t0 - interval '5 days', t0 + interval '25 days', t0 - interval '5 days');
        IF rec.org = 2 THEN
            INSERT INTO organizer_ai_subscriptions (organizer_id, ai_plans_id, status, start_time, end_time, created_at)
            VALUES (orgs[3], plan_id, 'EXPIRED', t0 - interval '45 days', t0 - interval '15 days', t0 - interval '45 days'),
                   (orgs[1], plan_id, 'CANCELED', t0 - interval '18 days', t0 - interval '5 days', t0 - interval '18 days');
        END IF;
    END LOOP;

    -- /assistant lưu văn bản. /chat của nhà tổ chức lưu JSON ChatResponse để FE dựng lại bảng.
    FOR rec IN SELECT * FROM (VALUES
        (customers[1], 'CUSTOMER', 'AI_SERVICE', 'Có sự kiện miễn phí nào ở Cần Thơ?',
         'Ngày hội Sách và Sống xanh ở Công viên Sông Hậu miễn phí. Bạn có thể chọn vé vào cửa hoặc suất trải nghiệm.'),
        (staff[1], 'STAFF', 'AI_SERVICE', 'Tôi soát vé ở đâu?',
         'Chọn Run Together trong danh sách được phân công. Mở danh sách vé và kiểm tra trạng thái trước khi xác nhận vào cổng.'),
        (admin_id, 'ADMIN', 'AI_SERVICE', 'Sự kiện nào cần kiểm tra hoàn tiền?',
         'Art & Light - Không gian sắc màu còn giao dịch chờ hoàn. Hãy mở mục Hoàn tiền và kiểm tra từng khoản trước khi xác nhận.'),
        (orgs[1], 'ORGANIZER', 'BACKEND', 'Xem số tiền được rút ở đâu?',
         'Mở Ví nhà tổ chức và xem Số dư khả dụng. Các yêu cầu đang chờ duyệt được hiển thị riêng.'),
        (orgs[1], 'ORGANIZER', 'AI_SERVICE', 'Những sự kiện nào của tôi đã hoàn tất?', NULL)
    ) AS c(owner_id, owner_role, origin, question, reply) LOOP
        placed := t0 - interval '10 minutes';
        INSERT INTO ai_conversations (users_id, owner_role, source, title, created_at, updated_at)
        VALUES (rec.owner_id, rec.owner_role, rec.origin, left(rec.question, 50), placed, placed + interval '6 seconds')
        RETURNING id INTO chat_id;
        answer := rec.reply;
        IF rec.origin = 'AI_SERVICE' AND rec.owner_role = 'ORGANIZER' THEN
            -- Nội dung log dùng SELECT giống truy vấn dưới RLS. Khi nạp, lọc tường minh theo chủ sở hữu.
            query_text := 'SELECT name AS "Sự kiện" FROM events WHERE status = ''COMPLETED'' ORDER BY end_time DESC';
            SELECT jsonb_agg(jsonb_build_object('Sự kiện', name) ORDER BY end_time DESC) INTO result_rows
            FROM events WHERE organizer_id = rec.owner_id AND status = 'COMPLETED';
            answer := jsonb_build_object('type', 'sql', 'message', 'Các sự kiện đã hoàn tất, từ gần nhất đến xa nhất.',
                'sql', query_text, 'rows', result_rows, 'view', 'table', 'title_column', 'Sự kiện', 'image_column', '',
                'follow_up', 'Bạn muốn xem doanh thu của từng sự kiện không?',
                'suggestions', ARRAY['So sánh doanh thu', 'Xem tỷ lệ check-in'])::text;
            INSERT INTO ai_query_logs (users_id, ai_conversations_id, question, answer_type, sql_text, status,
                                       row_count, error_text, model_name, created_at)
            VALUES (rec.owner_id, chat_id, rec.question, 'sql', query_text, 'OK', jsonb_array_length(result_rows),
                    '', 'gemini-3.5-flash-lite', placed + interval '6 seconds');
        END IF;
        INSERT INTO ai_messages (ai_conversations_id, role, content, created_at) VALUES
            (chat_id, 'user', rec.question, placed),
            (chat_id, 'assistant', answer, placed + interval '6 seconds');
        IF rec.origin = 'AI_SERVICE' THEN
            INSERT INTO ai_usage (users_id, ai_conversations_id, input_tokens, output_tokens, created_at)
            VALUES (rec.owner_id, chat_id, 530 + length(rec.question), ceil(length(answer) / 3.0), placed + interval '6 seconds');
        END IF;
    END LOOP;

    -- 9. Dừng cả giao dịch nếu số vé, doanh thu hoặc số dư không khớp dữ liệu nguồn.
    IF EXISTS (
        SELECT 1 FROM bookings b JOIN booking_items bi ON bi.bookings_id = b.id
        JOIN ticket_types tt ON tt.id = bi.ticket_types_id
        WHERE b.events_id = ANY(shows)
        GROUP BY b.id
        HAVING sum(bi.quantity * bi.unit_price) <> b.total_amount
            OR bool_or(tt.events_id <> b.events_id OR b.created_at < tt.sale_start_time OR b.created_at >= tt.sale_end_time)
    ) OR EXISTS (
        SELECT 1 FROM booking_items bi JOIN bookings b ON b.id = bi.bookings_id
        LEFT JOIN tickets t ON t.booking_items_id = bi.id WHERE b.events_id = ANY(shows)
        GROUP BY bi.id, b.status HAVING count(t.id) <> CASE WHEN b.status = 'PAID' THEN bi.quantity ELSE 0 END
    ) OR EXISTS (
        SELECT 1 FROM ticket_types tt JOIN events e ON e.id = tt.events_id JOIN venues v ON v.id = e.venues_id
        WHERE e.id = ANY(shows) GROUP BY e.id, v.id
        HAVING sum(tt.quantity) > v.capacity OR max(tt.sale_end_time) >= e.start_time
            OR (e.id = shows[19] AND sum(tt.remaining_quantity) <> 0)
    ) THEN
        RAISE EXCEPTION 'Dữ liệu mẫu không khớp lịch bán, hạng vé, đơn hàng hoặc sức chứa.';
    END IF;
    IF EXISTS (
        SELECT 1 FROM organizer_wallets w JOIN events e ON e.organizer_id = w.organizer_id
        JOIN bookings b ON b.events_id = e.id JOIN payments p ON p.bookings_id = b.id
        JOIN payment_finances f ON f.payments_id = p.id WHERE w.id = ANY(wallets)
        GROUP BY w.id HAVING sum(f.organizer_amount) FILTER (WHERE f.credited AND NOT f.reversed)
            <> w.pending_balance + w.available_balance + w.withdrawal_pending_balance + w.total_withdrawn
            OR bool_or(f.gross_amount <> b.total_amount OR p.amount <> b.total_amount OR f.platform_fee <> round(p.amount * 0.05))
    ) THEN
        RAISE EXCEPTION 'Ví mẫu không khớp với sổ giao dịch.';
    END IF;
    RAISE NOTICE 'EventHub V19 đã nạp % sự kiện và % ví nhà tổ chức.', cardinality(shows), cardinality(wallets);
END;
$eventhub$;
