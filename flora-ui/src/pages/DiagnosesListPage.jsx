import { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import { diagnosisAPI } from '../api/axios';
import StatusChip from '../components/StatusChip';

export default function DiagnosesListPage() {
  const [diagnoses, setDiagnoses] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const navigate = useNavigate();

  useEffect(() => { loadDiagnoses(); }, []);

  const loadDiagnoses = async () => {
    try {
      const res = await diagnosisAPI.getAll();
      if (res.data?.data) setDiagnoses(res.data.data);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const filtered = filter === 'ALL' ? diagnoses : diagnoses.filter(d => d.status === filter);
  const filters = ['ALL', 'PENDING_REVIEW', 'APPROVED', 'REJECTED'];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <span className="material-symbols-outlined text-[32px] text-primary animate-spin">progress_activity</span>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-full">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
        <div>
          <h1 className="text-[20px] font-semibold text-on-surface leading-[1.4]">Diagnoses</h1>
          <p className="text-[13px] text-on-surface-variant">Track diagnostic status across all greenhouse sections.</p>
        </div>
        <div className="flex items-center gap-2">
          {filters.map(f => (
            <button
              key={f}
              onClick={() => setFilter(f)}
              className={`px-3 py-1.5 text-[12px] font-semibold rounded-md border transition-colors cursor-pointer ${
                filter === f
                  ? 'bg-primary text-on-primary border-primary'
                  : 'bg-surface-container-lowest border-outline-variant text-on-surface hover:bg-surface-container-low'
              }`}
            >
              {f === 'ALL' ? 'All' : f.replace('_', ' ').replace('PENDING REVIEW', 'Pending').replace('APPROVED', 'Approved').replace('REJECTED', 'Rejected')}
            </button>
          ))}
          <div className="w-px h-6 bg-outline-variant mx-1"></div>
          <button
            onClick={() => navigate('/diagnoses/new')}
            className="px-4 py-1.5 bg-primary text-on-primary text-[12px] font-semibold rounded-md flex items-center gap-1.5 hover:bg-on-primary-fixed-variant transition-colors shadow-sm cursor-pointer"
          >
            <span className="material-symbols-outlined text-[16px]">add</span>
            New
          </button>
        </div>
      </div>

      {/* Table */}
      <div className="bg-surface-container-lowest border border-outline-variant rounded-xl overflow-hidden flex-1 flex flex-col shadow-sm">
        <div className="overflow-x-auto flex-1">
          <table className="w-full text-left border-collapse whitespace-nowrap min-w-[800px]">
            <thead className="bg-surface-container sticky top-0 z-10">
              <tr>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-16">ID</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Disease</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-24">Confidence</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-32">Section</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-36">Detected By</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-32">Status</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider w-12 text-center"></th>
              </tr>
            </thead>
            <tbody className="text-[13px] text-on-surface divide-y divide-outline-variant/60">
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={7} className="text-center py-16 text-on-surface-variant">
                    <span className="material-symbols-outlined text-[40px] opacity-30 block mb-2">biotech</span>
                    <p className="text-[14px] font-medium">No diagnoses found</p>
                    <p className="text-[12px]">Upload a plant image to run the first diagnostic</p>
                  </td>
                </tr>
              ) : (
                filtered.map((d) => (
                  <tr
                    key={d.diagnosisId}
                    onClick={() => navigate(`/diagnoses/${d.diagnosisId}`)}
                    className="table-row-tight hover:bg-surface-container-low transition-colors cursor-pointer group"
                  >
                    <td className="table-cell-padding border-r border-outline-variant/30 font-medium text-on-surface-variant">
                      #{d.diagnosisId}
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      <div className="flex items-center gap-2">
                        <div className="w-7 h-7 rounded-sm overflow-hidden border border-outline-variant/50 bg-surface-container shrink-0 flex items-center justify-center">
                          {d.imageUrls?.[0] ? (
                            <img src={d.imageUrls[0]} alt="" className="w-full h-full object-cover" />
                          ) : (
                            <span className="material-symbols-outlined text-[14px] text-outline-variant">image</span>
                          )}
                        </div>
                        <span className="font-medium truncate max-w-[200px]">
                          {d.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}
                        </span>
                      </div>
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      <div className="flex items-center gap-1.5">
                        <div className="w-12 h-1.5 bg-surface-container-highest rounded-full overflow-hidden">
                          <div
                            className="h-full rounded-full"
                            style={{
                              width: `${d.confidenceScore || 0}%`,
                              backgroundColor: d.confidenceScore > 80 ? 'var(--color-error)' : d.confidenceScore > 50 ? 'var(--color-secondary)' : 'var(--color-outline)',
                            }}
                          />
                        </div>
                        <span className="text-[11px] text-on-surface-variant font-medium">{d.confidenceScore?.toFixed(0)}%</span>
                      </div>
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      {d.sectionName ? (
                        <span className="inline-flex items-center px-2 py-0.5 rounded-sm bg-surface-container-high text-on-surface-variant text-[11px] font-medium border border-outline-variant/30">
                          {d.sectionName}
                        </span>
                      ) : (
                        <span className="text-[12px] text-on-surface-variant italic">N/A</span>
                      )}
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      <div className="flex items-center gap-2">
                        <div className="w-5 h-5 rounded-full bg-primary-container text-on-primary-container flex items-center justify-center text-[9px] font-bold">
                          {d.detectedByName?.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase()}
                        </div>
                        <span className="text-on-surface-variant text-[12px]">{d.detectedByName}</span>
                      </div>
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      <StatusChip status={d.status} />
                    </td>
                    <td className="table-cell-padding text-center">
                      <button className="text-on-surface-variant hover:text-on-surface opacity-0 group-hover:opacity-100 transition-opacity p-0.5 rounded hover:bg-surface-container cursor-pointer">
                        <span className="material-symbols-outlined text-[18px]">chevron_right</span>
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
        {/* Footer */}
        <div className="bg-surface-container-lowest border-t border-outline-variant p-2 flex items-center justify-between text-[12px] text-on-surface-variant px-3">
          <span>Showing {filtered.length} of {diagnoses.length} diagnoses</span>
        </div>
      </div>
    </div>
  );
}
