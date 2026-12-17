import { calculateFourPillars, getTenGod, lunarToSolar } from 'manseryeok';
import { DAY, ELEMENTS, MANY, NONE, YEAR_FREE } from './content.js';

const pad = (n) => String(n).padStart(2, '0');

/**
 * 입력값으로 첫 화면에 필요한 사주 정보를 계산한다.
 * 실패하면 { error }를 돌려준다.
 */
export function computeSaju(form) {
  const [y, mo, d] = (form.birth || '').split('-').map(Number);
  if (!y || !mo || !d) return { error: '생년월일을 입력해 주세요.' };

  const unknownTime = form.unknownTime;
  let hh = 12, mm = 0;
  if (!unknownTime) {
    if (!form.time) return { error: '태어난 시간을 입력하거나 "시간을 몰라요"를 선택해 주세요.' };
    [hh, mm] = form.time.split(':').map(Number);
  }
  const lunar = form.calendar === 'lunar';
  const info = {
    year: y, month: mo, day: d, hour: hh, minute: mm,
    gender: form.gender, isLunar: lunar, isLeapMonth: lunar && form.leap,
  };
  if (form.trueSolar && !unknownTime) info.trueSolarTime = { longitude: 126.978 };

  let r, solar;
  try {
    r = calculateFourPillars(info);
    solar = lunar ? lunarToSolar(y, mo, d, info.isLeapMonth) : { year: y, month: mo, day: d };
  } catch {
    return { error: '계산할 수 없는 날짜예요. 날짜와 달력(양력/음력)을 확인해 주세요.' };
  }

  const ds = r.day.heavenlyStem;
  const db = r.day.earthlyBranch;

  // 기둥: 시주·일주·월주·연주 순서 (전통 표기 순서)
  const pillars = [['시주', 'hour'], ['일주', 'day'], ['월주', 'month'], ['연주', 'year']].map(([title, k]) => {
    if (k === 'hour' && unknownTime) return { title, unknown: true };
    return {
      title,
      stem: r[k].heavenlyStem,
      branch: r[k].earthlyBranch,
      element: r[k + 'Element'],
      tenGod: r.tenGods[k],
      me: k === 'day',
    };
  });

  // 오행 개수
  const counts = { 목: 0, 화: 0, 토: 0, 금: 0, 수: 0 };
  pillars.forEach((p) => {
    if (p.unknown) return;
    counts[p.element.stem]++;
    counts[p.element.branch]++;
  });
  const total = unknownTime ? 6 : 8;
  const tips = [];
  ELEMENTS.forEach((e) => {
    if (counts[e] >= 3) tips.push(MANY[e]);
    if (counts[e] === 0) tips.push(NONE[e]);
  });
  if (!tips.length) tips.push('다섯 가지 기운이 고르게 퍼져 있어요. 한쪽으로 치우치지 않아 상황에 맞춰 균형 있게 움직이는 힘이 있어요.');
  if (unknownTime) tips.push('태어난 시간을 모르면 여섯 글자로만 계산해서, 시간을 알 때와 결과가 조금 달라질 수 있어요.');

  // 대운: 지금 나이에 해당하는 칸 찾기
  const age = new Date().getFullYear() - solar.year;
  let luck = null;
  if (r.luckPillars) {
    let current = -1;
    r.luckPillars.pillars.forEach((p, i) => { if (age >= p.age) current = i; });
    luck = { ...r.luckPillars, current, age };
  }

  const yearTenGod = getTenGod(ds, '정');
  const solarDate = `${solar.year}-${pad(solar.month)}-${pad(solar.day)}`;
  const name = (form.name || '').trim();

  return {
    who: `${name ? name + '님 · ' : ''}${lunar ? '음력' : '양력'} ${y}년 ${mo}월 ${d}일 ${unknownTime ? '(시간 모름)' : pad(hh) + ':' + pad(mm)}`,
    dayStem: ds,
    dayBranch: db,
    day: DAY[ds],
    dayElement: r.dayElement.stem,
    pillars,
    counts,
    total,
    tips,
    luck,
    yearTenGod,
    yearFree: YEAR_FREE[yearTenGod],
    // 주문에 저장할 값. 서버는 앞 10자리(양력 날짜)로 유료 풀이를 계산한다. 이름은 보내지 않는다.
    birthInfo: `${solarDate} ${unknownTime ? 'unknown' : pad(hh) + ':' + pad(mm)} ${form.gender === 'male' ? 'M' : 'F'} ${lunar ? 'L' : 'S'}`,
  };
}
