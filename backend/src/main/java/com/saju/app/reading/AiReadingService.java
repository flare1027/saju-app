package com.saju.app.reading;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.helpers.BetaMessageAccumulator;
import com.anthropic.models.beta.AnthropicBeta;
import com.anthropic.models.beta.messages.BetaCacheControlEphemeral;
import com.anthropic.models.beta.messages.BetaMessage;
import com.anthropic.models.beta.messages.BetaOutputConfig;
import com.anthropic.models.beta.messages.BetaRawMessageStreamEvent;
import com.anthropic.models.beta.messages.BetaStopReason;
import com.anthropic.models.beta.messages.BetaTextBlockParam;
import com.anthropic.models.beta.messages.BetaThinkingConfigAdaptive;
import com.anthropic.models.beta.messages.MessageCreateParams;
import com.saju.app.order.AiStatus;
import com.saju.app.order.OrderStatus;
import com.saju.app.order.SajuOrder;
import com.saju.app.order.SajuOrderRepository;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

/**
 * 결제된 주문의 AI 사주 풀이를 Claude(Opus 5.5)로 만든다.
 * 한 주문에 한 번만 만들고 DB에 저장한다. 실패하면 최대 MAX_ATTEMPTS번까지 다시 시도할 수 있다.
 * API 키는 환경변수 ANTHROPIC_API_KEY에서 읽는다 (코드·파일에 쓰지 않는다).
 */
@Service
public class AiReadingService {

    private static final Logger log = LoggerFactory.getLogger(AiReadingService.class);
    static final String MODEL = "claude-opus-5-5";
    static final int MAX_ATTEMPTS = 3;
    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final SajuOrderRepository repository;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private volatile AnthropicClient client;

    public AiReadingService(SajuOrderRepository repository) {
        this.repository = repository;
    }

    /** 아직 만들지 않았거나 실패했으면 백그라운드에서 만들기 시작한다. 이미 만드는 중이거나 끝났으면 아무것도 하지 않는다 */
    public void startIfNeeded(SajuOrder order) {
        LocalDateTime now = LocalDateTime.now();
        int claimed = repository.claimAi(order.getOrderId(), now, now.minusMinutes(10), MAX_ATTEMPTS,
                OrderStatus.PAID, AiStatus.GENERATING, AiStatus.NONE, AiStatus.FAILED);
        if (claimed == 1) {
            executor.submit(() -> generate(order.getOrderId(), order.getChart(), order.getBirthInfo()));
        }
    }

    private void generate(String orderId, String chartText, String birthInfo) {
        try {
            BirthInfo birth = BirthInfo.parse(birthInfo);
            Chart chart = Chart.parse(chartText, birth);
            String text = call(AiPrompt.user(chart, birth, LocalDate.now(SEOUL)));
            repository.finishAi(orderId, AiStatus.DONE, text);
        } catch (Exception e) {
            log.warn("AI 풀이 실패 order={}: {}", orderId, e.toString());
            repository.finishAi(orderId, AiStatus.FAILED, null);
        }
    }

    private String call(String userMessage) {
        MessageCreateParams params = MessageCreateParams.builder()
                .model(MODEL)
                .maxTokens(32000)
                .thinking(BetaThinkingConfigAdaptive.builder().build())
                .outputConfig(BetaOutputConfig.builder().effort(BetaOutputConfig.Effort.MEDIUM).build())
                // 안전 분류기가 거절하면 서버가 다른 모델로 자동으로 다시 시도한다
                .addBeta(AnthropicBeta.SERVER_SIDE_FALLBACK_2026_07_01)
                .fallbacksDefault()
                .systemOfBetaTextBlockParams(List.of(BetaTextBlockParam.builder()
                        .text(AiPrompt.SYSTEM)
                        .cacheControl(BetaCacheControlEphemeral.builder().build())
                        .build()))
                .addUserMessage(userMessage)
                .build();

        // 긴 글이라 스트리밍으로 받는다 (응답 시간 초과 방지)
        BetaMessageAccumulator acc = BetaMessageAccumulator.create();
        try (StreamResponse<BetaRawMessageStreamEvent> stream = client().beta().messages().createStreaming(params)) {
            stream.stream().forEach(acc::accumulate);
        }
        BetaMessage message = acc.message();
        log.info("AI 풀이 완료 stop={} usage={}", message.stopReason().orElse(null), message.usage());

        BetaStopReason stop = message.stopReason().orElse(null);
        if (BetaStopReason.REFUSAL.equals(stop)) throw new IllegalStateException("AI가 풀이를 거절했어요.");
        String text = message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(t -> t.text())
                .collect(Collectors.joining("\n"))
                .trim();
        if (text.isEmpty()) throw new IllegalStateException("AI 응답이 비어 있어요.");
        if (BetaStopReason.MAX_TOKENS.equals(stop)) text += "\n\n(풀이가 길어 여기서 끝났어요.)";
        return text;
    }

    /** 서버는 키 없이도 켜지도록, 처음 쓸 때 클라이언트를 만든다 */
    private AnthropicClient client() {
        if (client == null) {
            synchronized (this) {
                if (client == null) client = AnthropicOkHttpClient.fromEnv();
            }
        }
        return client;
    }

    @PreDestroy
    void shutdown() {
        executor.shutdownNow();
    }
}
