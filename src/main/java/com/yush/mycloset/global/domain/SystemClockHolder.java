package com.yush.mycloset.global.domain;

import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

@Component
public class SystemClockHolder implements ClockHolder {
    @Override
    public long getMillis() {
        return System.currentTimeMillis();
    }

    @Override
    public LocalDateTime now() {
        return LocalDateTime.now();
    }
}
