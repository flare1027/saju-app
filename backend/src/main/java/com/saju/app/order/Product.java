package com.saju.app.order;

/**
 * 판매 상품 목록. 가격은 반드시 서버에서만 정한다.
 * (프론트에서 보낸 금액을 믿으면 개발자도구로 1원 결제가 가능해진다.)
 */
public enum Product {
    NEWYEAR_2027("2027 신년운세 전체 풀이", 2900);

    private final String displayName;
    private final long price;

    Product(String displayName, long price) {
        this.displayName = displayName;
        this.price = price;
    }

    public String getDisplayName() { return displayName; }
    public long getPrice() { return price; }
}
