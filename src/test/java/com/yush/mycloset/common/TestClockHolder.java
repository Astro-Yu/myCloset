package com.yush.mycloset.common;

import com.yush.mycloset.global.domain.ClockHolder;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class TestClockHolder implements ClockHolder {

    private LocalDateTime time;

    public TestClockHolder(LocalDateTime time) {
        this.time = time;
    }

    public void setTime(LocalDateTime time) {
        this.time = time;
    }

    @Override
    public long getMillis() {
        return Timestamp.valueOf(time).getTime();
    }

    @Override
    public LocalDateTime now() {
        return this.time;
    }
}
