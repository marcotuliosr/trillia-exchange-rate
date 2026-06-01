import { useLatestRate } from '../hooks/useLatestRate';

const REFRESH_INTERVAL_MS = 30_000;

export function LatestRateCard() {
  const { rate, loading, error, lastUpdated } = useLatestRate(REFRESH_INTERVAL_MS);

  if (loading) {
    return (
      <div style={{ textAlign: 'center', padding: '40px', color: '#666666' }}>
        <div style={{ fontSize: '32px', marginBottom: '12px' }}>⏳</div>
        <p style={{ fontSize: '16px', margin: 0 }}>Conectando ao servidor...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div style={{
        border: '2px solid #e74c3c',
        borderRadius: '12px',
        padding: '25px',
        textAlign: 'center',
        backgroundColor: '#fdf2f2',
        color: '#c0392b',
      }}>
        <p style={{ margin: '0 0 8px', fontWeight: 'bold' }}>Sem conexão com o backend</p>
        <p style={{ margin: 0, fontSize: '13px' }}>{error}</p>
      </div>
    );
  }

  if (!rate) return null;

  return (
    <div style={{
      border: '2px solid #F7B52C',
      padding: '25px',
      borderRadius: '12px',
      backgroundColor: '#002060',
      color: '#FFFFFF',
      minWidth: '350px',
      textAlign: 'center',
      boxShadow: '0 4px 12px rgba(0,0,0,0.15)',
    }}>
      <h2 style={{
        marginTop: 0,
        fontSize: '20px',
        color: '#F7B52C',
        borderBottom: '1px solid rgba(255,255,255,0.2)',
        paddingBottom: '10px',
        marginBottom: '15px',
      }}>
        {rate.code} / {rate.codein} — Dólar Comercial
      </h2>

      <p style={{ margin: '5px 0', fontSize: '14px', color: 'rgba(255,255,255,0.7)' }}>
        Cotação Atual
      </p>
      <p style={{ fontSize: '46px', fontWeight: 'bold', margin: '12px 0', color: '#FFFFFF' }}>
        R$ {Number(rate.bid).toFixed(4).replace('.', ',')}
      </p>

      <p style={{ fontSize: '12px', color: '#F7B52C', margin: '20px 0 4px' }}>
        Registrado em: {new Date(rate.timestamp).toLocaleString('pt-BR')}
      </p>
      {lastUpdated && (
        <p style={{ fontSize: '11px', color: 'rgba(255,255,255,0.45)', margin: 0 }}>
          Atualizado pela UI às {lastUpdated.toLocaleTimeString('pt-BR')} · refresh a cada 30s
        </p>
      )}
    </div>
  );
}
