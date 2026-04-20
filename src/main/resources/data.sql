INSERT INTO region (id, created_at, deleted_at, region_name, region_detail_name, updated_at)
VALUES
(1, NOW(), NULL, 'SEOUL', 'GANGNAM', NOW()),
(2, NOW(), NULL, 'SEOUL', 'JONGNO', NOW()),
(3, NOW(), NULL, 'SEOUL', 'MAPO', NOW()),
(4, NOW(), NULL, 'BUSAN', 'HAEUNDAE', NOW()),
(5, NOW(), NULL, 'BUSAN', 'SUYEONG', NOW()),
(6, NOW(), NULL, 'DAEGU', 'SUSEONG', NOW()),
(7, NOW(), NULL, 'INCHEON', 'NAMGU', NOW()),
(8, NOW(), NULL, 'DAEJEON', 'YUSEONG', NOW()),
(9, NOW(), NULL, 'GWANGJU', 'DONGGU', NOW()),
(10, NOW(), NULL, 'ULSAN', 'NAMGU', NOW());

INSERT INTO "user" (
    id, created_at, deleted_at,
    region, region_detail,
    updated_at,
    user_email, user_name, user_nickname,
    user_password, user_permission
) VALUES
(1, NOW(), NULL, 'SEOUL', 'GANGNAM', NOW(), 'u1@test.com', 'user1', 'nick1', '1234', 'USER'),
(2, NOW(), NULL, 'SEOUL', 'JONGNO', NOW(), 'u2@test.com', 'user2', 'nick2', '1234', 'USER'),
(3, NOW(), NULL, 'BUSAN', 'HAEUNDAE', NOW(), 'u3@test.com', 'user3', 'nick3', '1234', 'USER'),
(4, NOW(), NULL, 'BUSAN', 'SUYEONG', NOW(), 'u4@test.com', 'user4', 'nick4', '1234', 'USER'),
(5, NOW(), NULL, 'DAEGU', 'SUSEONG', NOW(), 'u5@test.com', 'user5', 'nick5', '1234', 'USER'),
(6, NOW(), NULL, 'INCHEON', 'NAMGU', NOW(), 'u6@test.com', 'user6', 'nick6', '1234', 'USER'),
(7, NOW(), NULL, 'DAEJEON', 'YUSEONG', NOW(), 'u7@test.com', 'user7', 'nick7', '1234', 'USER'),
(8, NOW(), NULL, 'GWANGJU', 'DONGGU', NOW(), 'u8@test.com', 'user8', 'nick8', '1234', 'USER'),
(9, NOW(), NULL, 'ULSAN', 'NAMGU', NOW(), 'u9@test.com', 'user9', 'nick9', '1234', 'USER'),
(10, NOW(), NULL, 'SEOUL', 'MAPO', NOW(), 'u10@test.com', 'user10', 'nick10', '1234', 'USER');

INSERT INTO community (
    id,
    community_name,
    created_at,
    deleted_at,
    introduce,
    simple_introduce,
    updated_at,
    community_region_id
) VALUES
(1, 'community1', NOW(), NULL, 'intro1', 'short1', NOW(), 1),
(2, 'community2', NOW(), NULL, 'intro2', 'short2', NOW(), 2),
(3, 'community3', NOW(), NULL, 'intro3', 'short3', NOW(), 3),
(4, 'community4', NOW(), NULL, 'intro4', 'short4', NOW(), 4),
(5, 'community5', NOW(), NULL, 'intro5', 'short5', NOW(), 5),
(6, 'community6', NOW(), NULL, 'intro6', 'short6', NOW(), 6),
(7, 'community7', NOW(), NULL, 'intro7', 'short7', NOW(), 7),
(8, 'community8', NOW(), NULL, 'intro8', 'short8', NOW(), 8),
(9, 'community9', NOW(), NULL, 'intro9', 'short9', NOW(), 9),
(10, 'community10', NOW(), NULL, 'intro10', 'short10', NOW(), 10);
INSERT INTO category (id, "name") VALUES
(1, 'GENERAL'),
(2, 'NOTICE'),
(3, 'FREE'),
(4, 'QNA'),
(5, 'HOT'),
(6, 'INFO'),
(7, 'EVENT'),
(8, 'REVIEW'),
(9, 'CHAT'),
(10, 'ETC');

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
) VALUES
(1, 'content1', NOW(), NULL, NULL, 'title1', NOW(), 0, 1, 1, 1),
(2, 'content2', NOW(), NULL, NULL, 'title2', NOW(), 0, 2, 2, 2),
(3, 'content3', NOW(), NULL, NULL, 'title3', NOW(), 0, 3, 3, 3),
(4, 'content4', NOW(), NULL, NULL, 'title4', NOW(), 0, 4, 4, 4),
(5, 'content5', NOW(), NULL, NULL, 'title5', NOW(), 0, 5, 5, 5),
(6, 'content6', NOW(), NULL, NULL, 'title6', NOW(), 0, 6, 6, 6),
(7, 'content7', NOW(), NULL, NULL, 'title7', NOW(), 0, 7, 7, 7),
(8, 'content8', NOW(), NULL, NULL, 'title8', NOW(), 0, 8, 8, 8),
(9, 'content9', NOW(), NULL, NULL, 'title9', NOW(), 0, 9, 9, 9),
(10, 'content10', NOW(), NULL, NULL, 'title10', NOW(), 0, 10, 10, 10);