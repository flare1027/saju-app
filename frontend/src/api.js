async function request(url, options = {}) {
  const res = await fetch(url, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || '요청에 실패했어요.');
  return data;
}

export const createOrder = (product, birthInfo) =>
  request('/api/orders', { method: 'POST', body: JSON.stringify({ product, birthInfo }) });

export const getOrder = (orderId) => request(`/api/orders/${encodeURIComponent(orderId)}`);

export const confirmPayment = (paymentKey, orderId, amount) =>
  request('/api/payments/confirm', {
    method: 'POST',
    body: JSON.stringify({ paymentKey, orderId, amount: Number(amount) }),
  });
