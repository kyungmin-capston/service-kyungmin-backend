-- ========================
-- 1. region
-- ========================
-- spring.sql.init.mode 가 always 면 매 기동마다 실행됨. UNIQUE 는 인덱스로 멱등하게 보장 (ON CONFLICT 에도 동일하게 사용 가능)
CREATE UNIQUE INDEX IF NOT EXISTS uq_region ON region (region_name);

INSERT INTO region (created_at, deleted_at, region_name, updated_at)
VALUES
    (NOW(), NULL, 'SEOUL', NOW()),
    (NOW(), NULL, 'SEOUL', NOW()),
    (NOW(), NULL, 'SEOUL', NOW()),
    (NOW(), NULL, 'BUSAN', NOW()),
    (NOW(), NULL, 'BUSAN', NOW()),
    (NOW(), NULL, 'DAEGU', NOW()),
    (NOW(), NULL, 'INCHEON', NOW()),
    (NOW(), NULL, 'DAEJEON', NOW()),
    (NOW(), NULL, 'GWANGJU', NOW()),
    (NOW(), NULL, 'ULSAN', NOW())
    ON CONFLICT (region_name) DO NOTHING;

CREATE UNIQUE INDEX IF NOT EXISTS uq_region_detail ON region_detail (region_detail_name, region_id);
INSERT INTO region_detail (created_at, deleted_at, region_detail_name, updated_at, region_id)
VALUES
    (NOW(), NULL, 'GANGNAM', NOW(), 1),
    (NOW(), NULL, 'JONGNO', NOW(), 1),
    (NOW(), NULL, 'MAPO', NOW(), 1),
    (NOW(), NULL, 'HAEUNDAE', NOW(), 4),
    (NOW(), NULL, 'SUYEONG', NOW(), 4),
    (NOW(), NULL, 'SUSEONG', NOW(), 4),
    (NOW(), NULL, 'NAMGU', NOW(), 6),
    (NOW(), NULL, 'YUSEONG', NOW(), 6),
    (NOW(), NULL, 'DONGGU', NOW(), 6),
    (NOW(), NULL, 'NAMGU', NOW(), 7)
    ON CONFLICT (region_detail_name, region_id) DO NOTHING;
-- ========================
-- 2. user
-- ========================
CREATE UNIQUE INDEX IF NOT EXISTS uq_user_email ON "user" (user_email);

INSERT INTO "user" (
    created_at, deleted_at,
    region, region_detail,
    updated_at,
    user_email, user_name, user_nickname,
    user_password, user_permission
)
VALUES
    (NOW(), NULL, 'SEOUL', 'GANGNAM', NOW(), 'u1@test.com', 'user1', 'nick1', '1234', 'USER'),
    (NOW(), NULL, 'SEOUL', 'JONGNO', NOW(), 'u2@test.com', 'user2', 'nick2', '1234', 'USER'),
    (NOW(), NULL, 'BUSAN', 'HAEUNDAE', NOW(), 'u3@test.com', 'user3', 'nick3', '1234', 'USER'),
    (NOW(), NULL, 'BUSAN', 'SUYEONG', NOW(), 'u4@test.com', 'user4', 'nick4', '1234', 'USER'),
    (NOW(), NULL, 'DAEGU', 'SUSEONG', NOW(), 'u5@test.com', 'user5', 'nick5', '1234', 'USER'),
    (NOW(), NULL, 'INCHEON', 'NAMGU', NOW(), 'u6@test.com', 'user6', 'nick6', '1234', 'USER'),
    (NOW(), NULL, 'DAEJEON', 'YUSEONG', NOW(), 'u7@test.com', 'user7', 'nick7', '1234', 'USER'),
    (NOW(), NULL, 'GWANGJU', 'DONGGU', NOW(), 'u8@test.com', 'user8', 'nick8', '1234', 'USER'),
    (NOW(), NULL, 'ULSAN', 'NAMGU', NOW(), 'u9@test.com', 'user9', 'nick9', '1234', 'USER'),
    (NOW(), NULL, 'SEOUL', 'MAPO', NOW(), 'u10@test.com', 'user10', 'nick10', '1234', 'USER')
    ON CONFLICT (user_email) DO NOTHING;


-- ========================
-- 3. community
-- ========================
CREATE UNIQUE INDEX IF NOT EXISTS uq_community_name ON community (community_name);

INSERT INTO community (
    community_name,
    created_at,
    deleted_at,
    introduce,
    simple_introduce,
    updated_at,
    community_region_id
)
VALUES
    ('community1', NOW(), NULL, 'intro1', 'short1', NOW(), 1),
    ('community2', NOW(), NULL, 'intro2', 'short2', NOW(), 1),
    ('community3', NOW(), NULL, 'intro3', 'short3', NOW(), 1),
    ('community4', NOW(), NULL, 'intro4', 'short4', NOW(), 1),
    ('community5', NOW(), NULL, 'intro5', 'short5', NOW(), 4),
    ('community6', NOW(), NULL, 'intro6', 'short6', NOW(), 4),
    ('community7', NOW(), NULL, 'intro7', 'short7', NOW(), 4),
    ('community8', NOW(), NULL, 'intro8', 'short8', NOW(), 6),
    ('community9', NOW(), NULL, 'intro9', 'short9', NOW(), 9),
    ('community10', NOW(), NULL, 'intro10', 'short10', NOW(), 10)
    ON CONFLICT (community_name) DO NOTHING;


-- ========================
-- 4. category
-- ========================
CREATE UNIQUE INDEX IF NOT EXISTS uq_category_name_community ON category (name, community_id);

INSERT INTO category (name, community_id) VALUES
                                              ('GENERAL', 11),
                                              ('NOTICE', 11),
                                              ('FREE', 11),
                                              ('QNA', 11),
                                              ('HOT', 11),
                                              ('INFO', 11),
                                              ('EVENT', 11),
                                              ('REVIEW', 11),
                                              ('CHAT', 11),
                                              ('ETC', 11)
    ON CONFLICT (name, community_id) DO NOTHING;

-- ========================
-- 5. post (선택)
-- ========================
-- ⚠️ post는 보통 초기데이터로 비추천 (중복 의미 없음)
-- 제목 전역 유니크는 API와 맞지 않음 → 시드 멱등은 PK(id)만 사용
ALTER TABLE post DROP CONSTRAINT IF EXISTS uq_post_title;
DROP INDEX IF EXISTS uq_post_title;

INSERT INTO post (
    id,
    content,
    created_at,
    deleted_at,
    image,
    title,
    updated_at,
    view_count,
    category_id,
    community_id,
    user_id
)
VALUES
    (1, 'content1', NOW(), NULL, NULL, 'title1', NOW(), 0, 11, 11, 1),
    (2, 'content2', NOW(), NULL, NULL, 'title2', NOW(), 0, 12, 12, 2),
    (3, 'content3', NOW(), NULL, NULL, 'title3', NOW(), 0, 13, 13, 3),
    (4, 'content4', NOW(), NULL, NULL, 'title4', NOW(), 0, 14, 14, 4),
    (5, 'content5', NOW(), NULL, NULL, 'title5', NOW(), 0, 15, 15, 5),
    (6, 'content6', NOW(), NULL, NULL, 'title6', NOW(), 0, 16, 16, 6),
    (7, 'content7', NOW(), NULL, NULL, 'title7', NOW(), 0, 17, 17, 7),
    (8, 'content8', NOW(), NULL, NULL, 'title8', NOW(), 0, 18, 18, 8),
    (9, 'content9', NOW(), NULL, NULL, 'title9', NOW(), 0, 19, 19, 9),
    (10, 'content10', NOW(), NULL, NULL, 'title10', NOW(), 0, 20, 20, 10)
    ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('post', 'id'), (SELECT COALESCE(MAX(id), 1) FROM post));