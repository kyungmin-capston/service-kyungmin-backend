package com.kyungmin.backend.service_kyungmin_backend.domain.ai.service;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class DogBreedReference {

    private static final Map<String, BreedProfile> BREEDS = buildBreeds();

    private DogBreedReference() {
    }

    static Assessment assess(String breedName, Integer weightKg, Integer ageYears) {
        BreedProfile profile = find(breedName);
        if (profile == null) {
            return null;
        }

        String seniorStatus = ageYears == null ? "AGE_UNKNOWN"
                : ageYears >= seniorAgeYears(profile.sizeGroup()) ? "SENIOR" : "NOT_SENIOR";
        String weightStatus = weightKg == null || weightKg <= 0 ? "WEIGHT_UNKNOWN"
                : weightKg > profile.referenceMaxWeightKg() ? "ABOVE_REFERENCE_MAX" : "NOT_ABOVE_REFERENCE_MAX";
        return new Assessment(profile.canonicalName(), profile.sizeGroup(), seniorAgeYears(profile.sizeGroup()),
                seniorStatus, profile.referenceMaxWeightKg(), weightStatus);
    }

    private static BreedProfile find(String breedName) {
        if (breedName == null || breedName.isBlank()) {
            return null;
        }
        return BREEDS.get(normalize(breedName));
    }

    private static Map<String, BreedProfile> buildBreeds() {
        Map<String, BreedProfile> breeds = new HashMap<>();
        add(breeds, "치와와", "TOY_SMALL", 3, "chihuahua");
        add(breeds, "요크셔 테리어", "TOY_SMALL", 4, "yorkshire terrier", "yorkie", "요키");
        add(breeds, "포메라니안", "TOY_SMALL", 4, "pomeranian", "pom", "포메", "포메라니언");
        add(breeds, "말티즈", "TOY_SMALL", 4, "maltese");
        add(breeds, "토이 푸들", "TOY_SMALL", 5, "toy poodle", "토이푸들");
        add(breeds, "미니어처 푸들", "TOY_SMALL", 8, "miniature poodle", "미니어처푸들", "미니푸들");
        add(breeds, "비숑 프리제", "TOY_SMALL", 8, "bichon frise", "bichon", "비숑프리제", "비숑");
        add(breeds, "파피용", "TOY_SMALL", 5, "papillon");
        add(breeds, "페키니즈", "TOY_SMALL", 6, "pekingese");
        add(breeds, "퍼그", "TOY_SMALL", 10, "pug");
        add(breeds, "시추", "TOY_SMALL", 8, "shih tzu", "shih-tzu", "시츄");
        add(breeds, "재패니즈 친", "TOY_SMALL", 5, "japanese chin", "재패니즈친");
        add(breeds, "이탈리안 그레이하운드", "TOY_SMALL", 7, "italian greyhound", "이탈리안그레이하운드", "아이쥐");
        add(breeds, "미니어처 핀셔", "TOY_SMALL", 6, "miniature pinscher", "min pin", "미니핀");
        add(breeds, "브뤼셀 그리펀", "TOY_SMALL", 6, "brussels griffon", "brussels griffon", "브뤼셀그리펀", "브뤼셀그리폰");
        add(breeds, "아펜핀셔", "TOY_SMALL", 6, "affenpinscher");
        add(breeds, "차이니즈 크레스티드", "TOY_SMALL", 6, "chinese crested", "차이니즈크레스티드");
        add(breeds, "하바니즈", "TOY_SMALL", 7, "havanese");
        add(breeds, "코통 드 툴레아", "TOY_SMALL", 7, "coton de tulear", "코통드툴레아");
        add(breeds, "실키 테리어", "TOY_SMALL", 5, "silky terrier", "실키테리어");
        add(breeds, "토이 폭스 테리어", "TOY_SMALL", 4, "toy fox terrier", "토이폭스테리어");
        add(breeds, "아메리칸 에스키모 독", "TOY_SMALL", 6, "american eskimo dog toy", "아메리칸에스키모독");
        add(breeds, "잉글리시 토이 스패니얼", "TOY_SMALL", 7, "english toy spaniel", "잉글리시토이스패니얼");
        add(breeds, "미니어처 닥스훈트", "TOY_SMALL", 6, "miniature dachshund", "미니닥스훈트", "미니 닥스훈트");

        add(breeds, "닥스훈트", "SMALL", 14, "dachshund", "standard dachshund", "닥스");
        add(breeds, "잭 러셀 테리어", "SMALL", 8, "jack russell terrier", "jack russell", "잭러셀테리어");
        add(breeds, "웨스트 하이랜드 화이트 테리어", "SMALL", 10, "west highland white terrier", "westie", "웨스트하이랜드화이트테리어", "웨스티");
        add(breeds, "케언 테리어", "SMALL", 8, "cairn terrier", "케언테리어");
        add(breeds, "스코티시 테리어", "SMALL", 11, "scottish terrier", "scottie", "스코티시테리어");
        add(breeds, "보더 테리어", "SMALL", 7, "border terrier", "보더테리어");
        add(breeds, "미니어처 슈나우저", "SMALL", 9, "miniature schnauzer", "미니어처슈나우저", "미니슈나우저");
        add(breeds, "라사 압소", "SMALL", 9, "lhasa apso", "라사압소");
        add(breeds, "보스턴 테리어", "SMALL", 12, "boston terrier", "보스턴테리어");
        add(breeds, "프렌치 불도그", "SMALL", 14, "french bulldog", "frenchie", "프렌치불독", "프렌치불도그");
        add(breeds, "웰시 코기 펨브로크", "SMALL", 14, "pembroke welsh corgi", "welsh corgi pembroke", "웰시코기", "펨브로크");
        add(breeds, "웰시 코기 카디건", "SMALL", 17, "cardigan welsh corgi", "welsh corgi cardigan", "카디건웰시코기");
        add(breeds, "시바견", "SMALL", 11, "shiba inu", "shiba", "시바");
        add(breeds, "바센지", "SMALL", 11, "basenji");
        add(breeds, "카발리에 킹 찰스 스패니얼", "SMALL", 10, "cavalier king charles spaniel", "cavalier", "카발리에킹찰스스패니얼", "캐벌리어킹찰스스패니얼");
        add(breeds, "셔틀랜드 쉽독", "SMALL", 14, "shetland sheepdog", "sheltie", "셰틀랜드쉽독", "셸티");
        add(breeds, "티베탄 테리어", "SMALL", 14, "tibetan terrier", "티베탄테리어");
        add(breeds, "스키퍼키", "SMALL", 9, "schipperke");
        add(breeds, "베들링턴 테리어", "SMALL", 11, "bedlington terrier", "베들링턴테리어");
        add(breeds, "폭스 테리어", "SMALL", 9, "fox terrier", "wire fox terrier", "폭스테리어");
        add(breeds, "아메리칸 에스키모 독", "SMALL", 16, "american eskimo dog", "아메리칸에스키모");

        add(breeds, "비글", "MEDIUM", 15, "beagle");
        add(breeds, "바셋 하운드", "MEDIUM", 29, "basset hound", "바셋하운드");
        add(breeds, "코커 스패니얼", "MEDIUM", 14, "cocker spaniel", "코커스패니얼");
        add(breeds, "잉글리시 코커 스패니얼", "MEDIUM", 16, "english cocker spaniel", "잉글리시코커스패니얼");
        add(breeds, "아메리칸 코커 스패니얼", "MEDIUM", 14, "american cocker spaniel", "아메리칸코커스패니얼");
        add(breeds, "휘핏", "MEDIUM", 18, "whippet");
        add(breeds, "스태퍼드셔 불 테리어", "MEDIUM", 17, "staffordshire bull terrier", "staffy", "스태퍼드셔불테리어");
        add(breeds, "보더 콜리", "MEDIUM", 23, "border collie", "보더콜리");
        add(breeds, "오스트레일리안 셰퍼드", "MEDIUM", 29, "australian shepherd", "aussie", "오스트레일리안셰퍼드", "오시");
        add(breeds, "오스트레일리안 캐틀 독", "MEDIUM", 23, "australian cattle dog", "blue heeler", "오스트레일리안캐틀독");
        add(breeds, "브리타니", "MEDIUM", 20, "brittany", "브리타니스패니얼");
        add(breeds, "불 테리어", "MEDIUM", 32, "bull terrier", "불테리어");
        add(breeds, "차우차우", "MEDIUM", 32, "chow chow");
        add(breeds, "달마시안", "MEDIUM", 32, "dalmatian");
        add(breeds, "잉글리시 스프링어 스패니얼", "MEDIUM", 23, "english springer spaniel", "잉글리시스프링어스패니얼");
        add(breeds, "스탠더드 푸들", "MEDIUM", 32, "standard poodle", "스탠다드푸들", "스탠더드푸들");
        add(breeds, "샤페이", "MEDIUM", 27, "shar pei", "chinese shar pei");
        add(breeds, "스탠더드 슈나우저", "MEDIUM", 23, "standard schnauzer", "스탠다드슈나우저");
        add(breeds, "웰시 스프링어 스패니얼", "MEDIUM", 25, "welsh springer spaniel", "웰시스프링어스패니얼");
        add(breeds, "핀란드 스피츠", "MEDIUM", 16, "finnish spitz", "핀란드스피츠");
        add(breeds, "키스혼드", "MEDIUM", 18, "keeshond", "키스혼");
        add(breeds, "노르웨이언 부훈트", "MEDIUM", 18, "norwegian buhund", "노르웨이언부훈트");
        add(breeds, "아메리칸 스태퍼드셔 테리어", "MEDIUM", 32, "american staffordshire terrier", "amstaff", "아메리칸스태퍼드셔테리어");
        add(breeds, "잉글리시 불도그", "MEDIUM", 25, "english bulldog", "bulldog", "잉글리시불독", "불도그");
        add(breeds, "소프트 코티드 휘튼 테리어", "MEDIUM", 21, "soft coated wheaten terrier", "휘튼테리어");

        add(breeds, "래브라도 리트리버", "LARGE", 36, "labrador retriever", "labrador", "래브라도리트리버", "랩");
        add(breeds, "골든 리트리버", "LARGE", 34, "golden retriever", "골든리트리버", "골든");
        add(breeds, "저먼 셰퍼드", "LARGE", 40, "german shepherd", "german shepherd dog", "저먼셰퍼드", "독일셰퍼드");
        add(breeds, "시베리안 허스키", "LARGE", 28, "siberian husky", "husky", "시베리안허스키", "허스키");
        add(breeds, "알래스칸 말라뮤트", "LARGE", 43, "alaskan malamute", "말라뮤트", "알래스칸말라뮤트");
        add(breeds, "아키타", "LARGE", 59, "akita", "akita inu", "아키타견");
        add(breeds, "도베르만", "LARGE", 45, "doberman pinscher", "doberman", "도베르만핀셔");
        add(breeds, "로트와일러", "LARGE", 60, "rottweiler", "로트바일러");
        add(breeds, "복서", "LARGE", 36, "boxer");
        add(breeds, "버니즈 마운틴 독", "LARGE", 52, "bernese mountain dog", "bernese", "버니즈마운틴독");
        add(breeds, "콜리", "LARGE", 34, "rough collie", "smooth collie", "collie", "러프콜리", "스무스콜리");
        add(breeds, "저먼 쇼트헤어드 포인터", "LARGE", 34, "german shorthaired pointer", "저먼쇼트헤어드포인터");
        add(breeds, "저먼 와이어헤어드 포인터", "LARGE", 34, "german wirehaired pointer", "저먼와이어헤어드포인터");
        add(breeds, "바이마라너", "LARGE", 40, "weimaraner");
        add(breeds, "비즐라", "LARGE", 30, "vizsla");
        add(breeds, "아이리시 세터", "LARGE", 32, "irish setter", "아이리시세터");
        add(breeds, "고든 세터", "LARGE", 36, "gordon setter", "고든세터");
        add(breeds, "에어데일 테리어", "LARGE", 28, "airedale terrier", "에어데일테리어");
        add(breeds, "아프간 하운드", "LARGE", 34, "afghan hound", "아프간하운드");
        add(breeds, "보르조이", "LARGE", 48, "borzoi", "러시안울프하운드");
        add(breeds, "그레이하운드", "LARGE", 40, "greyhound");
        add(breeds, "살루키", "LARGE", 30, "saluki");
        add(breeds, "로디지안 리지백", "LARGE", 39, "rhodesian ridgeback", "로디지안리지백");
        add(breeds, "블러드하운드", "LARGE", 50, "bloodhound");
        add(breeds, "체서피크 베이 리트리버", "LARGE", 36, "chesapeake bay retriever", "체서피크베이리트리버");
        add(breeds, "올드 잉글리시 쉽독", "LARGE", 45, "old english sheepdog", "bobtail", "밥테일", "올드잉글리시쉽독");
        add(breeds, "브리아드", "LARGE", 41, "briard");
        add(breeds, "벨지안 말리노이즈", "LARGE", 36, "belgian malinois", "말리노이즈", "벨지안말리노이즈");
        add(breeds, "사모예드", "LARGE", 30, "samoyed");
        add(breeds, "케인 코르소", "LARGE", 50, "cane corso", "캉코르소", "케인코르소");
        add(breeds, "도그 드 보르도", "LARGE", 65, "dogue de bordeaux", "french mastiff", "프렌치마스티프");
        add(breeds, "보어보엘", "LARGE", 90, "boerboel", "불렌바이서");

        add(breeds, "그레이트 데인", "GIANT", 90, "great dane", "그레이트데인", "저먼독");
        add(breeds, "잉글리시 마스티프", "GIANT", 100, "english mastiff", "mastiff", "마스티프");
        add(breeds, "불마스티프", "GIANT", 59, "bullmastiff");
        add(breeds, "세인트 버나드", "GIANT", 90, "saint bernard", "st bernard", "세인트버나드");
        add(breeds, "뉴펀들랜드", "GIANT", 68, "newfoundland", "뉴펀들랜드독");
        add(breeds, "아이리시 울프하운드", "GIANT", 55, "irish wolfhound", "아이리시울프하운드");
        add(breeds, "레온베르거", "GIANT", 77, "leonberger");
        add(breeds, "그레이트 피레니즈", "GIANT", 55, "great pyrenees", "pyrenean mountain dog", "피레니안마운틴독", "그레이트피레니즈");
        add(breeds, "티베탄 마스티프", "GIANT", 68, "tibetan mastiff", "티베탄마스티프");
        add(breeds, "아나톨리안 셰퍼드", "GIANT", 68, "anatolian shepherd", "아나톨리안셰퍼드");
        add(breeds, "코카시안 셰퍼드", "GIANT", 90, "caucasian shepherd", "caucasian ovcharka", "코카시안셰퍼드");
        add(breeds, "캉갈", "GIANT", 66, "kangal", "캉갈셰퍼드");
        add(breeds, "블랙 러시안 테리어", "GIANT", 60, "black russian terrier", "블랙러시안테리어");
        add(breeds, "스코티시 디어하운드", "GIANT", 50, "scottish deerhound", "스코티시디어하운드");
        return Map.copyOf(breeds);
    }

    private static void add(Map<String, BreedProfile> breeds, String canonicalName, String sizeGroup,
            int referenceMaxWeightKg, String... names) {
        BreedProfile profile = new BreedProfile(canonicalName, sizeGroup, referenceMaxWeightKg);
        breeds.put(normalize(canonicalName), profile);
        for (String name : names) {
            breeds.put(normalize(name), profile);
        }
    }

    private static int seniorAgeYears(String sizeGroup) {
        return switch (sizeGroup) {
            case "TOY_SMALL" -> 11;
            case "SMALL" -> 10;
            case "MEDIUM" -> 9;
            case "LARGE" -> 8;
            case "GIANT" -> 7;
            default -> 0;
        };
    }

    private static String normalize(String breedName) {
        return breedName.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{N}]", "");
    }

    record Assessment(String canonicalBreed, String sizeGroup, int seniorAgeThresholdYears, String seniorStatus,
            int referenceMaxWeightKg, String weightReferenceStatus) {
    }

    private record BreedProfile(String canonicalName, String sizeGroup, int referenceMaxWeightKg) {
    }
}