package com.saju.app.reading;

import com.saju.app.common.ApiException;
import com.saju.app.order.AiStatus;
import com.saju.app.order.OrderStatus;
import com.saju.app.order.SajuOrder;
import com.saju.app.order.SajuOrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@RestController
@RequestMapping("/api/orders")
public class ReadingController {

    private final SajuOrderRepository repository;
    private final AiReadingService aiReadingService;

    public ReadingController(SajuOrderRepository repository, AiReadingService aiReadingService) {
        this.repository = repository;
        this.aiReadingService = aiReadingService;
    }

    /** 결제 완료(PAID)된 주문에만 2027 신년운세 전체 풀이를 내려준다 */
    @GetMapping("/{orderId}/reading")
    public NewYearReading.Result reading(@PathVariable String orderId) {
        SajuOrder order = repository.findById(orderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "주문을 찾을 수 없어요."));
        if (order.getStatus() != OrderStatus.PAID) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_PAID", "결제가 확인된 주문만 풀이를 볼 수 있어요.");
        }
        return NewYearReading.of(birthDateOf(order));
    }

    public record AiReadingResponse(String status, String text) { }

    /** AI 풀이 상태와 (완성됐으면) 글. UNAVAILABLE = 사주 정보 없이 만든 예전 주문 */
    @GetMapping("/{orderId}/ai-reading")
    public AiReadingResponse aiReading(@PathVariable String orderId) {
        SajuOrder order = paidOrder(orderId);
        if (order.getChart() == null) return new AiReadingResponse("UNAVAILABLE", null);
        AiStatus s = order.getAiStatus();
        boolean canRetry = s == AiStatus.FAILED && order.getAiAttempts() < AiReadingService.MAX_ATTEMPTS;
        return new AiReadingResponse(s == AiStatus.FAILED && !canRetry ? "GAVE_UP" : s.name(),
                s == AiStatus.DONE ? order.getAiReading() : null);
    }

    /** AI 풀이 만들기 시작 (이미 만드는 중이거나 끝났으면 그대로). 실패 후 다시 시도할 때도 쓴다 */
    @PostMapping("/{orderId}/ai-reading")
    public AiReadingResponse startAiReading(@PathVariable String orderId) {
        SajuOrder order = paidOrder(orderId);
        if (order.getChart() != null) aiReadingService.startIfNeeded(order);
        return aiReading(orderId);
    }

    private SajuOrder paidOrder(String orderId) {
        SajuOrder order = repository.findById(orderId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "ORDER_NOT_FOUND", "주문을 찾을 수 없어요."));
        if (order.getStatus() != OrderStatus.PAID) {
            throw new ApiException(HttpStatus.FORBIDDEN, "NOT_PAID", "결제가 확인된 주문만 풀이를 볼 수 있어요.");
        }
        return order;
    }

    /** birthInfo 앞부분의 "YYYY-MM-DD"를 양력 생년월일로 읽는다 (예: "1990-05-15 14:30") */
    private static LocalDate birthDateOf(SajuOrder order) {
        String info = order.getBirthInfo();
        try {
            if (info == null || info.length() < 10) throw new DateTimeParseException("too short", String.valueOf(info), 0);
            return LocalDate.parse(info.substring(0, 10));
        } catch (DateTimeParseException e) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "BAD_BIRTH_INFO", "주문에 저장된 생년월일을 읽을 수 없어요.");
        }
    }
}
