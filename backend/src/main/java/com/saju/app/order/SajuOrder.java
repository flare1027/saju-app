package com.saju.app.order;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "saju_order")
public class SajuOrder {

    @Id
    @Column(length = 64)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Product product;

    @Column(nullable = false)
    private long amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrderStatus status;

    /** 풀이 대상 생년월일시 (예: "1990-05-15 14:30 F S"). 결제 후 결과 화면을 다시 그릴 때 사용 */
    @Column(length = 100)
    private String birthInfo;

    @Column(length = 200)
    private String paymentKey;

    private LocalDateTime createdAt;
    private LocalDateTime paidAt;

    /** 서버가 검사를 마친 사주 원국 (예: "신미,신축,기유,경오,1"). AI 풀이에 쓴다 */
    @Column(length = 40)
    private String chart;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private AiStatus aiStatus;

    @Lob
    private String aiReading;

    private LocalDateTime aiStartedAt;
    private Integer aiAttempts;

    protected SajuOrder() { }

    public SajuOrder(String orderId, Product product, String birthInfo, String chart) {
        this.orderId = orderId;
        this.product = product;
        this.amount = product.getPrice();
        this.birthInfo = birthInfo;
        this.chart = chart;
        this.aiStatus = AiStatus.NONE;
        this.aiAttempts = 0;
        this.status = OrderStatus.READY;
        this.createdAt = LocalDateTime.now();
    }

    public void markPaid(String paymentKey) {
        this.status = OrderStatus.PAID;
        this.paymentKey = paymentKey;
        this.paidAt = LocalDateTime.now();
    }

    public void markFailed() { this.status = OrderStatus.FAILED; }

    public String getOrderId() { return orderId; }
    public Product getProduct() { return product; }
    public long getAmount() { return amount; }
    public OrderStatus getStatus() { return status; }
    public String getBirthInfo() { return birthInfo; }
    public String getPaymentKey() { return paymentKey; }
    public String getChart() { return chart; }
    public AiStatus getAiStatus() { return aiStatus == null ? AiStatus.NONE : aiStatus; }
    public String getAiReading() { return aiReading; }
    public int getAiAttempts() { return aiAttempts == null ? 0 : aiAttempts; }
}
