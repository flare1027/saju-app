import { calculateFourPillars, getBranchTenGod, getTenGod, getVoidBranches, lunarToSolar } from 'manseryeok';
import { BIRTH_BRANCH, DAY, ELEMENTS, HIDDEN_STEMS, MANY, NONE, TWELVE_STAGES, YEAR_FREE } from './content.js';

const pad = (n) => String(n).padStart(2, '0');

const STEMS = '갑을병정무기경신임계';
const BRANCHES = '자축인묘진사오미신유술해';
const DAY_MS = 86400000;
// 1992-10-24 = 계유일(60갑자 순번 9). 백엔드 Ganji.dayPillar와 같은 기준이다.
const ANCHOR_UTC = Date.UTC(1992, 9, 24);

function dayPillarOf(utcMs) {
  const idx = (((9 + Math.round((utcMs - ANCHOR_UTC) / DAY_MS)) % 60) + 60) % 60;
  return STEMS[idx % 10] + BRANCHES[idx % 12];
}

/** 입력 날짜 앞뒤 하루 중 계산된 일주와 같은 날짜를 "YYYY-MM-DD"로 돌려준다 */
function dateOfDayPillar(solar, stem, branch) {
  const base = Date.UTC(solar.year, solar.month - 1, solar.day);
  const hit = [0, -1, 1].map((k) => base + k * DAY_MS).find((ms) => dayPillarOf(ms) === stem + branch) ?? base;
  const d = new Date(hit);
  return `${d.getUTCFullYear()}-${pad(d.getUTCMonth() + 1)}-${pad(d.getUTCDate())}`;
}

/** 일간(dayStem) 기준으로 본 지지(branch)의 12운성 */
export function twelveStage(dayStem, branch) {
  const start = BRANCHES.indexOf(BIRTH_BRANCH[dayStem]);
  const b = BRANCHES.indexOf(branch);
  const yang = STEMS.indexOf(dayStem) % 2 === 0;
  return TWELVE_STAGES[((yang ? b - start : start - b) + 12) % 12];
}

/** 오늘 기준 만 나이 */
function koreanManAge(solar) {
  const now = new Date();
  const beforeBirthday = now.getMonth() + 1 < solar.month || (now.getMonth() + 1 === solar.month && now.getDate() < solar.day);
  return now.getFullYear() - solar.year - (beforeBirthday ? 1 : 0);
}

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
  // 한국 시계(동경 135°)는 실제 해 위치보다 약 30분 빠르다. 국내 사주 관례대로 기본 30분을 빼고(127.5°),
  // 정밀 보정을 고르면 서울 경도와 계절별 균시차까지 반영한다. 과거 서머타임·표준시 변경은 둘 다 반영된다.
  if (!unknownTime) {
    info.trueSolarTime = form.trueSolar
      ? { longitude: 126.978 }
      : { longitude: 127.5, applyEquationOfTime: false };
  }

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
      hidden: HIDDEN_STEMS[r[k].earthlyBranch],
      stage: twelveStage(r.day.heavenlyStem, r[k].earthlyBranch),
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
    const pillars = r.luckPillars.pillars.map((p) => ({
      ...p,
      stemTenGod: getTenGod(ds, p.pillar.heavenlyStem),
      branchTenGod: getBranchTenGod(ds, p.pillar.earthlyBranch),
    }));
    luck = { ...r.luckPillars, pillars, current, age };
  }

  const yearTenGod = getTenGod(ds, '정');
  // 보정으로 0시~0시 30분 출생은 일주가 전날로 바뀐다. 서버는 날짜로 일주를 다시 계산하므로 일주에 맞는 날짜를 보낸다.
  const solarDate = dateOfDayPillar(solar, ds, db);
  const name = (form.name || '').trim();

  return {
    name,
    manAge: koreanManAge(solar),
    birthLine: `${lunar ? '음력' : '양력'} ${y}년 ${mo}월 ${d}일 ${unknownTime ? '(시간 모름)' : pad(hh) + ':' + pad(mm)}`,
    voids: {
      day: getVoidBranches(ds, db),
      year: getVoidBranches(r.year.heavenlyStem, r.year.earthlyBranch),
    },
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
    // AI 풀이용 사주 원국: 연·월·일·시주(모르면 -)·대운 시작 나이. 서버가 날짜와 맞는지 다시 검사한다
    chart: r.luckPillars
      ? [
          ...['year', 'month', 'day'].map((k) => r[k].heavenlyStem + r[k].earthlyBranch),
          unknownTime ? '-' : r.hour.heavenlyStem + r.hour.earthlyBranch,
          r.luckPillars.startAge,
        ].join(',')
      : null,
  };
}
