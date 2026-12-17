package com.saju.app.order;

import com.saju.app.common.ApiException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final SajuOrderRepository repository;

    public OrderController(SajuOrderRepository repository) {
        this.repository = repository;
    }

    public record CreateOrderRequest(@NotNull Product product, @Size(max = 100) String birthInfo) { }
    public record OrderResponse(String orderId, String orderName, long amount, OrderStatus status, String birthInfo) {
        static OrderResponse of(SajuOrder o) {
            return new OrderResponse(o.getOrderId(), o.getProduct().getDisplayName(), o.getAmount(), o.getStatus(), o.getBirthInfo());
        }
    }

    /** 결제 전에 주문을 먼저 만든다. 금액은 서버의 Product 가격으로 고정. */
    @PostMapping
    public OrderResponse create(@Valid @RequestBody CreateOrderRequest req) {
        // 토스 규칙: orderId는 영문·숫자·-·_·= 로 6~64자 (여기서는 36자 UUID)
        String orderId = UUID.randomUUID().toString();
        SajuOrder order = repository.save(new SajuOrder(orderId, req.product(), req.birthInfo()));
        return OrderResponse.of(order);
    }

    /** 결과 화면에서 결제 완료 여부를 확인할 때 사용 */
    @GetMapping("/{orderId}")
    public OrderResponse get(@PathVariable String orderId) {
        return repository.findById(orderId)
                .map(OrderResponse::of)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "주문을 찾을 수 없어요."));
    }
}
