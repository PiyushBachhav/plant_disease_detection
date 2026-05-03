import { useState, useEffect } from 'react';
import { taskAPI } from '../api/axios';
import StatusChip from '../components/StatusChip';
import { useAuth } from '../context/AuthContext';
import { useNavigate } from 'react-router-dom';

export default function TasksPage() {
  const [tasks, setTasks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const { isAdmin } = useAuth();
  const navigate = useNavigate();

  useEffect(() => { loadTasks(); }, []);

  const loadTasks = async () => {
    try {
      const res = await taskAPI.getAll();
      if (res.data?.data) setTasks(res.data.data);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const handleStatusUpdate = async (id, status) => {
    try {
      await taskAPI.updateStatus(id, status);
      loadTasks();
    } catch (e) {
      alert('Failed to update status');
    }
  };

  const filtered = filter === 'ALL' ? tasks : tasks.filter(t => t.status === filter);
  const statuses = ['ALL', 'PENDING', 'IN_PROGRESS', 'COMPLETED'];

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <span className="material-symbols-outlined text-[32px] text-primary animate-spin">progress_activity</span>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-full">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
        <div>
          <h1 className="text-[20px] font-semibold text-on-surface leading-[1.4]">Treatment Tasks</h1>
          <p className="text-[13px] text-on-surface-variant">Manage and execute disease remediation tasks.</p>
        </div>
        <div className="flex items-center gap-2">
          {statuses.map(s => (
            <button
              key={s}
              onClick={() => setFilter(s)}
              className={`px-3 py-1.5 text-[12px] font-semibold rounded-md border transition-colors cursor-pointer ${
                filter === s
                  ? 'bg-primary text-on-primary border-primary'
                  : 'bg-surface-container-lowest border-outline-variant text-on-surface hover:bg-surface-container-low'
              }`}
            >
              {s === 'ALL' ? 'All Tasks' : s.replace('_', ' ').toLowerCase().replace(/\b\w/g, c => c.toUpperCase())}
            </button>
          ))}
        </div>
      </div>

      <div className="bg-surface-container-lowest border border-outline-variant rounded-xl overflow-hidden flex-1 flex flex-col shadow-sm">
        <div className="overflow-x-auto flex-1">
          <table className="w-full text-left border-collapse whitespace-nowrap">
            <thead className="bg-surface-container sticky top-0 z-10">
              <tr>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-16">ID</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Action</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Section & Disease</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-32">Assigned To</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-32">Status</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider w-32 text-center">Actions</th>
              </tr>
            </thead>
            <tbody className="text-[13px] text-on-surface divide-y divide-outline-variant/60">
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={6} className="text-center py-16 text-on-surface-variant">
                    <span className="material-symbols-outlined text-[40px] opacity-30 block mb-2">assignment_turned_in</span>
                    <p className="text-[14px] font-medium">No tasks found</p>
                  </td>
                </tr>
              ) : (
                filtered.map((t) => (
                  <tr key={t.taskId} className="hover:bg-surface-container-low transition-colors group">
                    <td className="table-cell-padding py-3 border-r border-outline-variant/30 font-medium text-on-surface-variant">
                      #{t.taskId}
                    </td>
                    <td className="table-cell-padding py-3 border-r border-outline-variant/30">
                      <div>
                        <p className="font-semibold">{t.action}</p>
                        <p className="text-[11px] text-on-surface-variant">{t.description}</p>
                      </div>
                    </td>
                    <td className="table-cell-padding py-3 border-r border-outline-variant/30">
                      <div>
                        <p className="font-medium">{t.sectionName || 'N/A'}</p>
                        <p className="text-[11px] text-on-surface-variant">{t.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}</p>
                      </div>
                    </td>
                    <td className="table-cell-padding py-3 border-r border-outline-variant/30">
                      <div className="flex items-center gap-2">
                        <div className="w-6 h-6 rounded-full bg-secondary-container text-on-secondary-container flex items-center justify-center text-[10px] font-bold">
                          {t.assignedToName?.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase()}
                        </div>
                        <span className="text-on-surface-variant">{t.assignedToName}</span>
                      </div>
                    </td>
                    <td className="table-cell-padding py-3 border-r border-outline-variant/30">
                      <StatusChip status={t.status} />
                    </td>
                    <td className="table-cell-padding py-3 text-center">
                      <div className="flex items-center justify-center gap-1">
                        {t.status === 'PENDING' && (
                          <button
                            onClick={() => handleStatusUpdate(t.taskId, 'IN_PROGRESS')}
                            className="px-2 py-1 bg-secondary text-on-secondary text-[11px] font-semibold rounded hover:opacity-90 cursor-pointer"
                          >
                            Start
                          </button>
                        )}
                        {t.status === 'IN_PROGRESS' && (
                          <button
                            onClick={() => handleStatusUpdate(t.taskId, 'COMPLETED')}
                            className="px-2 py-1 bg-primary text-on-primary text-[11px] font-semibold rounded hover:opacity-90 cursor-pointer"
                          >
                            Complete
                          </button>
                        )}
                        <button
                          onClick={() => navigate(`/diagnoses/${t.diagnosisId}`)}
                          className="p-1 rounded hover:bg-surface-container text-on-surface-variant hover:text-primary cursor-pointer"
                          title="View Diagnosis"
                        >
                          <span className="material-symbols-outlined text-[18px]">visibility</span>
                        </button>
                      </div>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
        <div className="bg-surface-container-lowest border-t border-outline-variant p-2 flex items-center justify-between text-[12px] text-on-surface-variant px-3">
          <span>{filtered.length} tasks matching filters</span>
        </div>
      </div>
    </div>
  );
}
