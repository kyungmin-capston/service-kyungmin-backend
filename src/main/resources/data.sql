-- ========================
-- 1. region
-- ========================
-- 기존 축약 시·도 데이터는 외래 키를 보존하면서 조회 대상에서 제외합니다.
UPDATE region_detail
SET deleted_at = NOW(), updated_at = NOW()
WHERE deleted_at IS NULL
  AND region_id IN (
      SELECT id
      FROM region
      WHERE region_name IN ('서울', '부산', '대구', '인천', '대전', '광주', '울산')
        AND deleted_at IS NULL
  );

UPDATE region
SET deleted_at = NOW(), updated_at = NOW()
WHERE region_name IN ('서울', '부산', '대구', '인천', '대전', '광주', '울산')
  AND deleted_at IS NULL;

-- 대한민국 17개 시·도. 기존 DB에 같은 이름이 있으면 중복 생성하지 않습니다.
INSERT INTO region (created_at, deleted_at, region_name, updated_at)
SELECT NOW(), NULL, v.region_name, NOW()
FROM (VALUES
          ('서울특별시'),
          ('부산광역시'),
          ('대구광역시'),
          ('인천광역시'),
          ('광주광역시'),
          ('대전광역시'),
          ('울산광역시'),
          ('세종특별자치시'),
          ('경기도'),
          ('강원특별자치도'),
          ('충청북도'),
          ('충청남도'),
          ('전북특별자치도'),
          ('전라남도'),
          ('경상북도'),
          ('경상남도'),
          ('제주특별자치도')
     ) AS v(region_name)
WHERE NOT EXISTS (
    SELECT 1 FROM region r WHERE r.region_name = v.region_name AND r.deleted_at IS NULL
);

-- ========================
-- 1-b. region_detail
-- ========================
-- 사용자가 제공한 시·도별 시·군·구 목록.
INSERT INTO region_detail (created_at, deleted_at, region_detail_name, updated_at, region_id)
SELECT NOW(), NULL, x.region_detail_name, NOW(), r.id
FROM (VALUES
          ('서울특별시', '종로구'),
          ('서울특별시', '중구'),
          ('서울특별시', '용산구'),
          ('서울특별시', '성동구'),
          ('서울특별시', '광진구'),
          ('서울특별시', '동대문구'),
          ('서울특별시', '중랑구'),
          ('서울특별시', '성북구'),
          ('서울특별시', '강북구'),
          ('서울특별시', '도봉구'),
          ('서울특별시', '노원구'),
          ('서울특별시', '은평구'),
          ('서울특별시', '서대문구'),
          ('서울특별시', '마포구'),
          ('서울특별시', '양천구'),
          ('서울특별시', '강서구'),
          ('서울특별시', '구로구'),
          ('서울특별시', '금천구'),
          ('서울특별시', '영등포구'),
          ('서울특별시', '동작구'),
          ('서울특별시', '관악구'),
          ('서울특별시', '서초구'),
          ('서울특별시', '강남구'),
          ('서울특별시', '송파구'),
          ('서울특별시', '강동구'),
          ('부산광역시', '중구'),
          ('부산광역시', '서구'),
          ('부산광역시', '동구'),
          ('부산광역시', '영도구'),
          ('부산광역시', '부산진구'),
          ('부산광역시', '동래구'),
          ('부산광역시', '남구'),
          ('부산광역시', '북구'),
          ('부산광역시', '해운대구'),
          ('부산광역시', '사하구'),
          ('부산광역시', '금정구'),
          ('부산광역시', '강서구'),
          ('부산광역시', '연제구'),
          ('부산광역시', '수영구'),
          ('부산광역시', '사상구'),
          ('부산광역시', '기장군'),
          ('대구광역시', '중구'),
          ('대구광역시', '동구'),
          ('대구광역시', '서구'),
          ('대구광역시', '남구'),
          ('대구광역시', '북구'),
          ('대구광역시', '수성구'),
          ('대구광역시', '달서구'),
          ('대구광역시', '달성군'),
          ('대구광역시', '군위군'),
          ('인천광역시', '중구'),
          ('인천광역시', '동구'),
          ('인천광역시', '미추홀구'),
          ('인천광역시', '연수구'),
          ('인천광역시', '남동구'),
          ('인천광역시', '부평구'),
          ('인천광역시', '계양구'),
          ('인천광역시', '서구'),
          ('인천광역시', '강화군'),
          ('인천광역시', '옹진군'),
          ('광주광역시', '동구'),
          ('광주광역시', '서구'),
          ('광주광역시', '남구'),
          ('광주광역시', '북구'),
          ('광주광역시', '광산구'),
          ('대전광역시', '동구'),
          ('대전광역시', '중구'),
          ('대전광역시', '서구'),
          ('대전광역시', '유성구'),
          ('대전광역시', '대덕구'),
          ('울산광역시', '중구'),
          ('울산광역시', '남구'),
          ('울산광역시', '동구'),
          ('울산광역시', '북구'),
          ('울산광역시', '울주군'),
          ('세종특별자치시', '세종특별자치시'),
          ('경기도', '수원시'),
          ('경기도', '용인시'),
          ('경기도', '고양시'),
          ('경기도', '화성시'),
          ('경기도', '성남시'),
          ('경기도', '부천시'),
          ('경기도', '남양주시'),
          ('경기도', '안산시'),
          ('경기도', '평택시'),
          ('경기도', '안양시'),
          ('경기도', '시흥시'),
          ('경기도', '파주시'),
          ('경기도', '김포시'),
          ('경기도', '의정부시'),
          ('경기도', '광주시'),
          ('경기도', '하남시'),
          ('경기도', '광명시'),
          ('경기도', '군포시'),
          ('경기도', '양주시'),
          ('경기도', '오산시'),
          ('경기도', '이천시'),
          ('경기도', '안성시'),
          ('경기도', '구리시'),
          ('경기도', '의왕시'),
          ('경기도', '포천시'),
          ('경기도', '여주시'),
          ('경기도', '동두천시'),
          ('경기도', '과천시'),
          ('경기도', '가평군'),
          ('경기도', '양평군'),
          ('경기도', '연천군'),
          ('강원특별자치도', '춘천시'),
          ('강원특별자치도', '원주시'),
          ('강원특별자치도', '강릉시'),
          ('강원특별자치도', '동해시'),
          ('강원특별자치도', '태백시'),
          ('강원특별자치도', '속초시'),
          ('강원특별자치도', '삼척시'),
          ('강원특별자치도', '홍천군'),
          ('강원특별자치도', '횡성군'),
          ('강원특별자치도', '영월군'),
          ('강원특별자치도', '평창군'),
          ('강원특별자치도', '정선군'),
          ('강원특별자치도', '철원군'),
          ('강원특별자치도', '화천군'),
          ('강원특별자치도', '양구군'),
          ('강원특별자치도', '인제군'),
          ('강원특별자치도', '고성군'),
          ('강원특별자치도', '양양군'),
          ('충청북도', '청주시'),
          ('충청북도', '충주시'),
          ('충청북도', '제천시'),
          ('충청북도', '보은군'),
          ('충청북도', '옥천군'),
          ('충청북도', '영동군'),
          ('충청북도', '증평군'),
          ('충청북도', '진천군'),
          ('충청북도', '괴산군'),
          ('충청북도', '음성군'),
          ('충청북도', '단양군'),
          ('충청남도', '천안시'),
          ('충청남도', '공주시'),
          ('충청남도', '보령시'),
          ('충청남도', '아산시'),
          ('충청남도', '서산시'),
          ('충청남도', '논산시'),
          ('충청남도', '계룡시'),
          ('충청남도', '당진시'),
          ('충청남도', '금산군'),
          ('충청남도', '부여군'),
          ('충청남도', '서천군'),
          ('충청남도', '청양군'),
          ('충청남도', '홍성군'),
          ('충청남도', '예산군'),
          ('충청남도', '태안군'),
          ('전북특별자치도', '전주시'),
          ('전북특별자치도', '군산시'),
          ('전북특별자치도', '익산시'),
          ('전북특별자치도', '정읍시'),
          ('전북특별자치도', '남원시'),
          ('전북특별자치도', '김제시'),
          ('전북특별자치도', '완주군'),
          ('전북특별자치도', '진안군'),
          ('전북특별자치도', '무주군'),
          ('전북특별자치도', '장수군'),
          ('전북특별자치도', '임실군'),
          ('전북특별자치도', '순창군'),
          ('전북특별자치도', '고창군'),
          ('전북특별자치도', '부안군'),
          ('전라남도', '목포시'),
          ('전라남도', '여수시'),
          ('전라남도', '순천시'),
          ('전라남도', '나주시'),
          ('전라남도', '광양시'),
          ('전라남도', '담양군'),
          ('전라남도', '곡성군'),
          ('전라남도', '구례군'),
          ('전라남도', '고흥군'),
          ('전라남도', '보성군'),
          ('전라남도', '화순군'),
          ('전라남도', '장흥군'),
          ('전라남도', '강진군'),
          ('전라남도', '해남군'),
          ('전라남도', '영암군'),
          ('전라남도', '무안군'),
          ('전라남도', '함평군'),
          ('전라남도', '영광군'),
          ('전라남도', '장성군'),
          ('전라남도', '완도군'),
          ('전라남도', '진도군'),
          ('전라남도', '신안군'),
          ('경상북도', '포항시'),
          ('경상북도', '경주시'),
          ('경상북도', '김천시'),
          ('경상북도', '안동시'),
          ('경상북도', '구미시'),
          ('경상북도', '영주시'),
          ('경상북도', '영천시'),
          ('경상북도', '상주시'),
          ('경상북도', '문경시'),
          ('경상북도', '경산시'),
          ('경상북도', '의성군'),
          ('경상북도', '청송군'),
          ('경상북도', '영양군'),
          ('경상북도', '영덕군'),
          ('경상북도', '청도군'),
          ('경상북도', '고령군'),
          ('경상북도', '성주군'),
          ('경상북도', '칠곡군'),
          ('경상북도', '예천군'),
          ('경상북도', '봉화군'),
          ('경상북도', '울진군'),
          ('경상북도', '울릉군'),
          ('경상남도', '창원시'),
          ('경상남도', '진주시'),
          ('경상남도', '통영시'),
          ('경상남도', '사천시'),
          ('경상남도', '김해시'),
          ('경상남도', '밀양시'),
          ('경상남도', '거제시'),
          ('경상남도', '양산시'),
          ('경상남도', '의령군'),
          ('경상남도', '함안군'),
          ('경상남도', '창녕군'),
          ('경상남도', '고성군'),
          ('경상남도', '남해군'),
          ('경상남도', '하동군'),
          ('경상남도', '산청군'),
          ('경상남도', '함양군'),
          ('경상남도', '거창군'),
          ('경상남도', '합천군'),
          ('제주특별자치도', '제주시'),
          ('제주특별자치도', '서귀포시')
     ) AS x(region_name, region_detail_name)
         JOIN (
    SELECT region_name, MIN(id) AS id
    FROM region
    WHERE deleted_at IS NULL
    GROUP BY region_name
) r ON r.region_name = x.region_name
WHERE NOT EXISTS (
    SELECT 1
    FROM region_detail rd
    WHERE rd.region_id = r.id
      AND rd.region_detail_name = x.region_detail_name
      AND rd.deleted_at IS NULL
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
          ('서울특별시', '강남구', 'u1@test.com', 'user1', 'nick1', '1234', 'USER'),
          ('서울특별시', '종로구', 'u2@test.com', 'user2', 'nick2', '1234', 'USER'),
          ('부산광역시', '해운대구', 'u3@test.com', 'user3', 'nick3', '1234', 'USER'),
          ('부산광역시', '수영구', 'u4@test.com', 'user4', 'nick4', '1234', 'USER'),
          ('대구광역시', '수성구', 'u5@test.com', 'user5', 'nick5', '1234', 'USER'),
          ('인천광역시', '미추홀구', 'u6@test.com', 'user6', 'nick6', '1234', 'USER'),
          ('대전광역시', '유성구', 'u7@test.com', 'user7', 'nick7', '1234', 'USER'),
          ('광주광역시', '동구', 'u8@test.com', 'user8', 'nick8', '1234', 'USER'),
          ('울산광역시', '남구', 'u9@test.com', 'user9', 'nick9', '1234', 'USER'),
          ('서울특별시', '마포구', 'u10@test.com', 'user10', 'nick10', '1234', 'USER')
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

-- ========================
-- 6. dog breed reference
-- ========================
INSERT INTO dog_breed (
    breed_code, canonical_name, aliases, size_group,
    senior_age_threshold_years, reference_max_weight_kg, activity_need
)
VALUES
    ('chihuahua', '치와와', 'chihuahua', 'TOY_SMALL', 11, 3, 'TYPICAL'),
    ('yorkshire-terrier', '요크셔 테리어', 'yorkshire terrier|yorkie|요키', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('pomeranian', '포메라니안', 'pomeranian|pom|포메|포메라니언', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('maltese', '말티즈', 'maltese', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('toy-poodle', '토이 푸들', 'toy poodle|토이푸들', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('miniature-poodle', '미니어처 푸들', 'miniature poodle|미니어처푸들|미니푸들', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('bichon-frise', '비숑 프리제', 'bichon frise|bichon|비숑프리제|비숑', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('papillon', '파피용', 'papillon', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('pekingese', '페키니즈', 'pekingese', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('pug', '퍼그', 'pug', 'TOY_SMALL', 11, 10, 'TYPICAL'),
    ('shih-tzu', '시추', 'shih tzu|shih-tzu|시츄', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('japanese-chin', '재패니즈 친', 'japanese chin|재패니즈친', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('italian-greyhound', '이탈리안 그레이하운드', 'italian greyhound|이탈리안그레이하운드|아이쥐', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('miniature-pinscher', '미니어처 핀셔', 'miniature pinscher|min pin|미니핀', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('brussels-griffon', '브뤼셀 그리펀', 'brussels griffon|브뤼셀그리펀|브뤼셀그리폰', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('affenpinscher', '아펜핀셔', 'affenpinscher', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('chinese-crested', '차이니즈 크레스티드', 'chinese crested|차이니즈크레스티드', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('havanese', '하바니즈', 'havanese', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('coton-de-tulear', '코통 드 툴레아', 'coton de tulear|코통드툴레아', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('silky-terrier', '실키 테리어', 'silky terrier|실키테리어', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('toy-fox-terrier', '토이 폭스 테리어', 'toy fox terrier|토이폭스테리어', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('american-eskimo-toy', '아메리칸 에스키모 독 (토이)', 'american eskimo dog toy|아메리칸에스키모독', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('english-toy-spaniel', '잉글리시 토이 스패니얼', 'english toy spaniel|잉글리시토이스패니얼', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('miniature-dachshund', '미니어처 닥스훈트', 'miniature dachshund|미니닥스훈트|미니 닥스훈트', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('dachshund', '닥스훈트', 'dachshund|standard dachshund|닥스', 'SMALL', 10, 14, 'TYPICAL'),
    ('jack-russell-terrier', '잭 러셀 테리어', 'jack russell terrier|jack russell|잭러셀테리어', 'SMALL', 10, 8, 'HIGHER'),
    ('west-highland-white-terrier', '웨스트 하이랜드 화이트 테리어', 'west highland white terrier|westie|웨스트하이랜드화이트테리어|웨스티', 'SMALL', 10, 10, 'TYPICAL'),
    ('cairn-terrier', '케언 테리어', 'cairn terrier|케언테리어', 'SMALL', 10, 8, 'TYPICAL'),
    ('scottish-terrier', '스코티시 테리어', 'scottish terrier|scottie|스코티시테리어', 'SMALL', 10, 11, 'TYPICAL'),
    ('border-terrier', '보더 테리어', 'border terrier|보더테리어', 'SMALL', 10, 7, 'HIGHER'),
    ('miniature-schnauzer', '미니어처 슈나우저', 'miniature schnauzer|미니어처슈나우저|미니슈나우저', 'SMALL', 10, 9, 'TYPICAL'),
    ('lhasa-apso', '라사 압소', 'lhasa apso|라사압소', 'SMALL', 10, 9, 'TYPICAL'),
    ('boston-terrier', '보스턴 테리어', 'boston terrier|보스턴테리어', 'SMALL', 10, 12, 'TYPICAL'),
    ('french-bulldog', '프렌치 불도그', 'french bulldog|frenchie|프렌치불독|프렌치불도그', 'SMALL', 10, 14, 'TYPICAL'),
    ('pembroke-welsh-corgi', '웰시 코기 펨브로크', 'pembroke welsh corgi|welsh corgi pembroke|웰시코기|펨브로크', 'SMALL', 10, 14, 'TYPICAL'),
    ('cardigan-welsh-corgi', '웰시 코기 카디건', 'cardigan welsh corgi|welsh corgi cardigan|카디건웰시코기', 'SMALL', 10, 17, 'TYPICAL'),
    ('shiba-inu', '시바견', 'shiba inu|shiba|시바', 'SMALL', 10, 11, 'TYPICAL'),
    ('basenji', '바센지', 'basenji', 'SMALL', 10, 11, 'TYPICAL'),
    ('cavalier-king-charles-spaniel', '카발리에 킹 찰스 스패니얼', 'cavalier king charles spaniel|cavalier|카발리에킹찰스스패니얼|캐벌리어킹찰스스패니얼', 'SMALL', 10, 10, 'TYPICAL'),
    ('shetland-sheepdog', '셔틀랜드 쉽독', 'shetland sheepdog|sheltie|셰틀랜드쉽독|셸티', 'SMALL', 10, 14, 'TYPICAL'),
    ('tibetan-terrier', '티베탄 테리어', 'tibetan terrier|티베탄테리어', 'SMALL', 10, 14, 'TYPICAL'),
    ('schipperke', '스키퍼키', 'schipperke', 'SMALL', 10, 9, 'TYPICAL'),
    ('bedlington-terrier', '베들링턴 테리어', 'bedlington terrier|베들링턴테리어', 'SMALL', 10, 11, 'TYPICAL'),
    ('fox-terrier', '폭스 테리어', 'fox terrier|wire fox terrier|폭스테리어', 'SMALL', 10, 9, 'HIGHER'),
    ('american-eskimo-standard', '아메리칸 에스키모 독', 'american eskimo dog|아메리칸에스키모', 'SMALL', 10, 16, 'TYPICAL'),
    ('beagle', '비글', 'beagle', 'MEDIUM', 9, 15, 'TYPICAL'),
    ('basset-hound', '바셋 하운드', 'basset hound|바셋하운드', 'MEDIUM', 9, 29, 'TYPICAL'),
    ('cocker-spaniel', '코커 스패니얼', 'cocker spaniel|코커스패니얼', 'MEDIUM', 9, 14, 'TYPICAL'),
    ('english-cocker-spaniel', '잉글리시 코커 스패니얼', 'english cocker spaniel|잉글리시코커스패니얼', 'MEDIUM', 9, 16, 'TYPICAL'),
    ('american-cocker-spaniel', '아메리칸 코커 스패니얼', 'american cocker spaniel|아메리칸코커스패니얼', 'MEDIUM', 9, 14, 'TYPICAL'),
    ('whippet', '휘핏', 'whippet', 'MEDIUM', 9, 18, 'HIGHER'),
    ('staffordshire-bull-terrier', '스태퍼드셔 불 테리어', 'staffordshire bull terrier|staffy|스태퍼드셔불테리어', 'MEDIUM', 9, 17, 'TYPICAL'),
    ('border-collie', '보더 콜리', 'border collie|보더콜리', 'MEDIUM', 9, 23, 'HIGHER'),
    ('australian-shepherd', '오스트레일리안 셰퍼드', 'australian shepherd|aussie|오스트레일리안셰퍼드|오시', 'MEDIUM', 9, 29, 'HIGHER'),
    ('australian-cattle-dog', '오스트레일리안 캐틀 독', 'australian cattle dog|blue heeler|오스트레일리안캐틀독', 'MEDIUM', 9, 23, 'HIGHER'),
    ('brittany', '브리타니', 'brittany|브리타니스패니얼', 'MEDIUM', 9, 20, 'HIGHER'),
    ('bull-terrier', '불 테리어', 'bull terrier|불테리어', 'MEDIUM', 9, 32, 'TYPICAL'),
    ('chow-chow', '차우차우', 'chow chow', 'MEDIUM', 9, 32, 'TYPICAL'),
    ('dalmatian', '달마시안', 'dalmatian', 'MEDIUM', 9, 32, 'HIGHER'),
    ('english-springer-spaniel', '잉글리시 스프링어 스패니얼', 'english springer spaniel|잉글리시스프링어스패니얼', 'MEDIUM', 9, 23, 'HIGHER'),
    ('standard-poodle', '스탠더드 푸들', 'standard poodle|스탠다드푸들|스탠더드푸들', 'MEDIUM', 9, 32, 'HIGHER'),
    ('shar-pei', '샤페이', 'shar pei|chinese shar pei', 'MEDIUM', 9, 27, 'TYPICAL'),
    ('standard-schnauzer', '스탠더드 슈나우저', 'standard schnauzer|스탠다드슈나우저', 'MEDIUM', 9, 23, 'TYPICAL'),
    ('welsh-springer-spaniel', '웰시 스프링어 스패니얼', 'welsh springer spaniel|웰시스프링어스패니얼', 'MEDIUM', 9, 25, 'TYPICAL'),
    ('finnish-spitz', '핀란드 스피츠', 'finnish spitz|핀란드스피츠', 'MEDIUM', 9, 16, 'TYPICAL'),
    ('keeshond', '키스혼드', 'keeshond|키스혼', 'MEDIUM', 9, 18, 'TYPICAL'),
    ('norwegian-buhund', '노르웨이언 부훈트', 'norwegian buhund|노르웨이언부훈트', 'MEDIUM', 9, 18, 'TYPICAL'),
    ('american-staffordshire-terrier', '아메리칸 스태퍼드셔 테리어', 'american staffordshire terrier|amstaff|아메리칸스태퍼드셔테리어', 'MEDIUM', 9, 32, 'HIGHER'),
    ('english-bulldog', '잉글리시 불도그', 'english bulldog|bulldog|잉글리시불독|불도그', 'MEDIUM', 9, 25, 'TYPICAL'),
    ('soft-coated-wheaten-terrier', '소프트 코티드 휘튼 테리어', 'soft coated wheaten terrier|휘튼테리어', 'MEDIUM', 9, 21, 'TYPICAL'),
    ('labrador-retriever', '래브라도 리트리버', 'labrador retriever|labrador|래브라도리트리버|랩', 'LARGE', 8, 36, 'TYPICAL'),
    ('golden-retriever', '골든 리트리버', 'golden retriever|골든리트리버|골든', 'LARGE', 8, 34, 'TYPICAL'),
    ('german-shepherd', '저먼 셰퍼드', 'german shepherd|german shepherd dog|저먼셰퍼드|독일셰퍼드', 'LARGE', 8, 40, 'TYPICAL'),
    ('siberian-husky', '시베리안 허스키', 'siberian husky|husky|시베리안허스키|허스키', 'LARGE', 8, 28, 'HIGHER'),
    ('alaskan-malamute', '알래스칸 말라뮤트', 'alaskan malamute|말라뮤트|알래스칸말라뮤트', 'LARGE', 8, 43, 'TYPICAL'),
    ('akita', '아키타', 'akita|akita inu|아키타견', 'LARGE', 8, 59, 'TYPICAL'),
    ('doberman', '도베르만', 'doberman pinscher|doberman|도베르만핀셔', 'LARGE', 8, 45, 'TYPICAL'),
    ('rottweiler', '로트와일러', 'rottweiler|로트바일러', 'LARGE', 8, 60, 'TYPICAL'),
    ('boxer', '복서', 'boxer', 'LARGE', 8, 36, 'TYPICAL'),
    ('bernese-mountain-dog', '버니즈 마운틴 독', 'bernese mountain dog|bernese|버니즈마운틴독', 'LARGE', 8, 52, 'TYPICAL'),
    ('collie', '콜리', 'rough collie|smooth collie|collie|러프콜리|스무스콜리', 'LARGE', 8, 34, 'TYPICAL'),
    ('german-shorthaired-pointer', '저먼 쇼트헤어드 포인터', 'german shorthaired pointer|저먼쇼트헤어드포인터', 'LARGE', 8, 34, 'HIGHER'),
    ('german-wirehaired-pointer', '저먼 와이어헤어드 포인터', 'german wirehaired pointer|저먼와이어헤어드포인터', 'LARGE', 8, 34, 'HIGHER'),
    ('weimaraner', '바이마라너', 'weimaraner', 'LARGE', 8, 40, 'HIGHER'),
    ('vizsla', '비즐라', 'vizsla', 'LARGE', 8, 30, 'HIGHER'),
    ('irish-setter', '아이리시 세터', 'irish setter|아이리시세터', 'LARGE', 8, 32, 'HIGHER'),
    ('gordon-setter', '고든 세터', 'gordon setter|고든세터', 'LARGE', 8, 36, 'HIGHER'),
    ('airedale-terrier', '에어데일 테리어', 'airedale terrier|에어데일테리어', 'LARGE', 8, 28, 'HIGHER'),
    ('afghan-hound', '아프간 하운드', 'afghan hound|아프간하운드', 'LARGE', 8, 34, 'TYPICAL'),
    ('borzoi', '보르조이', 'borzoi|러시안울프하운드', 'LARGE', 8, 48, 'TYPICAL'),
    ('greyhound', '그레이하운드', 'greyhound', 'LARGE', 8, 40, 'TYPICAL'),
    ('saluki', '살루키', 'saluki', 'LARGE', 8, 30, 'TYPICAL'),
    ('rhodesian-ridgeback', '로디지안 리지백', 'rhodesian ridgeback|로디지안리지백', 'LARGE', 8, 39, 'TYPICAL'),
    ('bloodhound', '블러드하운드', 'bloodhound', 'LARGE', 8, 50, 'TYPICAL'),
    ('chesapeake-bay-retriever', '체서피크 베이 리트리버', 'chesapeake bay retriever|체서피크베이리트리버', 'LARGE', 8, 36, 'TYPICAL'),
    ('old-english-sheepdog', '올드 잉글리시 쉽독', 'old english sheepdog|bobtail|밥테일|올드잉글리시쉽독', 'LARGE', 8, 45, 'TYPICAL'),
    ('briard', '브리아드', 'briard', 'LARGE', 8, 41, 'TYPICAL'),
    ('belgian-malinois', '벨지안 말리노이즈', 'belgian malinois|말리노이즈|벨지안말리노이즈', 'LARGE', 8, 36, 'HIGHER'),
    ('samoyed', '사모예드', 'samoyed', 'LARGE', 8, 30, 'TYPICAL'),
    ('cane-corso', '케인 코르소', 'cane corso|캉코르소|케인코르소', 'LARGE', 8, 50, 'TYPICAL'),
    ('dogue-de-bordeaux', '도그 드 보르도', 'dogue de bordeaux|french mastiff|프렌치마스티프', 'LARGE', 8, 65, 'TYPICAL'),
    ('boerboel', '보어보엘', 'boerboel|불렌바이서', 'LARGE', 8, 90, 'TYPICAL'),
    ('great-dane', '그레이트 데인', 'great dane|그레이트데인|저먼독', 'GIANT', 7, 90, 'TYPICAL'),
    ('english-mastiff', '잉글리시 마스티프', 'english mastiff|mastiff|마스티프', 'GIANT', 7, 100, 'TYPICAL'),
    ('bullmastiff', '불마스티프', 'bullmastiff', 'GIANT', 7, 59, 'TYPICAL'),
    ('saint-bernard', '세인트 버나드', 'saint bernard|st bernard|세인트버나드', 'GIANT', 7, 90, 'TYPICAL'),
    ('newfoundland', '뉴펀들랜드', 'newfoundland|뉴펀들랜드독', 'GIANT', 7, 68, 'TYPICAL'),
    ('irish-wolfhound', '아이리시 울프하운드', 'irish wolfhound|아이리시울프하운드', 'GIANT', 7, 55, 'TYPICAL'),
    ('leonberger', '레온베르거', 'leonberger', 'GIANT', 7, 77, 'TYPICAL'),
    ('great-pyrenees', '그레이트 피레니즈', 'great pyrenees|pyrenean mountain dog|피레니안마운틴독|그레이트피레니즈', 'GIANT', 7, 55, 'TYPICAL'),
    ('tibetan-mastiff', '티베탄 마스티프', 'tibetan mastiff|티베탄마스티프', 'GIANT', 7, 68, 'TYPICAL'),
    ('anatolian-shepherd', '아나톨리안 셰퍼드', 'anatolian shepherd|아나톨리안셰퍼드', 'GIANT', 7, 68, 'TYPICAL'),
    ('caucasian-shepherd', '코카시안 셰퍼드', 'caucasian shepherd|caucasian ovcharka|코카시안셰퍼드', 'GIANT', 7, 90, 'TYPICAL'),
    ('kangal', '캉갈', 'kangal|캉갈셰퍼드', 'GIANT', 7, 66, 'TYPICAL'),
    ('black-russian-terrier', '블랙 러시안 테리어', 'black russian terrier|블랙러시안테리어', 'GIANT', 7, 60, 'TYPICAL'),
    ('scottish-deerhound', '스코티시 디어하운드', 'scottish deerhound|스코티시디어하운드', 'GIANT', 7, 50, 'TYPICAL'),
    ('korean-jindo', '진돗개', 'korean jindo|jindo|진도개|진돗개', 'MEDIUM', 9, 23, 'HIGHER'),
    ('pungsan-dog', '풍산개', 'pungsan dog|poongsan|풍산개', 'LARGE', 8, 35, 'TYPICAL'),
    ('sapsali', '삽살개', 'sapsali|sapsaree|삽살이|삽살개', 'MEDIUM', 9, 30, 'TYPICAL'),
    ('donggyeongi', '동경이', 'donggyeongi|donggyeong|동경견|경주개|동경이', 'MEDIUM', 9, 20, 'TYPICAL'),
    ('jeju-dog', '제주개', 'jeju dog|jeju native dog|제주견|제주개', 'MEDIUM', 9, 20, 'TYPICAL')
ON CONFLICT (breed_code) DO NOTHING;
