import { useState, useEffect } from 'react';
import { dashboardAPI, diagnosisAPI } from '../api/axios';
import StatCard from '../components/StatCard';
import StatusChip from '../components/StatusChip';
import { useNavigate } from 'react-router-dom';

export default function DashboardPage() {
  const [summary, setSummary] = useState(null);
  const [trends, setTrends] = useState([]);
  const [recentDiagnoses, setRecentDiagnoses] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [sumRes, trendRes, diagRes] = await Promise.all([
        dashboardAPI.getSummary().catch(() => null),
        dashboardAPI.getDiseaseTrends().catch(() => null),
        diagnosisAPI.getAll().catch(() => null),
      ]);
      if (sumRes?.data?.data) setSummary(sumRes.data.data);
      if (trendRes?.data?.data) setTrends(trendRes.data.data);
      if (diagRes?.data?.data) setRecentDiagnoses(diagRes.data.data.slice(0, 5));
    } catch (e) {
      console.error('Dashboard load error:', e);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <span className="material-symbols-outlined text-[32px] text-primary animate-spin">progress_activity</span>
      </div>
    );
  }

  return (
    <div>
      {/* Header */}
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-[24px] font-semibold text-on-surface leading-[1.3]">Dashboard Overview</h1>
      </div>

      {/* Summary Cards */}
      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
        <StatCard
          label="Total Diagnoses"
          value={summary?.totalDiagnoses ?? 0}
          icon="biotech"
          iconBg="bg-surface-container"
          iconColor="text-primary"
          subtitle="All records"
        />
        <StatCard
          label="Pending Approvals"
          value={summary?.pendingApprovals ?? 0}
          icon="hourglass_empty"
          iconBg="bg-amber-light"
          iconColor="text-amber-dark"
          subtitle="In review queue"
        />
        <StatCard
          label="Active Tasks"
          value={summary?.totalActiveTasks ?? 0}
          icon="assignment"
          iconBg="bg-secondary-container"
          iconColor="text-on-secondary-container"
          subtitle={`${summary?.completedTasks ?? 0} completed`}
        />
        <StatCard
          label="Total Plants"
          value={summary?.totalPlants ?? 0}
          icon="potted_plant"
          iconBg="bg-surface-container"
          iconColor="text-primary"
          subtitle={`${summary?.totalSections ?? 0} sections`}
        />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        {/* Disease Trends */}
        <div className="lg:col-span-2 bg-surface-container-lowest border border-outline-variant rounded-xl p-4">
          <div className="flex items-center justify-between mb-4 border-b border-outline-variant pb-3">
            <h2 className="text-[20px] font-semibold text-on-surface leading-[1.4]">Disease Detection Trends</h2>
          </div>
          {trends.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-48 text-on-surface-variant">
              <span className="material-symbols-outlined text-[32px] mb-2 opacity-40">bar_chart</span>
              <p className="text-[13px]">No disease data yet. Upload your first diagnosis to see trends.</p>
            </div>
          ) : (
            <div className="space-y-3">
              {trends.slice(0, 8).map((t, i) => (
                <div key={i} className="flex items-center gap-3">
                  <span className="text-[13px] text-on-surface w-48 truncate font-medium">
                    {t.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}
                  </span>
                  <div className="flex-1 bg-surface-container-highest rounded-full h-2 overflow-hidden">
                    <div
                      className="h-2 rounded-full transition-all duration-700"
                      style={{
                        width: `${Math.min((t.count / (trends[0]?.count || 1)) * 100, 100)}%`,
                        backgroundColor: i === 0 ? 'var(--color-primary)' : i === 1 ? 'var(--color-tertiary)' : 'var(--color-secondary)',
                      }}
                    />
                  </div>
                  <span className="text-[12px] font-semibold text-on-surface-variant w-8 text-right">{t.count}</span>
                </div>
              ))}
            </div>
          )}
        </div>

        {/* Recent Diagnoses */}
        <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-4">
          <div className="flex items-center justify-between mb-4 border-b border-outline-variant pb-3">
            <h2 className="text-[16px] font-semibold text-on-surface leading-[1.5]">Recent Diagnoses</h2>
            <button
              onClick={() => navigate('/diagnoses')}
              className="text-[11px] font-semibold text-primary hover:text-on-primary-fixed-variant cursor-pointer"
            >
              View All →
            </button>
          </div>
          {recentDiagnoses.length === 0 ? (
            <div className="flex flex-col items-center justify-center h-36 text-on-surface-variant">
              <span className="material-symbols-outlined text-[28px] mb-2 opacity-40">biotech</span>
              <p className="text-[13px]">No diagnoses yet</p>
            </div>
          ) : (
            <div className="space-y-2">
              {recentDiagnoses.map((d) => (
                <button
                  key={d.diagnosisId}
                  onClick={() => navigate(`/diagnoses/${d.diagnosisId}`)}
                  className="w-full flex items-center gap-3 p-2 rounded-lg hover:bg-surface-container-low transition-colors text-left cursor-pointer"
                >
                  <div className="w-8 h-8 rounded-md bg-surface-container border border-outline-variant/50 overflow-hidden shrink-0 flex items-center justify-center">
                    {d.imageUrls?.[0] ? (
                      <img src={d.imageUrls[0]} alt="" className="w-full h-full object-cover" />
                    ) : (
                      <span className="material-symbols-outlined text-[16px] text-outline">image</span>
                    )}
                  </div>
                  <div className="flex-1 min-w-0">
                    <p className="text-[13px] font-medium text-on-surface truncate">
                      {d.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}
                    </p>
                    <p className="text-[11px] text-on-surface-variant">
                      {d.confidenceScore?.toFixed(1)}% · {d.detectedByName}
                    </p>
                  </div>
                  <StatusChip status={d.status} />
                </button>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
