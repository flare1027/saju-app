import { useEffect, useRef, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { loadTossPayments, ANONYMOUS } from '@tosspayments/tosspayments-sdk';
import { createOrder } from '../api.js';

const clientKey = import.meta.env.VITE_TOSS_CLIENT_KEY;

export default function CheckoutPage() {
  const [params] = useSearchParams();
  const [order, setOrder] = useState(null);
  const [ready, setReady] = useState(false);
  const [error, setError] = useState('');
  const widgetsRef = useRef(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      try {
        // 1) 서버에 주문 생성 (금액은 서버가 정한다)
        const created = await createOrder('NEWYEAR_2027', params.get('birth'), params.get('chart'));
        if (cancelled) return;
        setOrder(created);

        // 2) 결제위젯 준비. 회원 기능이 생기면 ANONYMOUS 대신 회원별 고유 키(UUID)를 넣는다
        const tossPayments = await loadTossPayments(clientKey);
        const widgets = tossPayments.widgets({ customerKey: ANONYMOUS });
        await widgets.setAmount({ currency: 'KRW', value: created.amount });
        await Promise.all([
          widgets.renderPaymentMethods({ selector: '#payment-method' }),
          widgets.renderAgreement({ selector: '#agreement' }),
        ]);
        widgetsRef.current = widgets;
        setReady(true);
      } catch (e) {
        setError(e.message);
      }
    })();
    return () => { cancelled = true; };
  }, [params]);

  const pay = async () => {
    try {
      // 3) 결제 요청 → 토스 결제창 → successUrl 또는 failUrl로 이동
      await widgetsRef.current.requestPayment({
        orderId: order.orderId,
        orderName: order.orderName,
        successUrl: `${window.location.origin}/payment/success`,
        failUrl: `${window.location.origin}/payment/fail`,
      });
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <main className="wrap">
      <h1>결제하기</h1>
      {order && <p>{order.orderName} · {order.amount.toLocaleString()}원</p>}
      <div id="payment-method" />
      <div id="agreement" />
      {error && <p className="error">{error}</p>}
      <button className="primary" disabled={!ready} onClick={pay}>결제하기</button>
    </main>
  );
}
