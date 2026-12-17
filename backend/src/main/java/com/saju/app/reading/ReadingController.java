package com.saju.app.reading;

import com.saju.app.common.ApiException;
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

    public ReadingController(SajuOrderRepository repository) {
        this.repository = repository;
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
