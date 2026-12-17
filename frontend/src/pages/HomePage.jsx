import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { calculateFourPillars } from 'manseryeok';

// 시제품 페이지(사주 MVP)의 입력·계산 부분을 옮겨 올 자리.
// 여기서는 결제 흐름 확인용으로 최소한만 구현했다.
export default function HomePage() {
  const navigate = useNavigate();
  const [birth, setBirth] = useState('1990-05-15');
  const [time, setTime] = useState('14:30');
  const [result, setResult] = useState(null);

  const calc = () => {
    const [year, month, day] = birth.split('-').map(Number);
    const [hour, minute] = time.split(':').map(Number);
    setResult(calculateFourPillars({ year, month, day, hour, minute }).toString());
  };

  return (
    <main className="wrap">
      <h1>여덟 글자로 읽는 나의 기질</h1>
      <div className="row">
        <input type="date" value={birth} onChange={(e) => setBirth(e.target.value)} />
        <input type="time" value={time} onChange={(e) => setTime(e.target.value)} />
        <button onClick={calc}>사주 보기</button>
      </div>
      {result && (
        <>
          <p className="result">{result}</p>
          <button className="primary" onClick={() => navigate(`/checkout?birth=${birth} ${time}`)}>
            990원으로 2027 신년운세 전체 보기
          </button>
        </>
      )}
    </main>
  );
}
