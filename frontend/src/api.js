async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || '요청에 실패했어요.');
  return data;
}

export const createOrder = (product, birthInfo, chart) =>
  request('/api/orders', { method: 'POST', body: JSON.stringify({ product, birthInfo, chart }) });

// AI 풀이: start는 만들기 시작(또는 실패 후 다시 시도), get은 상태와 완성된 글
export const startAiReading = (orderId) =>
  request(`/api/orders/${encodeURIComponent(orderId)}/ai-reading`, { method: 'POST' });
export const getAiReading = (orderId) => request(`/api/orders/${encodeURIComponent(orderId)}/ai-reading`);

export const getOrder = (orderId) => request(`/api/orders/${encodeURIComponent(orderId)}`);

// 결제 완료(PAID)된 주문만 서버가 풀이를 내려준다
export const getReading = (orderId) => request(`/api/orders/${encodeURIComponent(orderId)}/reading`);

export const confirmPayment = (paymentKey, orderId, amount) =>
  request('/api/payments/confirm', {
    method: 'POST',
    body: JSON.stringify({ paymentKey, orderId, amount: Number(amount) }),
  });
