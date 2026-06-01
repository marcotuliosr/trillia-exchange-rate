import { useState } from 'react';
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { getHistory } from '../api/rates';
import type { ExchangeRate } from '../types';

const navy = '#002060';
const gold = '#F7B52C';

function formatDateShort(iso: string) {
  return new Date(iso).toLocaleDateString('pt-BR', { day: '2-digit', month: '2-digit' });
}

function formatDateFull(iso: string) {
  return new Date(iso).toLocaleString('pt-BR');
}

interface TooltipEntry { value?: number }
interface ChartTooltipProps { active?: boolean; payload?: TooltipEntry[]; label?: unknown }

function ChartTooltip({ active, payload, label }: ChartTooltipProps) {
  if (!active || !payload?.length) return null;
  return (
    <div style={{ background: '#fff', border: '1px solid #e0e0e0', padding: '10px 14px', borderRadius: '6px', fontSize: '13px' }}>
      <p style={{ margin: '0 0 6px', color: '#666' }}>{label ? formatDateFull(String(label)) : ''}</p>
      <p style={{ margin: 0, color: navy, fontWeight: 'bold' }}>
        Cotação: R$ {Number(payload[0]?.value ?? 0).toFixed(4).replace('.', ',')}
      </p>
    </div>
  );
}

export function HistorySection() {
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');
  const [history, setHistory] = useState<ExchangeRate[]>([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  const handleSearch = async () => {
    if (!startDate || !endDate) {
      setError('Preencha as duas datas antes de buscar.');
      return;
    }
    if (startDate > endDate) {
      setError('A data inicial não pode ser posterior à data final.');
      return;
    }

    setLoading(true);
    setError(null);
    setHistory([]);

    try {
      const data = await getHistory(startDate, endDate);
      if (data.length === 0) {
        setError('Nenhuma cotação encontrada para o período selecionado.');
      } else {
        setHistory(data);
      }
    } catch {
      setError('Erro ao buscar histórico. Verifique se o backend está rodando.');
    } finally {
      setLoading(false);
    }
  };

  const inputStyle: React.CSSProperties = {
    padding: '10px',
    borderRadius: '6px',
    border: '1px solid rgba(0,0,0,0.15)',
    backgroundColor: '#fff',
    color: '#333333',
    colorScheme: 'light',
    fontSize: '14px',
    width: '150px',
  };

  const labelStyle: React.CSSProperties = {
    display: 'block',
    fontSize: '14px',
    marginBottom: '8px',
    color: '#333333',
    fontWeight: 'bold',
  };

  return (
    <div style={{
      border: '1px solid rgba(0,0,0,0.1)',
      padding: '25px',
      borderRadius: '12px',
      backgroundColor: '#fff',
      boxShadow: '0 2px 4px rgba(0,0,0,0.05)',
    }}>
      <h2 style={{ marginTop: 0, color: navy, fontSize: '22px', marginBottom: '25px' }}>
        Histórico de Cotações
      </h2>

      {/* Date range form */}
      <div style={{ display: 'flex', gap: '20px', marginBottom: '20px', alignItems: 'flex-end', flexWrap: 'wrap' }}>
        <div>
          <label style={labelStyle}>Data Inicial:</label>
          <input
            type="date"
            value={startDate}
            onChange={(e) => setStartDate(e.target.value)}
            style={inputStyle}
          />
        </div>
        <div>
          <label style={labelStyle}>Data Final:</label>
          <input
            type="date"
            value={endDate}
            onChange={(e) => setEndDate(e.target.value)}
            style={inputStyle}
          />
        </div>
        <button
          onClick={handleSearch}
          disabled={loading}
          style={{
            padding: '10px 20px',
            backgroundColor: navy,
            color: gold,
            border: `1px solid ${gold}`,
            borderRadius: '6px',
            cursor: loading ? 'not-allowed' : 'pointer',
            fontWeight: 'bold',
            fontSize: '14px',
            textTransform: 'uppercase',
            opacity: loading ? 0.6 : 1,
            transition: 'opacity 0.2s',
          }}
        >
          {loading ? 'Buscando...' : 'Buscar Histórico'}
        </button>
      </div>

      {/* Inline error/empty feedback */}
      {error && (
        <div style={{
          padding: '12px 16px',
          borderRadius: '6px',
          backgroundColor: '#fdf2f2',
          border: '1px solid #e74c3c',
          color: '#c0392b',
          fontSize: '14px',
          marginBottom: '20px',
        }}>
          {error}
        </div>
      )}

      {/* Line chart */}
      {history.length > 0 && (
        <>
          <div style={{ marginBottom: '24px' }}>
            <ResponsiveContainer width="100%" height={220}>
              <LineChart data={history} margin={{ top: 8, right: 16, left: 0, bottom: 8 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="rgba(0,0,0,0.07)" />
                <XAxis
                  dataKey="timestamp"
                  tickFormatter={formatDateShort}
                  tick={{ fontSize: 11, fill: '#666' }}
                  interval="preserveStartEnd"
                />
                <YAxis
                  domain={['auto', 'auto']}
                  tickFormatter={(v: number) => `R$${v.toFixed(2)}`}
                  tick={{ fontSize: 11, fill: '#666' }}
                  width={70}
                />
                <Tooltip content={<ChartTooltip />} />
                <Line
                  type="monotone"
                  dataKey="bid"
                  stroke={navy}
                  strokeWidth={2}
                  dot={history.length <= 30}
                  activeDot={{ r: 5, fill: gold }}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>

          {/* Results table */}
          <div style={{ overflowX: 'auto' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '14px' }}>
              <thead>
                <tr style={{ textAlign: 'left' }}>
                  {['Moeda', 'Par', 'Valor (R$)', 'Data e Hora'].map((h) => (
                    <th key={h} style={{
                      padding: '12px',
                      borderBottom: `2px solid ${navy}`,
                      color: navy,
                      fontWeight: 'bold',
                    }}>{h}</th>
                  ))}
                </tr>
              </thead>
              <tbody>
                {history.map((rate, index) => (
                  <tr key={rate.id} style={{
                    backgroundColor: index % 2 === 0 ? '#F5F5F5' : '#fff',
                    borderBottom: '1px solid rgba(0,0,0,0.05)',
                  }}>
                    <td style={{ padding: '12px' }}>{rate.code}</td>
                    <td style={{ padding: '12px' }}>{rate.code}/{rate.codein}</td>
                    <td style={{ padding: '12px', color: '#27ae60', fontWeight: 'bold', fontSize: '16px' }}>
                      R$ {Number(rate.bid).toFixed(4).replace('.', ',')}
                    </td>
                    <td style={{ padding: '12px', color: '#666666' }}>
                      {formatDateFull(rate.timestamp)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}
    </div>
  );
}
