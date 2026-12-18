import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { confirmPayment, getReading } from '../api.js';
import AiReading from './AiReading.jsx';

export default function SuccessPage() {
  const [params] = useSearchParams();
  const [state, setState] = useState({ status: 'loading' });
  const called = useRef(false); // StrictMode에서 승인 API가 두 번 불리지 않게

  useEffect(() => {
    if (called.current) return;
    called.current = true;
    // 토스가 successUrl 뒤에 붙여 준 값. 서버에서 주문 금액과 다시 비교한다
    const paymentKey = params.get('paymentKey');
    const orderId = params.get('orderId');
    const amount = params.get('amount');
    confirmPayment(paymentKey, orderId, amount)
      .then((res) =>
        // 승인이 끝난 뒤에만 서버에서 풀이를 받아 온다
        getReading(res.orderId)
          .then((reading) => setState({ status: 'done', ...res, reading }))
          .catch((e) => setState({ status: 'readingError', ...res, message: e.message })))
      .catch((e) => setState({ status: 'error', message: e.message }));
  }, [params]);

  if (state.status === 'loading') return <main className="wrap"><p>결제를 확인하고 풀이를 준비하고 있어요...</p></main>;
  if (state.status === 'error') {
    return (
      <main className="wrap">
        <h1>결제를 완료하지 못했어요</h1>
        <p className="error">{state.message}</p>
        <Link to="/">처음으로</Link>
      </main>
    );
  }

  if (state.status === 'readingError') {
    return (
      <main className="wrap">
        <h1>결제는 완료됐어요</h1>
        <p className="error">풀이를 불러오지 못했어요. 이 화면을 새로고침해 주세요. ({state.message})</p>
        <p>주문번호 {state.orderId}</p>
      </main>
    );
  }

  const r = state.reading;
  return (
    <main className="wrap">
      <p className="done">결제가 완료됐어요 · 주문번호 {state.orderId}</p>
      <section className="paid">
        <h1>2027 정미년 신년운세</h1>
        <p className="sub">{r.dayPillar}({r.dayPillarHanja})일주 · 올해는 <b>{r.tenGod}</b>의 해</p>

        <h2>한 해의 흐름</h2>
        <p>{r.overview}</p>

        {r.earthNote && (
          <>
            <h2>올해 땅의 기운과 나</h2>
            <p>{r.earthNote}</p>
          </>
        )}

        <div className="cards">
          <div className="card"><b>재물운</b>{r.money}</div>
          <div className="card"><b>연애·관계운</b>{r.love}</div>
          <div className="card"><b>직장·사업운</b>{r.work}</div>
          <div className="card"><b>컨디션</b>{r.health}</div>
        </div>

        <h2>월별 흐름</h2>
        <div className="months">
          {r.months.map((m) => (
            <div key={m.month} className={`mo${m.clash ? ' hot' : ''}`}>
              <b>{m.month}월</b>
              <span>{m.text}<small>{m.ganji}월 · {m.tenGod}</small></span>
            </div>
          ))}
        </div>

        <h2>2027년 행운 팁</h2>
        <p>{r.tip}</p>

        <p className="fine">
          달은 절기 기준으로 바뀌어서, 각 달 첫 며칠은 전달의 기운이 이어져요. 양력 1월은 사주로 아직
          2026년(병오년)의 마지막 달이에요. 붉게 표시된 달은 내 일지와 부딪히는 달이에요.
        </p>
      </section>
      <AiReading orderId={state.orderId} />
      {state.receiptUrl && <p><a href={state.receiptUrl} target="_blank" rel="noreferrer">영수증 보기</a></p>}
      <p><Link to="/">처음으로</Link></p>
    </main>
  );
}
