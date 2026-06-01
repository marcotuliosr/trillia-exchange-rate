import type { ExchangeRate } from '../types';

const BASE_URL = import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080';

export async function getLatestRate(): Promise<ExchangeRate> {
  const response = await fetch(`${BASE_URL}/rates/latest`);
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return response.json();
}

export async function getHistory(startDate: string, endDate: string): Promise<ExchangeRate[]> {
  const response = await fetch(
    `${BASE_URL}/rates/history?start_date=${startDate}&end_date=${endDate}`
  );
  if (!response.ok) throw new Error(`HTTP ${response.status}`);
  return response.json();
}
