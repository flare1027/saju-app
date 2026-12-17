package com.saju.app.payment;

import com.saju.app.common.ApiException;
import com.saju.app.order.OrderStatus;
import com.saju.app.order.SajuOrder;
import com.saju.app.order.SajuOrderRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final SajuOrderRepository repository;
    private final TossPaymentsClient toss;

    public PaymentController(SajuOrderRepository repository, TossPaymentsClient toss) {
        this.repository = repository;
        this.toss = toss;
    }

    public record ConfirmRequest(@NotBlank String paymentKey, @NotBlank String orderId, @NotNull Long amount) { }
    public record ConfirmResponse(String orderId, OrderStatus status, String method, String receiptUrl) { }

    /**
     * successUrl로 돌아온 프론트가 paymentKey·orderId·amount를 넘기면
     * 1) 주문 금액과 일치하는지 검증하고  2) 토스 승인 API를 호출한 뒤  3) 주문을 PAID로 바꾼다.
     */
    @PostMapping("/confirm")
    @Transactional
    public ConfirmResponse confirm(@Valid @RequestBody ConfirmRequest req) {
        SajuOrder order = repository.findById(req.orderId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "주문을 찾을 수 없어요."));

        if (order.getStatus() == OrderStatus.PAID) {
            // 새로고침 등으로 두 번 호출돼도 같은 결과를 돌려준다
            return new ConfirmResponse(order.getOrderId(), order.getStatus(), null, null);
        }
        if (order.getAmount() != req.amount()) {
            // 금액 위변조 방지: 서버에 저장된 금액과 다르면 승인하지 않는다
            throw new ApiException(HttpStatus.BAD_REQUEST, "AMOUNT_MISMATCH", "결제 금액이 주문 금액과 달라요.");
        }

        try {
            Map<String, Object> payment = toss.confirm(req.paymentKey(), req.orderId(), req.amount());
            order.markPaid(req.paymentKey());
            Object receipt = payment.get("receipt");
            String receiptUrl = receipt instanceof Map<?, ?> r ? String.valueOf(r.get("url")) : null;
            return new ConfirmResponse(order.getOrderId(), order.getStatus(),
                    String.valueOf(payment.get("method")), receiptUrl);
        } catch (ApiException e) {
            order.markFailed();
            throw e;
        }
    }
}
