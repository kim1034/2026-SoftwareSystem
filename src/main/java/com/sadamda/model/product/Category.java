package com.sadamda.model.product;

/**
 * 큰 카테고리 버튼으로 보여주는 상품 분류 (FR-05).
 * 모자·신발·양말·주얼리는 데모 데이터와 옷 입혀보기(UC-09)에 맞춰 추가했다.
 * 가방·스카프는 데모 데이터(370개 판)에 맞춰 추가했다.
 */
public enum Category {
    TOP("상의"), BOTTOM("하의"), DRESS("원피스"), OUTER("아우터"),
    HAT("모자"), SHOES("신발"), SOCKS("양말"), JEWELRY("주얼리"),
    BAG("가방"), SCARF("스카프");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    /** 쇼핑 화면의 카테고리 탭 순서. 양말은 스카프와 함께 [소품] 탭에 묶는다. */
    public static java.util.List<Category> shopTabs() {
        return java.util.List.of(TOP, BOTTOM, DRESS, OUTER, HAT, SHOES, BAG, JEWELRY, SCARF);
    }

    /** 이 상품이 들어가는 쇼핑 탭. 양말 → 소품(스카프 탭). */
    public Category shopTab() {
        return this == SOCKS ? SCARF : this;
    }

    /** 쇼핑 탭에 보이는 이름. 스카프 탭은 양말까지 묶어 "소품". */
    public String shopLabel() {
        return this == SCARF ? "소품" : label;
    }

    /** 화면·데이터의 한글 이름으로 카테고리를 찾는다. 없으면 null. */
    public static Category fromLabel(String label) {
        for (Category category : values()) {
            if (category.label.equals(label)) {
                return category;
            }
        }
        return null;
    }
}
