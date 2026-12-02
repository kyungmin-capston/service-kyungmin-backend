package com.kyungmin.backend.service_kyungmin_backend.common.util;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public final class DateTimeConverter {

    /**
     * 서버가 만드는 현재 시각의 기준 시간대.
     * 서버 컨테이너는 UTC지만 앱이 보내는 산책 시각은 한국 시간이므로 서버가 만드는 시각도 한국 시간으로 맞춘다.
     * JVM 기본 시간대를 바꾸면 JDBC 세션 시간대까지 바뀌어 저장 값이 달라질 수 있어, 현재 시각을 만드는 곳만 이 시간대를 쓴다.
     */
    public static final ZoneId SERVICE_ZONE = ZoneId.of("Asia/Seoul");

    private DateTimeConverter() {
    }

    /** 서비스 기준 시간대(한국 시간)의 현재 시각. LocalDateTime.now() 대신 사용한다. */
    public static LocalDateTime now() {
        return LocalDateTime.now(SERVICE_ZONE);
    }

    /** 서비스 기준 시간대(한국 시간)의 오늘 날짜. LocalDate.now() 대신 사용한다. */
    public static LocalDate today() {
        return LocalDate.now(SERVICE_ZONE);
    }

    public static ZoneId defaultZone() {
        return ZoneOffset.UTC;
    }

    public static OffsetDateTime toOffsetDateTime(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atZone(defaultZone()).toOffsetDateTime();
    }

    public static LocalDateTime toLocalDateTime(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) {
            return null;
        }
        return offsetDateTime.atZoneSameInstant(defaultZone()).toLocalDateTime();
    }

    public static Instant toInstant(OffsetDateTime offsetDateTime) {
        if (offsetDateTime == null) {
            return null;
        }
        return offsetDateTime.toInstant();
    }

    public static OffsetDateTime toOffsetDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return instant.atOffset(ZoneOffset.UTC);
    }

    public static Instant toInstant(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return localDateTime.atZone(defaultZone()).toInstant();
    }

    public static LocalDateTime toLocalDateTime(Instant instant) {
        if (instant == null) {
            return null;
        }
        return LocalDateTime.ofInstant(instant, defaultZone());
    }
}

