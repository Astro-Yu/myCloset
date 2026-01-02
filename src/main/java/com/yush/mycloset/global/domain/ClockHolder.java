package com.yush.mycloset.global.domain;

import java.time.LocalDateTime;

public interface ClockHolder {
    long getMillis();

    LocalDateTime now();
}
