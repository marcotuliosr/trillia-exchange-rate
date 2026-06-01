import { useState, useEffect } from 'react';
import { getLatestRate } from '../api/rates';
import type { ExchangeRate } from '../types';

export function useLatestRate(intervalMs = 30_000) {
  const [rate, setRate] = useState<ExchangeRate | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [lastUpdated, setLastUpdated] = useState<Date | null>(null);

  useEffect(() => {
    let cancelled = false;

    const load = async () => {
      try {
        setError(null);
        const data = await getLatestRate();
        if (!cancelled) {
          setRate(data);
          setLastUpdated(new Date());
        }
      } catch {
        if (!cancelled)
          setError('Backend inacessível. Verifique se o servidor está na porta 8080.');
      } finally {
        if (!cancelled) setLoading(false);
      }
    };

    load();
    const id = setInterval(load, intervalMs);
    return () => {
      cancelled = true;
      clearInterval(id);
    };
  }, [intervalMs]);

  return { rate, loading, error, lastUpdated };
}
