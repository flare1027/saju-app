import { Link, useSearchParams } from 'react-router-dom';

export default function FailPage() {
  const [params] = useSearchParams();
  return (
    <main className="wrap">
      <h1>결제가 취소되었거나 실패했어요</h1>
      <p className="error">{params.get('message')}</p>
      <p>오류 코드: {params.get('code')}</p>
      <Link to="/">처음으로</Link>
    </main>
  );
}
