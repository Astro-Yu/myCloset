package com.yush.mycloset.item.domain;

public enum Category {
    TOP,
    BOTTOM,
    SHOES,
    ACCESSORY;
    
    public static Category from(String type) {
        if (type == null || type.isBlank()) {
            return null; // 혹은 디폴트 값
        }

        try {
            return Category.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException("지원하지 않는 카테고리입니다: " + type);
        }
    }
}
