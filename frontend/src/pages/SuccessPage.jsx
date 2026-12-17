import { useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { confirmPayment } from '../api.js';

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
      .then((res) => setState({ status: 'done', ...res }))
      .catch((e) => setState({ status: 'error', message: e.message }));
  }, [params]);

  if (state.status === 'loading') return <main className="wrap"><p>결제를 확인하고 있어요...</p></main>;
  if (state.status === 'error') {
    return (
      <main className="wrap">
        <h1>결제를 완료하지 못했어요</h1>
        <p className="error">{state.message}</p>
        <Link to="/">처음으로</Link>
      </main>
    );
  }
  return (
    <main className="wrap">
      <h1>결제가 완료됐어요</h1>
      <p>주문번호 {state.orderId}</p>
      {/* TODO: 여기서 시제품 페이지의 2027 신년운세 전체 풀이를 보여준다 */}
      {state.receiptUrl && <p><a href={state.receiptUrl} target="_blank" rel="noreferrer">영수증 보기</a></p>}
    </main>
  );
}
