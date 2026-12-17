import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { computeSaju } from '../saju/compute.js';
import { BRANCH_HANJA, ELEMENTS, ELEMENT_NAME, STEM_HANJA } from '../saju/content.js';
import './home.css';

const DEFAULT_FORM = {
  name: '', gender: 'female', calendar: 'solar', birth: '1990-05-15', time: '14:30',
  unknownTime: false, leap: false, trueSolar: false,
};

const ELEMENT_COLOR = { 목: 'var(--wood)', 화: 'var(--fire)', 토: 'var(--earth)', 금: 'var(--metal)', 수: 'var(--water)' };

function Pillar({ p }) {
  if (p.unknown) {
    return (
      <div className="pl">
        <h3>{p.title}</h3>
        <div className="ch empty"><b>?</b><small>모름</small></div>
        <div className="ch empty"><b>?</b><small>모름</small></div>
        <div className="tg" />
      </div>
    );
  }
  return (
    <div className="pl">
      <h3>{p.title}</h3>
      <div className={`ch e-${p.element.stem}${p.me ? ' me' : ''}`}>
        <b>{STEM_HANJA[p.stem]}</b><small>{p.stem} · {ELEMENT_NAME[p.element.stem]}</small>
      </div>
      <div className={`ch e-${p.element.branch}`}>
        <b>{BRANCH_HANJA[p.branch]}</b><small>{p.branch} · {ELEMENT_NAME[p.element.branch]}</small>
      </div>
      <div className="tg">{p.tenGod.stem} / {p.tenGod.branch}</div>
    </div>
  );
}

export default function HomePage() {
  const navigate = useNavigate();
  const [form, setForm] = useState(DEFAULT_FORM);
  const [result, setResult] = useState(() => computeSaju(DEFAULT_FORM));
  const [error, setError] = useState('');
  const stepsRef = useRef(null);

  const set = (key) => (e) => {
    const v = e.target.type === 'checkbox' ? e.target.checked : e.target.value;
    setForm((f) => ({ ...f, [key]: v }));
  };

  const submit = (e) => {
    e.preventDefault();
    const r = computeSaju(form);
    if (r.error) { setError(r.error); return; }
    setError('');
    setResult(r);
  };

  // 대운에서 지금 칸이 보이도록 가로 스크롤
  useEffect(() => {
    const now = stepsRef.current?.querySelector('.now');
    if (now) stepsRef.current.scrollLeft = Math.max(0, now.offsetLeft - 60);
  }, [result]);

  const r = result;
  const buy = () => navigate(`/checkout?birth=${encodeURIComponent(r.birthInfo)}`);

  return (
    <div className="home">
      <header className="hero">
        <div className="hwrap">
          <div className="brand"><span className="seal">命</span>사주</div>
          <h1>여덟 글자로 읽는 나의 기질</h1>
          <p>태어난 날과 시간을 넣으면 사주팔자, 오행 균형, 대운 흐름, 타고난 성향을 바로 풀어 드려요.</p>
        </div>
      </header>

      <section className="form">
        <form className="hwrap" onSubmit={submit} noValidate>
          <div className="grid">
            <div>
              <label htmlFor="nm">이름 (선택)</label>
              <input id="nm" placeholder="홍길동" maxLength={20} value={form.name} onChange={set('name')} />
            </div>
            <div>
              <span className="lbl">성별</span>
              <div className="seg">
                <label><input type="radio" name="g" value="female" checked={form.gender === 'female'} onChange={set('gender')} /><span>여성</span></label>
                <label><input type="radio" name="g" value="male" checked={form.gender === 'male'} onChange={set('gender')} /><span>남성</span></label>
              </div>
            </div>
            <div>
              <span className="lbl">달력</span>
              <div className="seg">
                <label><input type="radio" name="cal" value="solar" checked={form.calendar === 'solar'} onChange={set('calendar')} /><span>양력</span></label>
                <label><input type="radio" name="cal" value="lunar" checked={form.calendar === 'lunar'} onChange={set('calendar')} /><span>음력</span></label>
              </div>
            </div>
            <div>
              <label htmlFor="bd">생년월일</label>
              <input id="bd" type="date" min="1900-01-01" max="2100-12-31" value={form.birth} onChange={set('birth')} />
            </div>
            <div>
              <label htmlFor="bt">태어난 시간</label>
              <input id="bt" type="time" value={form.time} onChange={set('time')} disabled={form.unknownTime} />
            </div>
          </div>
          <div className="grid" style={{ marginTop: 6 }}>
            <label className="chk"><input type="checkbox" checked={form.unknownTime} onChange={set('unknownTime')} />시간을 몰라요</label>
            <label className="chk"><input type="checkbox" checked={form.leap} onChange={set('leap')} />음력 윤달이에요</label>
            <label className="chk"><input type="checkbox" checked={form.trueSolar} onChange={set('trueSolar')} />진태양시 보정 (서울 경도)</label>
            <button className="go" type="submit">사주 보기</button>
          </div>
          <p className="err" role="alert">{error}</p>
          <p className="note">처음 화면은 예시 생년월일로 계산한 결과예요. 1900~2100년 생일을 넣을 수 있어요.</p>
        </form>
      </section>

      <section className="res hwrap" aria-live="polite">
        <p className="who">{r.who}</p>
        <h2>{r.dayStem}{r.dayBranch}일주, {r.day.img}의 사람</h2>
        <div className="pillars">{r.pillars.map((p) => <Pillar key={p.title} p={p} />)}</div>
        <p className="legend">테두리가 강조된 글자가 나를 뜻하는 일간이에요. 칸 아래 글자는 일간 기준 십신이에요.</p>
      </section>

      <section className="hwrap two">
        <div className="blk">
          <h3>오행 균형</h3>
          {ELEMENTS.map((e) => (
            <div className="bar" key={e}>
              <span>{e} · {ELEMENT_NAME[e]}</span>
              <i><u style={{ width: `${(r.counts[e] / r.total) * 100}%`, background: ELEMENT_COLOR[e] }} /></i>
              <em>{r.counts[e]}</em>
            </div>
          ))}
          <ul className="tips">{r.tips.map((t) => <li key={t}>{t}</li>)}</ul>
        </div>
        <div className="blk">
          <span className="icon">{STEM_HANJA[r.dayStem]}</span>
          <h3>타고난 성향</h3>
          <p>나를 뜻하는 일간은 <b>{r.dayStem}({STEM_HANJA[r.dayStem]})</b>, {ELEMENT_NAME[r.dayElement]}의 기운 중에서도 <b>{r.day.img}</b>이에요.</p>
          <p>{r.day.txt}</p>
          <dl className="kv"><dt>강점</dt><dd>{r.day.good}</dd><dt>조심할 점</dt><dd>{r.day.care}</dd></dl>
        </div>
      </section>

      {r.luck && (
        <section className="hwrap luck">
          <h3>대운 흐름</h3>
          <p>10년마다 바뀌는 큰 운의 흐름이에요. {r.luck.startAge}세부터 {r.luck.forward ? '순행' : '역행'}으로 흘러가요. 강조된 칸이 지금(만 {r.luck.age}세 무렵)의 대운이에요.</p>
          <div className="steps" ref={stepsRef}>
            {r.luck.pillars.map((p, i) => (
              <div key={p.age} className={`st${i === r.luck.current ? ' now' : ''}`}>
                <b>{STEM_HANJA[p.pillar.heavenlyStem]}{BRANCH_HANJA[p.pillar.earthlyBranch]}</b>
                <small>{p.age}세~{i === r.luck.current ? ' 지금' : ''}</small>
              </div>
            ))}
          </div>
        </section>
      )}

      <section className="year">
        <div className="hwrap">
          <h3>2027 정미년 신년운세</h3>
          <p className="free">
            2027년은 붉은 양, 정미(丁未)년이에요. {r.dayStem} 일간에게 올해 천간 정(丁)은 <b>{r.yearTenGod}</b>의 기운이에요. {r.yearFree}
          </p>
          <div className="lock">
            {/* 흐리게 보이는 예시 문구. 실제 유료 풀이는 결제 후 서버에서만 받아 온다 */}
            <div className="blur" aria-hidden="true">
              <h4>재물운</h4><p>상반기에는 들어오는 돈보다 나가는 돈의 흐름을 먼저 정리하는 것이 좋고, 하반기에 들어 작은 기회가 연달아 생깁니다.</p>
              <h4>연애·관계운</h4><p>오래 알던 사람과의 관계에서 새로운 면을 발견하게 되는 해로, 봄과 가을에 중요한 만남이 있습니다.</p>
              <h4>직장·사업운</h4><p>새로 시작한 일의 기반이 잡히는 시기이며, 문서와 계약에서 좋은 결과가 기대됩니다.</p>
              <h4>월별 흐름</h4><p>1월부터 12월까지 달마다 조심할 점과 움직이기 좋은 때를 정리했습니다.</p>
            </div>
            <div className="cta">
              <div>
                <button type="button" onClick={buy}>990원으로 전체 풀이 보기</button>
                <small>재물 · 연애 · 직장 · 월별 흐름</small>
              </div>
            </div>
          </div>
        </div>
      </section>

      <footer className="hwrap foot">
        사주 풀이는 재미로 보는 콘텐츠예요. 계산은 한국천문연구원 데이터 기반 오픈소스 만세력 라이브러리(manseryeok, MIT)를 사용했어요.
      </footer>
    </div>
  );
}
