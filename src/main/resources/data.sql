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
          ('서울'),
          ('부산'),
          ('대구'),
          ('인천'),
          ('대전'),
          ('광주'),
          ('울산'),
          ('세종'),
          ('경기'),
          ('강원'),
          ('충북'),
          ('충남'),
          ('전북'),
          ('전남'),
          ('경북'),
          ('경남'),
          ('제주')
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
          ('서울', '종로구'),
          ('서울', '중구'),
          ('서울', '용산구'),
          ('서울', '성동구'),
          ('서울', '광진구'),
          ('서울', '동대문구'),
          ('서울', '중랑구'),
          ('서울', '성북구'),
          ('서울', '강북구'),
          ('서울', '도봉구'),
          ('서울', '노원구'),
          ('서울', '은평구'),
          ('서울', '서대문구'),
          ('서울', '마포구'),
          ('서울', '양천구'),
          ('서울', '강서구'),
          ('서울', '구로구'),
          ('서울', '금천구'),
          ('서울', '영등포구'),
          ('서울', '동작구'),
          ('서울', '관악구'),
          ('서울', '서초구'),
          ('서울', '강남구'),
          ('서울', '송파구'),
          ('서울', '강동구'),
          ('부산', '중구'),
          ('부산', '서구'),
          ('부산', '동구'),
          ('부산', '영도구'),
          ('부산', '부산진구'),
          ('부산', '동래구'),
          ('부산', '남구'),
          ('부산', '북구'),
          ('부산', '해운대구'),
          ('부산', '사하구'),
          ('부산', '금정구'),
          ('부산', '강서구'),
          ('부산', '연제구'),
          ('부산', '수영구'),
          ('부산', '사상구'),
          ('부산', '기장군'),
          ('대구', '중구'),
          ('대구', '동구'),
          ('대구', '서구'),
          ('대구', '남구'),
          ('대구', '북구'),
          ('대구', '수성구'),
          ('대구', '달서구'),
          ('대구', '달성군'),
          ('대구', '군위군'),
          ('인천', '중구'),
          ('인천', '동구'),
          ('인천', '미추홀구'),
          ('인천', '연수구'),
          ('인천', '남동구'),
          ('인천', '부평구'),
          ('인천', '계양구'),
          ('인천', '서구'),
          ('인천', '강화군'),
          ('인천', '옹진군'),
          ('광주', '동구'),
          ('광주', '서구'),
          ('광주', '남구'),
          ('광주', '북구'),
          ('광주', '광산구'),
          ('대전', '동구'),
          ('대전', '중구'),
          ('대전', '서구'),
          ('대전', '유성구'),
          ('대전', '대덕구'),
          ('울산', '중구'),
          ('울산', '남구'),
          ('울산', '동구'),
          ('울산', '북구'),
          ('울산', '울주군'),
          ('세종시', '세종시'),
          ('경기', '수원시'),
          ('경기', '용인시'),
          ('경기', '고양시'),
          ('경기', '화성시'),
          ('경기', '성남시'),
          ('경기', '부천시'),
          ('경기', '남양주시'),
          ('경기', '안산시'),
          ('경기', '평택시'),
          ('경기', '안양시'),
          ('경기', '시흥시'),
          ('경기', '파주시'),
          ('경기', '김포시'),
          ('경기', '의정부시'),
          ('경기', '광주시'),
          ('경기', '하남시'),
          ('경기', '광명시'),
          ('경기', '군포시'),
          ('경기', '양주시'),
          ('경기', '오산시'),
          ('경기', '이천시'),
          ('경기', '안성시'),
          ('경기', '구리시'),
          ('경기', '의왕시'),
          ('경기', '포천시'),
          ('경기', '여주시'),
          ('경기', '동두천시'),
          ('경기', '과천시'),
          ('경기', '가평군'),
          ('경기', '양평군'),
          ('경기', '연천군'),
          ('강원', '춘천시'),
          ('강원', '원주시'),
          ('강원', '강릉시'),
          ('강원', '동해시'),
          ('강원', '태백시'),
          ('강원', '속초시'),
          ('강원', '삼척시'),
          ('강원', '홍천군'),
          ('강원', '횡성군'),
          ('강원', '영월군'),
          ('강원', '평창군'),
          ('강원', '정선군'),
          ('강원', '철원군'),
          ('강원', '화천군'),
          ('강원', '양구군'),
          ('강원', '인제군'),
          ('강원', '고성군'),
          ('강원', '양양군'),
          ('충북', '청주시'),
          ('충북', '충주시'),
          ('충북', '제천시'),
          ('충북', '보은군'),
          ('충북', '옥천군'),
          ('충북', '영동군'),
          ('충북', '증평군'),
          ('충북', '진천군'),
          ('충북', '괴산군'),
          ('충북', '음성군'),
          ('충북', '단양군'),
          ('충남', '천안시'),
          ('충남', '공주시'),
          ('충남', '보령시'),
          ('충남', '아산시'),
          ('충남', '서산시'),
          ('충남', '논산시'),
          ('충남', '계룡시'),
          ('충남', '당진시'),
          ('충남', '금산군'),
          ('충남', '부여군'),
          ('충남', '서천군'),
          ('충남', '청양군'),
          ('충남', '홍성군'),
          ('충남', '예산군'),
          ('충남', '태안군'),
          ('전북', '전주시'),
          ('전북', '군산시'),
          ('전북', '익산시'),
          ('전북', '정읍시'),
          ('전북', '남원시'),
          ('전북', '김제시'),
          ('전북', '완주군'),
          ('전북', '진안군'),
          ('전북', '무주군'),
          ('전북', '장수군'),
          ('전북', '임실군'),
          ('전북', '순창군'),
          ('전북', '고창군'),
          ('전북', '부안군'),
          ('전남', '목포시'),
          ('전남', '여수시'),
          ('전남', '순천시'),
          ('전남', '나주시'),
          ('전남', '광양시'),
          ('전남', '담양군'),
          ('전남', '곡성군'),
          ('전남', '구례군'),
          ('전남', '고흥군'),
          ('전남', '보성군'),
          ('전남', '화순군'),
          ('전남', '장흥군'),
          ('전남', '강진군'),
          ('전남', '해남군'),
          ('전남', '영암군'),
          ('전남', '무안군'),
          ('전남', '함평군'),
          ('전남', '영광군'),
          ('전남', '장성군'),
          ('전남', '완도군'),
          ('전남', '진도군'),
          ('전남', '신안군'),
          ('경북', '포항시'),
          ('경북', '경주시'),
          ('경북', '김천시'),
          ('경북', '안동시'),
          ('경북', '구미시'),
          ('경북', '영주시'),
          ('경북', '영천시'),
          ('경북', '상주시'),
          ('경북', '문경시'),
          ('경북', '경산시'),
          ('경북', '의성군'),
          ('경북', '청송군'),
          ('경북', '영양군'),
          ('경북', '영덕군'),
          ('경북', '청도군'),
          ('경북', '고령군'),
          ('경북', '성주군'),
          ('경북', '칠곡군'),
          ('경북', '예천군'),
          ('경북', '봉화군'),
          ('경북', '울진군'),
          ('경북', '울릉군'),
          ('경남', '창원시'),
          ('경남', '진주시'),
          ('경남', '통영시'),
          ('경남', '사천시'),
          ('경남', '김해시'),
          ('경남', '밀양시'),
          ('경남', '거제시'),
          ('경남', '양산시'),
          ('경남', '의령군'),
          ('경남', '함안군'),
          ('경남', '창녕군'),
          ('경남', '고성군'),
          ('경남', '남해군'),
          ('경남', '하동군'),
          ('경남', '산청군'),
          ('경남', '함양군'),
          ('경남', '거창군'),
          ('경남', '합천군'),
          ('제주', '제주시'),
          ('제주', '서귀포시')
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
    ('weimaraner', '바이마라너', 'weimaraner', 'LARGE', 8, 40, 'HIGHER'),
    ('basenji', '바센지', 'basenji', 'SMALL', 10, 11, 'TYPICAL'),
    ('basset-hound', '바셋 하운드', 'basset hound|바셋하운드', 'MEDIUM', 9, 29, 'TYPICAL'),
    ('bernese-mountain-dog', '버니즈 마운틴 독', 'bernese mountain dog|bernese|버니즈마운틴독', 'LARGE', 8, 52, 'TYPICAL'),
    ('bedlington-terrier', '베들링턴 테리어', 'bedlington terrier|베들링턴테리어', 'SMALL', 10, 11, 'TYPICAL'),
    ('belgian-malinois', '벨지안 말리노이즈', 'belgian malinois|말리노이즈|벨지안말리노이즈', 'LARGE', 8, 36, 'HIGHER'),
    ('border-terrier', '보더 테리어', 'border terrier|보더테리어', 'SMALL', 10, 7, 'HIGHER'),
    ('border-collie', '보더 콜리', 'border collie|보더콜리', 'MEDIUM', 9, 23, 'HIGHER'),
    ('borzoi', '보르조이', 'borzoi|러시안울프하운드', 'LARGE', 8, 48, 'TYPICAL'),
    ('boston-terrier', '보스턴 테리어', 'boston terrier|보스턴테리어', 'SMALL', 10, 12, 'TYPICAL'),
    ('boerboel', '보어보엘', 'boerboel|불렌바이서', 'LARGE', 8, 90, 'TYPICAL'),
    ('boxer', '복서', 'boxer', 'LARGE', 8, 36, 'TYPICAL'),
    ('beagle', '비글', 'beagle', 'MEDIUM', 9, 15, 'TYPICAL'),
    ('vizsla', '비즐라', 'vizsla', 'LARGE', 8, 30, 'HIGHER'),
    ('bichon-frise', '비숑 프리제', 'bichon frise|bichon|비숑프리제|비숑', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('briard', '브리아드', 'briard', 'LARGE', 8, 41, 'TYPICAL'),
    ('brittany', '브리타니', 'brittany|브리타니스패니얼', 'MEDIUM', 9, 20, 'HIGHER'),
    ('brussels-griffon', '브뤼셀 그리펀', 'brussels griffon|브뤼셀그리펀|브뤼셀그리폰', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('bloodhound', '블러드하운드', 'bloodhound', 'LARGE', 8, 50, 'TYPICAL'),
    ('black-russian-terrier', '블랙 러시안 테리어', 'black russian terrier|블랙러시안테리어', 'GIANT', 7, 60, 'TYPICAL'),
    ('bull-terrier', '불 테리어', 'bull terrier|불테리어', 'MEDIUM', 9, 32, 'TYPICAL'),
    ('bullmastiff', '불마스티프', 'bullmastiff', 'GIANT', 7, 59, 'TYPICAL'),
    ('sapsali', '삽살개', 'sapsali|sapsaree|삽살이|삽살개', 'MEDIUM', 9, 30, 'TYPICAL'),
    ('saint-bernard', '세인트 버나드', 'saint bernard|st bernard|세인트버나드', 'GIANT', 7, 90, 'TYPICAL'),
    ('shetland-sheepdog', '셔틀랜드 쉽독', 'shetland sheepdog|sheltie|셰틀랜드쉽독|셸티', 'SMALL', 10, 14, 'TYPICAL'),
    ('shiba-inu', '시바견', 'shiba inu|shiba|시바', 'SMALL', 10, 11, 'TYPICAL'),
    ('siberian-husky', '시베리안 허스키', 'siberian husky|husky|시베리안허스키|허스키', 'LARGE', 8, 28, 'HIGHER'),
    ('shih-tzu', '시추', 'shih tzu|shih-tzu|시츄', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('silky-terrier', '실키 테리어', 'silky terrier|실키테리어', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('samoyed', '사모예드', 'samoyed', 'LARGE', 8, 30, 'TYPICAL'),
    ('saluki', '살루키', 'saluki', 'LARGE', 8, 30, 'TYPICAL'),
    ('lhasa-apso', '라사 압소', 'lhasa apso|라사압소', 'SMALL', 10, 9, 'TYPICAL'),
    ('labrador-retriever', '래브라도 리트리버', 'labrador retriever|labrador|래브라도리트리버|랩', 'LARGE', 8, 36, 'TYPICAL'),
    ('leonberger', '레온베르거', 'leonberger', 'GIANT', 7, 77, 'TYPICAL'),
    ('rhodesian-ridgeback', '로디지안 리지백', 'rhodesian ridgeback|로디지안리지백', 'LARGE', 8, 39, 'TYPICAL'),
    ('rottweiler', '로트와일러', 'rottweiler|로트바일러', 'LARGE', 8, 60, 'TYPICAL'),
    ('maltese', '말티즈', 'maltese', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('miniature-dachshund', '미니어처 닥스훈트', 'miniature dachshund|미니닥스훈트|미니 닥스훈트', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('miniature-poodle', '미니어처 푸들', 'miniature poodle|미니어처푸들|미니푸들', 'TOY_SMALL', 11, 8, 'TYPICAL'),
    ('miniature-pinscher', '미니어처 핀셔', 'miniature pinscher|min pin|미니핀', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('miniature-schnauzer', '미니어처 슈나우저', 'miniature schnauzer|미니어처슈나우저|미니슈나우저', 'SMALL', 10, 9, 'TYPICAL'),
    ('korean-jindo', '진돗개', 'korean jindo|jindo|진도개|진돗개', 'MEDIUM', 9, 23, 'HIGHER'),
    ('japanese-chin', '재패니즈 친', 'japanese chin|재패니즈친', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('jack-russell-terrier', '잭 러셀 테리어', 'jack russell terrier|jack russell|잭러셀테리어', 'SMALL', 10, 8, 'HIGHER'),
    ('jeju-dog', '제주개', 'jeju dog|jeju native dog|제주견|제주개', 'MEDIUM', 9, 20, 'TYPICAL'),
    ('dogue-de-bordeaux', '도그 드 보르도', 'dogue de bordeaux|french mastiff|프렌치마스티프', 'LARGE', 8, 65, 'TYPICAL'),
    ('doberman', '도베르만', 'doberman pinscher|doberman|도베르만핀셔', 'LARGE', 8, 45, 'TYPICAL'),
    ('dachshund', '닥스훈트', 'dachshund|standard dachshund|닥스', 'SMALL', 10, 14, 'TYPICAL'),
    ('dalmatian', '달마시안', 'dalmatian', 'MEDIUM', 9, 32, 'HIGHER'),
    ('donggyeongi', '동경이', 'donggyeongi|donggyeong|동경견|경주개|동경이', 'MEDIUM', 9, 20, 'TYPICAL'),
    ('gordon-setter', '고든 세터', 'gordon setter|고든세터', 'LARGE', 8, 36, 'HIGHER'),
    ('golden-retriever', '골든 리트리버', 'golden retriever|골든리트리버|골든', 'LARGE', 8, 34, 'TYPICAL'),
    ('greyhound', '그레이하운드', 'greyhound', 'LARGE', 8, 40, 'TYPICAL'),
    ('great-dane', '그레이트 데인', 'great dane|그레이트데인|저먼독', 'GIANT', 7, 90, 'TYPICAL'),
    ('great-pyrenees', '그레이트 피레니즈', 'great pyrenees|pyrenean mountain dog|피레니안마운틴독|그레이트피레니즈', 'GIANT', 7, 55, 'TYPICAL'),
    ('keeshond', '키스혼드', 'keeshond|키스혼', 'MEDIUM', 9, 18, 'TYPICAL'),
    ('kangal', '캉갈', 'kangal|캉갈셰퍼드', 'GIANT', 7, 66, 'TYPICAL'),
    ('cavalier-king-charles-spaniel', '카발리에 킹 찰스 스패니얼', 'cavalier king charles spaniel|cavalier|카발리에킹찰스스패니얼|캐벌리어킹찰스스패니얼', 'SMALL', 10, 10, 'TYPICAL'),
    ('cane-corso', '케인 코르소', 'cane corso|캉코르소|케인코르소', 'LARGE', 8, 50, 'TYPICAL'),
    ('cairn-terrier', '케언 테리어', 'cairn terrier|케언테리어', 'SMALL', 10, 8, 'TYPICAL'),
    ('collie', '콜리', 'rough collie|smooth collie|collie|러프콜리|스무스콜리', 'LARGE', 8, 34, 'TYPICAL'),
    ('coton-de-tulear', '코통 드 툴레아', 'coton de tulear|코통드툴레아', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('cocker-spaniel', '코커 스패니얼', 'cocker spaniel|코커스패니얼', 'MEDIUM', 9, 14, 'TYPICAL'),
    ('caucasian-shepherd', '코카시안 셰퍼드', 'caucasian shepherd|caucasian ovcharka|코카시안셰퍼드', 'GIANT', 7, 90, 'TYPICAL'),
    ('finnish-spitz', '핀란드 스피츠', 'finnish spitz|핀란드스피츠', 'MEDIUM', 9, 16, 'TYPICAL'),
    ('papillon', '파피용', 'papillon', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('pekingese', '페키니즈', 'pekingese', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('pembroke-welsh-corgi', '웰시 코기 펨브로크', 'pembroke welsh corgi|welsh corgi pembroke|웰시코기|펨브로크', 'SMALL', 10, 14, 'TYPICAL'),
    ('pomeranian', '포메라니안', 'pomeranian|pom|포메|포메라니언', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('pug', '퍼그', 'pug', 'TOY_SMALL', 11, 10, 'TYPICAL'),
    ('pungsan-dog', '풍산개', 'pungsan dog|poongsan|풍산개', 'LARGE', 8, 35, 'TYPICAL'),
    ('french-bulldog', '프렌치 불도그', 'french bulldog|frenchie|프렌치불독|프렌치불도그', 'SMALL', 10, 14, 'TYPICAL'),
    ('tibetan-terrier', '티베탄 테리어', 'tibetan terrier|티베탄테리어', 'SMALL', 10, 14, 'TYPICAL'),
    ('tibetan-mastiff', '티베탄 마스티프', 'tibetan mastiff|티베탄마스티프', 'GIANT', 7, 68, 'TYPICAL'),
    ('toy-poodle', '토이 푸들', 'toy poodle|토이푸들', 'TOY_SMALL', 11, 5, 'TYPICAL'),
    ('toy-fox-terrier', '토이 폭스 테리어', 'toy fox terrier|토이폭스테리어', 'TOY_SMALL', 11, 4, 'TYPICAL'),
    ('havanese', '하바니즈', 'havanese', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('afghan-hound', '아프간 하운드', 'afghan hound|아프간하운드', 'LARGE', 8, 34, 'TYPICAL'),
    ('american-eskimo-toy', '아메리칸 에스키모 독 (토이)', 'american eskimo dog toy|아메리칸에스키모독', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('american-eskimo-standard', '아메리칸 에스키모 독', 'american eskimo dog|아메리칸에스키모', 'SMALL', 10, 16, 'TYPICAL'),
    ('american-cocker-spaniel', '아메리칸 코커 스패니얼', 'american cocker spaniel|아메리칸코커스패니얼', 'MEDIUM', 9, 14, 'TYPICAL'),
    ('american-staffordshire-terrier', '아메리칸 스태퍼드셔 테리어', 'american staffordshire terrier|amstaff|아메리칸스태퍼드셔테리어', 'MEDIUM', 9, 32, 'HIGHER'),
    ('anatolian-shepherd', '아나톨리안 셰퍼드', 'anatolian shepherd|아나톨리안셰퍼드', 'GIANT', 7, 68, 'TYPICAL'),
    ('affenpinscher', '아펜핀셔', 'affenpinscher', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('akita', '아키타', 'akita|akita inu|아키타견', 'LARGE', 8, 59, 'TYPICAL'),
    ('australian-shepherd', '오스트레일리안 셰퍼드', 'australian shepherd|aussie|오스트레일리안셰퍼드|오시', 'MEDIUM', 9, 29, 'HIGHER'),
    ('australian-cattle-dog', '오스트레일리안 캐틀 독', 'australian cattle dog|blue heeler|오스트레일리안캐틀독', 'MEDIUM', 9, 23, 'HIGHER'),
    ('old-english-sheepdog', '올드 잉글리시 쉽독', 'old english sheepdog|bobtail|밥테일|올드잉글리시쉽독', 'LARGE', 8, 45, 'TYPICAL'),
    ('irish-setter', '아이리시 세터', 'irish setter|아이리시세터', 'LARGE', 8, 32, 'HIGHER'),
    ('irish-wolfhound', '아이리시 울프하운드', 'irish wolfhound|아이리시울프하운드', 'GIANT', 7, 55, 'TYPICAL'),
    ('alaskan-malamute', '알래스칸 말라뮤트', 'alaskan malamute|말라뮤트|알래스칸말라뮤트', 'LARGE', 8, 43, 'TYPICAL'),
    ('airedale-terrier', '에어데일 테리어', 'airedale terrier|에어데일테리어', 'LARGE', 8, 28, 'HIGHER'),
    ('english-cocker-spaniel', '잉글리시 코커 스패니얼', 'english cocker spaniel|잉글리시코커스패니얼', 'MEDIUM', 9, 16, 'TYPICAL'),
    ('english-springer-spaniel', '잉글리시 스프링어 스패니얼', 'english springer spaniel|잉글리시스프링어스패니얼', 'MEDIUM', 9, 23, 'HIGHER'),
    ('english-mastiff', '잉글리시 마스티프', 'english mastiff|mastiff|마스티프', 'GIANT', 7, 100, 'TYPICAL'),
    ('english-bulldog', '잉글리시 불도그', 'english bulldog|bulldog|잉글리시불독|불도그', 'MEDIUM', 9, 25, 'TYPICAL'),
    ('english-toy-spaniel', '잉글리시 토이 스패니얼', 'english toy spaniel|잉글리시토이스패니얼', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('chihuahua', '치와와', 'chihuahua', 'TOY_SMALL', 11, 3, 'TYPICAL'),
    ('chesapeake-bay-retriever', '체서피크 베이 리트리버', 'chesapeake bay retriever|체서피크베이리트리버', 'LARGE', 8, 36, 'TYPICAL'),
    ('chinese-crested', '차이니즈 크레스티드', 'chinese crested|차이니즈크레스티드', 'TOY_SMALL', 11, 6, 'TYPICAL'),
    ('chow-chow', '차우차우', 'chow chow', 'MEDIUM', 9, 32, 'TYPICAL'),
    ('standard-poodle', '스탠더드 푸들', 'standard poodle|스탠다드푸들|스탠더드푸들', 'MEDIUM', 9, 32, 'HIGHER'),
    ('standard-schnauzer', '스탠더드 슈나우저', 'standard schnauzer|스탠다드슈나우저', 'MEDIUM', 9, 23, 'TYPICAL'),
    ('scottish-terrier', '스코티시 테리어', 'scottish terrier|scottie|스코티시테리어', 'SMALL', 10, 11, 'TYPICAL'),
    ('scottish-deerhound', '스코티시 디어하운드', 'scottish deerhound|스코티시디어하운드', 'GIANT', 7, 50, 'TYPICAL'),
    ('staffordshire-bull-terrier', '스태퍼드셔 불 테리어', 'staffordshire bull terrier|staffy|스태퍼드셔불테리어', 'MEDIUM', 9, 17, 'TYPICAL'),
    ('schipperke', '스키퍼키', 'schipperke', 'SMALL', 10, 9, 'TYPICAL'),
    ('soft-coated-wheaten-terrier', '소프트 코티드 휘튼 테리어', 'soft coated wheaten terrier|휘튼테리어', 'MEDIUM', 9, 21, 'TYPICAL'),
    ('shar-pei', '샤페이', 'shar pei|chinese shar pei', 'MEDIUM', 9, 27, 'TYPICAL'),
    ('newfoundland', '뉴펀들랜드', 'newfoundland|뉴펀들랜드독', 'GIANT', 7, 68, 'TYPICAL'),
    ('norwegian-buhund', '노르웨이언 부훈트', 'norwegian buhund|노르웨이언부훈트', 'MEDIUM', 9, 18, 'TYPICAL'),
    ('german-shepherd', '저먼 셰퍼드', 'german shepherd|german shepherd dog|저먼셰퍼드|독일셰퍼드', 'LARGE', 8, 40, 'TYPICAL'),
    ('german-shorthaired-pointer', '저먼 쇼트헤어드 포인터', 'german shorthaired pointer|저먼쇼트헤어드포인터', 'LARGE', 8, 34, 'HIGHER'),
    ('german-wirehaired-pointer', '저먼 와이어헤어드 포인터', 'german wirehaired pointer|저먼와이어헤어드포인터', 'LARGE', 8, 34, 'HIGHER'),
    ('italian-greyhound', '이탈리안 그레이하운드', 'italian greyhound|이탈리안그레이하운드|아이쥐', 'TOY_SMALL', 11, 7, 'TYPICAL'),
    ('welsh-springer-spaniel', '웰시 스프링어 스패니얼', 'welsh springer spaniel|웰시스프링어스패니얼', 'MEDIUM', 9, 25, 'TYPICAL'),
    ('cardigan-welsh-corgi', '웰시 코기 카디건', 'cardigan welsh corgi|welsh corgi cardigan|카디건웰시코기', 'SMALL', 10, 17, 'TYPICAL'),
    ('west-highland-white-terrier', '웨스트 하이랜드 화이트 테리어', 'west highland white terrier|westie|웨스트하이랜드화이트테리어|웨스티', 'SMALL', 10, 10, 'TYPICAL'),
    ('whippet', '휘핏', 'whippet', 'MEDIUM', 9, 18, 'HIGHER'),
    ('fox-terrier', '폭스 테리어', 'fox terrier|wire fox terrier|폭스테리어', 'SMALL', 10, 9, 'HIGHER'),
    ('yorkshire-terrier', '요크셔 테리어', 'yorkshire terrier|yorkie|요키', 'TOY_SMALL', 11, 4, 'TYPICAL')
ON CONFLICT (breed_code) DO NOTHING;
