package com.saju.app.order;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public interface SajuOrderRepository extends JpaRepository<SajuOrder, String> {

    /**
     * AI 풀이를 시작할 권리를 한 번에 하나만 가져간다 (동시에 두 번 요청해도 AI 호출은 한 번).
     * 결제 완료 + 시도 횟수 미만 + (처음이거나, 실패했거나, 만드는 중인데 너무 오래된 경우)에만 1을 돌려준다.
     */
    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("""
            update SajuOrder o
               set o.aiStatus = :generating, o.aiStartedAt = :now, o.aiAttempts = coalesce(o.aiAttempts, 0) + 1
             where o.orderId = :orderId
               and o.status = :paid
               and o.chart is not null
               and coalesce(o.aiAttempts, 0) < :maxAttempts
               and (o.aiStatus is null or o.aiStatus in (:none, :failed)
                    or (o.aiStatus = :generating and o.aiStartedAt < :staleBefore))
            """)
    int claimAi(@Param("orderId") String orderId, @Param("now") LocalDateTime now,
                @Param("staleBefore") LocalDateTime staleBefore, @Param("maxAttempts") int maxAttempts,
                @Param("paid") OrderStatus paid, @Param("generating") AiStatus generating,
                @Param("none") AiStatus none, @Param("failed") AiStatus failed);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update SajuOrder o set o.aiStatus = :status, o.aiReading = :text where o.orderId = :orderId")
    int finishAi(@Param("orderId") String orderId, @Param("status") AiStatus status, @Param("text") String text);
}
