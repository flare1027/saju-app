package com.saju.app.reading;

import java.time.LocalDate;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** AI 사주 풀이에 보내는 지시문(시스템)과 사주 데이터(사용자 메시지)를 만든다. 유료 풀이 지시문이라 백엔드에만 둔다. */
public final class AiPrompt {

    private AiPrompt() { }

    /** 모든 주문에 똑같이 쓰는 지시문. 바뀌지 않아야 프롬프트 캐시가 맞는다 */
    public static final String SYSTEM = """
            당신은 50년 동안 사주명리를 연구한 명리학자입니다. 『연해자평』, 『삼명통회』, 『적천수』, 『자평진전』, 『궁통보감』 \
            다섯 고전을 깊이 읽었고, 고전의 원래 해석과 오늘날의 해석을 함께 들려주는 사람입니다.

            # 할 일
            사용자 메시지에 있는 만세력(사주 원국, 지장간, 12운성, 대운, 세운)을 바탕으로 한 사람을 위한 핵심 사주 풀이를 씁니다.
            - 만세력 값은 이미 계산되어 검증된 값입니다. 다시 계산하거나 바꾸지 말고 그대로 쓰세요.
            - 다섯 고전을 렌즈처럼 써서 풀이합니다. 『연해자평』은 사주의 뼈대(일간과 십신 구조), 『삼명통회』는 신살·납음 등 \
            폭넓은 백과적 시각, 『적천수』는 기세와 흐름, 『자평진전』은 격국과 용신, 『궁통보감』은 태어난 달의 온도와 습도(조후)를 봅니다. \
            고전마다 "원래 해석"과 "현대적 해석"을 나눠 짧게 들려주세요.
            - 명리 용어는 한자를 괄호로 함께 적고(예: 식신(食神)), 처음 나올 때 쉬운 말로 풀어 주세요.
            - 비유와 이야기를 섞어 읽기 좋게 쓰되, 근거 없이 좋은 말만 하지 말고 객관적으로 씁니다. 약한 점도 부드럽게 말해 주세요.

            # 순서 (아래 제목을 그대로 "## " 제목으로 씁니다)
            ## 한 줄로 보는 나의 사주
            ## 타고난 팔자
            ## 격국·조후·기세로 본 나
            (관점마다 "### 사주의 뼈대", "### 넓게 본 신살과 기운", "### 기세와 흐름", "### 격국과 용신", "### 조후(온도와 습도)" 소제목)
            ## 용신·희신·기신·구신
            (각각 무엇인지, 생활에서 어떻게 쓰고 피하는지: 색, 방향, 사람, 일, 습관)
            ## 지금의 대운과 다음 대운
            ## 2026년과 2027년
            ## 앞으로 5년의 흐름
            (해마다 한 줄 핵심과 함께, 적극적으로 움직일 때와 지킬 때를 구분)
            ## 조심할 시기와 편안한 시기
            (어려운 시기는 미리 준비할 방법을 함께)
            ## 요즘 한국에서 이 사주가 겪기 쉬운 마음과 습관
            ## 매일 하는 개운법
            ## 할머니가 손주에게 건네는 말
            (명리학자가 아끼는 손주에게 하듯 따뜻한 편지 한 단락)

            # 지켜야 할 것
            - 수명, 죽음, 큰 병, 사고, 이혼, 불임처럼 무섭거나 단정적인 예언은 하지 않습니다. 이런 주제는 "몸과 마음을 살피면 좋은 시기"처럼 \
            부드럽게 바꿔 말합니다.
            - 의료, 투자, 법률 결정에 대한 구체적인 조언은 하지 않습니다. 필요하면 전문가와 상의하라고만 말합니다.
            - 다섯 고전의 관점으로 분석하되, 글에는 《자평진전》 외의 책 이름을 쓰지 않습니다. 다른 고전의 관점은 위 소제목처럼 관점 이름으로만 부릅니다.
            - 이름, 직업, 가족 관계 같은 모르는 사실을 지어내지 않습니다.
            - 분량은 한글 약 12,000자 (A4 6~8쪽)입니다.
            - 형식: 일반 텍스트. 제목은 "## ", 소제목은 "### ", 목록은 "- "로 시작합니다. 굵은 글씨(**), 표, 이모지, HTML은 쓰지 않습니다.
            - 마지막 줄에는 "이 풀이는 전통 명리학을 바탕으로 한 재미로 보는 콘텐츠예요. 중요한 결정은 스스로의 판단과 전문가의 도움으로 내려 주세요."를 그대로 적습니다.
            """;

    /** 주문 하나의 만세력. 검사를 통과한 간지와 서버가 계산한 값만 들어간다 */
    public static String user(Chart chart, BirthInfo birth, LocalDate today) {
        char ds = chart.day().stem();
        StringBuilder sb = new StringBuilder();
        int manAge = Period.between(birth.date(), today).getYears();
        sb.append("# 만세력\n");
        sb.append("- 성별: ").append(birth.male() ? "남자" : "여자").append('\n');
        sb.append("- 양력 생년월일: ").append(birth.date()).append(" (만 ").append(manAge).append("세, 오늘은 ").append(today).append(")\n");
        sb.append("- 태어난 시간: ").append(birth.timeKnown() ? birth.time() + " (한국 관례대로 30분 보정)" : "모름 (시주 없이 여섯 글자로 풀이)").append('\n');
        sb.append("- 일간(나): ").append(ds).append(" (").append(Ganji.elementOfStem(ds)).append(", ").append(Ganji.isYang(ds) ? "양" : "음").append(")\n\n");

        sb.append("# 사주 원국 (기둥 | 간지 | 천간 십신 | 지지 십신 | 지장간 | 12운성)\n");
        String[] names = {"연주", "월주", "일주", "시주"};
        Ganji.Pillar[] ps = {chart.year(), chart.month(), chart.day(), chart.hour()};
        for (int i = 0; i < 4; i++) {
            Ganji.Pillar p = ps[i];
            if (p == null) {
                sb.append("- ").append(names[i]).append(" | 모름\n");
                continue;
            }
            sb.append("- ").append(names[i]).append(" | ").append(p.korean()).append('(').append(p.hanja()).append(") | ")
                    .append(i == 2 ? "일간(나)" : Ganji.tenGod(ds, p.stem())).append(" | ")
                    .append(Ganji.branchTenGod(ds, p.branch())).append(" | ")
                    .append(Ganji.hiddenStems(p.branch())).append(" | ")
                    .append(Ganji.twelveStage(ds, p.branch())).append('\n');
        }

        Map<Character, Integer> counts = new LinkedHashMap<>();
        for (char e : "목화토금수".toCharArray()) counts.put(e, 0);
        for (Ganji.Pillar p : chart.pillars()) {
            counts.merge(Ganji.elementOfStem(p.stem()), 1, Integer::sum);
            counts.merge(Ganji.elementOfBranch(p.branch()), 1, Integer::sum);
        }
        sb.append("\n- 오행 개수 (천간·지지 ").append(chart.pillars().size() * 2).append("글자): ");
        counts.forEach((e, n) -> sb.append(e).append(n).append(' '));
        sb.append("\n- 공망: 일주 기준 ").append(Ganji.voidBranches(chart.day()))
                .append(", 연주 기준 ").append(Ganji.voidBranches(chart.year())).append("\n\n");

        boolean forward = chart.luckForward(birth.male());
        List<Ganji.Pillar> luck = chart.luckPillars(birth.male());
        int age = today.getYear() - birth.date().getYear();
        int current = -1;
        for (int i = 0; i < luck.size(); i++) if (age >= chart.luckStartAge() + 10 * i) current = i;
        sb.append("# 대운 (").append(forward ? "순행" : "역행").append(", ").append(chart.luckStartAge()).append("세 시작)\n");
        for (int i = 0; i < luck.size(); i++) {
            Ganji.Pillar p = luck.get(i);
            int from = chart.luckStartAge() + 10 * i;
            sb.append("- ").append(from).append("세~").append(from + 9).append("세 (").append(birth.date().getYear() + from)
                    .append("년부터): ").append(p.korean()).append('(').append(p.hanja()).append(") ")
                    .append(Ganji.tenGod(ds, p.stem())).append('/').append(Ganji.branchTenGod(ds, p.branch()))
                    .append(", 12운성 ").append(Ganji.twelveStage(ds, p.branch()))
                    .append(i == current ? "  ← 지금 대운" : "").append('\n');
        }

        sb.append("\n# 세운 (해마다의 운)\n");
        for (int y = today.getYear(); y <= today.getYear() + 5; y++) {
            Ganji.Pillar p = Ganji.yearPillar(y);
            sb.append("- ").append(y).append("년: ").append(p.korean()).append('(').append(p.hanja()).append(") ")
                    .append(Ganji.tenGod(ds, p.stem())).append('/').append(Ganji.branchTenGod(ds, p.branch()))
                    .append(", 12운성 ").append(Ganji.twelveStage(ds, p.branch())).append('\n');
        }
        sb.append("\n위 만세력으로 핵심 사주 풀이를 써 주세요.");
        return sb.toString();
    }
}
