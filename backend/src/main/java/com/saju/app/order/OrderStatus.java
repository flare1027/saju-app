package com.saju.app.order;

public enum OrderStatus {
    READY,   // 주문 생성, 결제 전
    PAID,    // 토스 승인 완료
    FAILED   // 승인 실패
}
