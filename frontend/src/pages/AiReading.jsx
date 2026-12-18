import { useEffect, useState } from 'react';
import { getAiReading, startAiReading } from '../api.js';

// AI 사주 풀이: 만들기를 시작하고, 완성될 때까지 몇 초마다 상태를 확인한다
export default function AiReading({ orderId }) {
  const [state, setState] = useState({ status: 'STARTING' });
  const [round, setRound] = useState(0); // 다시 시도할 때마다 1씩 올린다

  useEffect(() => {
    let stopped = false;
    let timer;
    const show = (res) => {
      if (stopped) return;
      setState(res);
      if (res.status === 'GENERATING' || res.status === 'NONE') timer = setTimeout(poll, 4000);
    };
    const poll = () => getAiReading(orderId).then(show).catch(() => { if (!stopped) timer = setTimeout(poll, 8000); });
    startAiReading(orderId).then(show).catch((e) => !stopped && setState({ status: 'ERROR', message: e.message }));
    return () => { stopped = true; clearTimeout(timer); };
  }, [orderId, round]);

  if (state.status === 'UNAVAILABLE') return null;

  return (
    <section className="paid ai">
      <h1>《자평진전》으로 보는 나의 사주</h1>
      {(state.status === 'STARTING' || state.status === 'GENERATING' || state.status === 'NONE') && (
        <p className="sub">명리학자가 풀이를 쓰고 있어요. 1~3분쯤 걸려요. 이 화면을 그대로 두세요.</p>
      )}
      {(state.status === 'FAILED' || state.status === 'ERROR') && (
        <p className="error">
          풀이를 만들지 못했어요.{' '}
          <button className="primary" onClick={() => { setState({ status: 'STARTING' }); setRound((n) => n + 1); }}>다시 시도</button>
        </p>
      )}
      {state.status === 'GAVE_UP' && <p className="error">지금은 풀이를 만들 수 없어요. 고객센터로 주문번호를 알려 주세요.</p>}
      {state.status === 'DONE' && <Rendered text={state.text || ''} />}
    </section>
  );
}

// "## 제목", "### 소제목", "- 목록"만 쓰는 글을 화면 요소로 바꾼다 (HTML로 넣지 않아 안전하다)
function Rendered({ text }) {
  const blocks = [];
  let list = null;
  text.split('\n').forEach((raw) => {
    const line = raw.trim();
    if (line.startsWith('- ')) {
      if (!list) blocks.push((list = { type: 'ul', items: [] }));
      list.items.push(line.slice(2));
      return;
    }
    list = null;
    if (!line) return;
    if (line.startsWith('### ')) blocks.push({ type: 'h3', text: line.slice(4) });
    else if (line.startsWith('## ')) blocks.push({ type: 'h2', text: line.slice(3) });
    else if (line.startsWith('# ')) blocks.push({ type: 'h2', text: line.slice(2) });
    else blocks.push({ type: 'p', text: line.replace(/\*\*/g, '') });
  });
  return blocks.map((b, i) => {
    if (b.type === 'ul') return <ul key={i}>{b.items.map((t, j) => <li key={j}>{t.replace(/\*\*/g, '')}</li>)}</ul>;
    const Tag = b.type;
    return <Tag key={i}>{b.text}</Tag>;
  });
}
