-- ========================
-- 1. region
-- ========================
-- 기존 DB에 동일 region_name 중복 행이 있으면 UNIQUE 인덱스 생성이 실패하므로,
-- 멱등 시드는 INSERT ... WHERE NOT EXISTS 만 사용합니다.
INSERT INTO region (created_at, deleted_at, region_name, updated_at)
SELECT NOW(), NULL, v.region_name, NOW()
FROM (VALUES
          ('SEOUL'),
          ('BUSAN'),
          ('DAEGU'),
          ('INCHEON'),
          ('DAEJEON'),
          ('GWANGJU'),
          ('ULSAN')
     ) AS v(region_name)
WHERE NOT EXISTS (
    SELECT 1 FROM region r WHERE r.region_name = v.region_name
);

-- ========================
-- 1-b. region_detail
-- ========================
-- 광역시도명으로 region_id를 찾음. 동일 이름 행이 여러 개면 MIN(id) 한 행만 사용.
INSERT INTO region_detail (created_at, deleted_at, region_detail_name, updated_at, region_id)
SELECT NOW(), NULL, x.region_detail_name, NOW(), r.id
FROM (VALUES
          ('SEOUL', 'GANGNAM'),
          ('SEOUL', 'JONGNO'),
          ('SEOUL', 'MAPO'),
          ('BUSAN', 'HAEUNDAE'),
          ('BUSAN', 'SUYEONG'),
          ('DAEGU', 'SUSEONG'),
          ('INCHEON', 'NAMGU'),
          ('DAEJEON', 'YUSEONG'),
          ('GWANGJU', 'DONGGU'),
          ('ULSAN', 'NAMGU')
     ) AS x(region_name, region_detail_name)
         JOIN (
    SELECT region_name, MIN(id) AS id
    FROM region
    GROUP BY region_name
) r ON r.region_name = x.region_name
WHERE NOT EXISTS (
    SELECT 1
    FROM region_detail rd
    WHERE rd.region_id = r.id
      AND rd.region_detail_name = x.region_detail_name
);


-- ========================
-- 2. user
-- ========================
INSERT INTO "user" (
    created_at, deleted_at,
    region, region_detail,
    updated_at,
    user_email, user_name, user_nickname,
    user_password, user_permission
)
SELECT NOW(), NULL, v.region, v.region_detail, NOW(),
       v.user_email, v.user_name, v.user_nickname, v.user_password, v.user_permission
FROM (VALUES
          ('SEOUL', 'GANGNAM', 'u1@test.com', 'user1', 'nick1', '1234', 'USER'),
          ('SEOUL', 'JONGNO', 'u2@test.com', 'user2', 'nick2', '1234', 'USER'),
          ('BUSAN', 'HAEUNDAE', 'u3@test.com', 'user3', 'nick3', '1234', 'USER'),
          ('BUSAN', 'SUYEONG', 'u4@test.com', 'user4', 'nick4', '1234', 'USER'),
          ('DAEGU', 'SUSEONG', 'u5@test.com', 'user5', 'nick5', '1234', 'USER'),
          ('INCHEON', 'NAMGU', 'u6@test.com', 'user6', 'nick6', '1234', 'USER'),
          ('DAEJEON', 'YUSEONG', 'u7@test.com', 'user7', 'nick7', '1234', 'USER'),
          ('GWANGJU', 'DONGGU', 'u8@test.com', 'user8', 'nick8', '1234', 'USER'),
          ('ULSAN', 'NAMGU', 'u9@test.com', 'user9', 'nick9', '1234', 'USER'),
          ('SEOUL', 'MAPO', 'u10@test.com', 'user10', 'nick10', '1234', 'USER')
     ) AS v(region, region_detail, user_email, user_name, user_nickname, user_password, user_permission)
WHERE NOT EXISTS (
    SELECT 1 FROM "user" u WHERE u.user_email = v.user_email
);


-- ========================
-- 3. community
-- ========================
INSERT INTO community (
    community_name,
    created_at,
    deleted_at,
    introduce,
    simple_introduce,
    updated_at,
    community_region_id
)
SELECT v.community_name, NOW(), NULL, v.introduce, v.simple_introduce, NOW(), v.community_region_id
FROM (VALUES
          ('community1', 'intro1', 'short1', 1),
          ('community2', 'intro2', 'short2', 2),
          ('community3', 'intro3', 'short3', 3),
          ('community4', 'intro4', 'short4', 4),
          ('community5', 'intro5', 'short5', 5),
          ('community6', 'intro6', 'short6', 6),
          ('community7', 'intro7', 'short7', 7),
          ('community8', 'intro8', 'short8', 6),
          ('community9', 'intro9', 'short9', 7),
          ('community10', 'intro10', 'short10', 1)
     ) AS v(community_name, introduce, simple_introduce, community_region_id)
WHERE NOT EXISTS (
    SELECT 1 FROM community c WHERE c.community_name = v.community_name
);


-- ========================
-- 4. category
-- ========================
INSERT INTO category (name, community_id)
SELECT v.name, v.community_id
FROM (VALUES
          ('GENERAL', 1),
          ('NOTICE', 1),
          ('FREE', 1),
          ('QNA', 1),
          ('HOT', 1),
          ('INFO', 1),
          ('EVENT', 1),
          ('REVIEW', 1),
          ('CHAT', 1),
          ('ETC', 1)
     ) AS v(name, community_id)
WHERE NOT EXISTS (
    SELECT 1 FROM category c WHERE c.name = v.name AND c.community_id = v.community_id
);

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
    (1, 'content1', NOW(), NULL, NULL, 'title1', NOW(), 0, 1, 1, 1),
    (2, 'content2', NOW(), NULL, NULL, 'title2', NOW(), 0, 2, 2, 2),
    (3, 'content3', NOW(), NULL, NULL, 'title3', NOW(), 0, 3, 3, 3),
    (4, 'content4', NOW(), NULL, NULL, 'title4', NOW(), 0, 4, 4, 4),
    (5, 'content5', NOW(), NULL, NULL, 'title5', NOW(), 0, 5, 5, 5),
    (6, 'content6', NOW(), NULL, NULL, 'title6', NOW(), 0, 6, 6, 6),
    (7, 'content7', NOW(), NULL, NULL, 'title7', NOW(), 0, 7, 7, 7),
    (8, 'content8', NOW(), NULL, NULL, 'title8', NOW(), 0, 8, 8, 8),
    (9, 'content9', NOW(), NULL, NULL, 'title9', NOW(), 0, 9, 9, 9),
    (10, 'content10', NOW(), NULL, NULL, 'title10', NOW(), 0, 10, 10, 10)
    ON CONFLICT (id) DO NOTHING;

SELECT setval(pg_get_serial_sequence('post', 'id'), (SELECT COALESCE(MAX(id), 1) FROM post));
