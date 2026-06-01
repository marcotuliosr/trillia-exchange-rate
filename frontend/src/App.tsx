import { LatestRateCard } from './components/LatestRateCard';
import { HistorySection } from './components/HistorySection';

export default function App() {
  return (
    <div style={{
      fontFamily: '"Helvetica Neue", Arial, sans-serif',
      padding: '30px',
      maxWidth: '880px',
      margin: '0 auto',
      backgroundColor: '#FFFFFF',
      minHeight: '100vh',
      color: '#333333',
    }}>
      {/* Header */}
      <div style={{
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        marginBottom: '30px',
        borderBottom: '2px solid #F7B52C',
        paddingBottom: '15px',
      }}>
        <h1 style={{ margin: 0, fontSize: '28px', color: '#002060' }}>Monitor de Câmbio</h1>
        <div style={{
          width: '100px',
          height: '40px',
          backgroundColor: '#002060',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          color: '#FFFFFF',
          fontWeight: 'bold',
          fontSize: '12px',
          borderRadius: '4px',
        }}>
          TRÍLLIA
        </div>
      </div>

      {/* Latest rate */}
      <div style={{ marginBottom: '40px', display: 'flex', justifyContent: 'center' }}>
        <LatestRateCard />
      </div>

      {/* History */}
      <HistorySection />
    </div>
  );
}
