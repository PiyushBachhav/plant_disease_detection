import { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { diagnosisAPI } from '../api/axios';
import { useAuth } from '../context/AuthContext';
import StatusChip from '../components/StatusChip';

export default function DiagnosisDetailPage() {
  const { id } = useParams();
  const { isAdmin, user } = useAuth();
  const navigate = useNavigate();
  const [diagnosis, setDiagnosis] = useState(null);
  const [loading, setLoading] = useState(true);
  const [selectedImg, setSelectedImg] = useState(0);

  // Admin form state
  const [remedy, setRemedy] = useState('');
  const [notes, setNotes] = useState('');
  const [workerId, setWorkerId] = useState('');
  const [taskAction, setTaskAction] = useState('');
  const [taskDesc, setTaskDesc] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const [msg, setMsg] = useState('');

  useEffect(() => { loadDiagnosis(); }, [id]);

  const loadDiagnosis = async () => {
    try {
      const res = await diagnosisAPI.getById(id);
      if (res.data?.data) {
        const d = res.data.data;
        setDiagnosis(d);
        setRemedy(d.treatmentPlan?.remedyText || '');
        setNotes(d.treatmentPlan?.adminNotes || '');
      }
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const handleApprove = async (reject = false) => {
    setSubmitting(true);
    setMsg('');
    try {
      await diagnosisAPI.approve(id, { adminNotes: notes, editedRemedy: remedy, reject });
      setMsg(reject ? 'Diagnosis rejected' : 'Diagnosis approved');
      loadDiagnosis();
    } catch (e) {
      setMsg(e.response?.data?.message || 'Action failed');
    } finally { setSubmitting(false); }
  };

  const handleAssign = async () => {
    if (!workerId || !taskAction) { setMsg('Worker ID and action are required'); return; }
    setSubmitting(true);
    setMsg('');
    try {
      await diagnosisAPI.assign(id, { workerId: Number(workerId), action: taskAction, description: taskDesc });
      setMsg('Task assigned successfully');
      setTaskAction('');
      setTaskDesc('');
      loadDiagnosis();
    } catch (e) {
      setMsg(e.response?.data?.message || 'Failed to assign task');
    } finally { setSubmitting(false); }
  };

  if (loading) {
    return (
      <div className="flex items-center justify-center h-64">
        <span className="material-symbols-outlined text-[32px] text-primary animate-spin">progress_activity</span>
      </div>
    );
  }

  if (!diagnosis) {
    return (
      <div className="text-center py-16 text-on-surface-variant">
        <span className="material-symbols-outlined text-[48px] opacity-30 block mb-2">error_outline</span>
        <p>Diagnosis not found</p>
      </div>
    );
  }

  const d = diagnosis;
  const plan = d.treatmentPlan;
  const images = d.imageUrls || [];
  let top3 = [];
  try { top3 = JSON.parse(d.top3Predictions || '[]'); } catch {}

  return (
    <div>
      {/* Breadcrumb + Header */}
      <div className="flex justify-between items-end mb-6">
        <div>
          <div className="flex items-center gap-1.5 text-secondary text-[12px] font-semibold mb-1">
            <button onClick={() => navigate('/diagnoses')} className="hover:text-primary cursor-pointer">Diagnoses</button>
            <span className="material-symbols-outlined text-[14px]">chevron_right</span>
            <span className="text-on-surface">Diag-#{d.diagnosisId}</span>
          </div>
          <h1 className="text-[24px] font-semibold text-on-surface leading-[1.3]">
            Diagnostic Review: {d.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}
          </h1>
        </div>
        {isAdmin && d.status === 'PENDING_REVIEW' && (
          <div className="flex gap-2">
            <button
              onClick={() => handleApprove(true)} disabled={submitting}
              className="px-4 py-2 border border-outline-variant bg-surface-container-lowest text-error rounded-lg text-[12px] font-semibold hover:bg-error-container transition-colors disabled:opacity-60 cursor-pointer"
            >
              Reject
            </button>
            <button
              onClick={() => handleApprove(false)} disabled={submitting}
              className="px-6 py-2 bg-primary text-on-primary rounded-lg text-[12px] font-semibold hover:bg-on-primary-fixed-variant transition-colors shadow-sm disabled:opacity-60 cursor-pointer"
            >
              {submitting ? 'Processing...' : 'Approve Diagnostic'}
            </button>
          </div>
        )}
      </div>

      {msg && (
        <div className={`mb-4 px-4 py-3 rounded-lg text-[13px] flex items-center gap-2 ${msg.includes('fail') || msg.includes('required') ? 'bg-error-container text-on-error-container' : 'bg-surface-container text-primary'}`}>
          <span className="material-symbols-outlined text-[18px]">{msg.includes('fail') || msg.includes('required') ? 'error' : 'check_circle'}</span>
          {msg}
        </div>
      )}

      {/* Split View */}
      <div className="grid grid-cols-1 lg:grid-cols-12 gap-4 min-h-[600px]">
        {/* Left: Image */}
        <div className="lg:col-span-7 bg-surface-container-lowest rounded-xl border border-outline-variant overflow-hidden flex flex-col">
          <div className="p-2.5 border-b border-outline-variant bg-surface flex justify-between items-center">
            <div className="flex items-center gap-2">
              <span className="material-symbols-outlined text-secondary text-[20px]">image</span>
              <span className="text-[12px] font-semibold text-secondary">Uploaded Evidence ({images.length} Image{images.length !== 1 ? 's' : ''})</span>
            </div>
          </div>
          <div className="flex-1 bg-surface-container-low relative p-4 flex items-center justify-center">
            {images.length > 0 ? (
              <div className="relative w-full h-full max-h-[500px] rounded-lg overflow-hidden border border-outline-variant/50 shadow-sm">
                <img src={images[selectedImg]} alt="Diagnosis" className="w-full h-full object-contain bg-white" />
              </div>
            ) : (
              <div className="text-center text-on-surface-variant">
                <span className="material-symbols-outlined text-[48px] opacity-30">image</span>
                <p className="text-[13px] mt-2">No images uploaded</p>
              </div>
            )}
          </div>
          {images.length > 1 && (
            <div className="p-2 border-t border-outline-variant bg-surface flex gap-2 overflow-x-auto">
              {images.map((url, i) => (
                <button
                  key={i} onClick={() => setSelectedImg(i)}
                  className={`w-16 h-16 rounded-md overflow-hidden shrink-0 border-2 cursor-pointer transition-opacity ${i === selectedImg ? 'border-primary' : 'border-outline-variant opacity-60 hover:opacity-100'}`}
                >
                  <img src={url} alt="" className="w-full h-full object-cover" />
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Right: Details */}
        <div className="lg:col-span-5 flex flex-col gap-4">
          {/* AI Prediction Card */}
          <div className="bg-surface-container-lowest rounded-xl border border-outline-variant p-4 shadow-sm">
            <div className="flex justify-between items-start mb-4">
              <div>
                <h3 className="text-[16px] font-semibold text-on-surface mb-0.5">AI Prediction</h3>
                <p className="text-[13px] text-secondary">Model: PlantVillage CNN</p>
              </div>
              <StatusChip status={d.status} />
            </div>
            <div className="space-y-3">
              {/* Primary prediction */}
              <div>
                <div className="flex justify-between text-[12px] font-semibold mb-1">
                  <span className="text-on-surface">Primary: {d.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}</span>
                  <span className="text-primary font-bold">{d.confidenceScore?.toFixed(1)}%</span>
                </div>
                <div className="w-full bg-surface-container-highest rounded-full h-2 overflow-hidden">
                  <div className="bg-primary h-2 rounded-full transition-all duration-700" style={{ width: `${d.confidenceScore}%` }} />
                </div>
              </div>
              {/* Top 3 */}
              {top3.slice(1, 3).map((pred, i) => (
                <div key={i}>
                  <div className="flex justify-between text-[11px] font-medium mb-1">
                    <span className="text-secondary">{pred.disease?.replace(/___/g, ' — ').replace(/_/g, ' ')}</span>
                    <span className="text-secondary">{pred.confidence?.toFixed(1)}%</span>
                  </div>
                  <div className="w-full bg-surface-container-highest rounded-full h-1.5 overflow-hidden">
                    <div className="bg-secondary h-1.5 rounded-full" style={{ width: `${pred.confidence}%` }} />
                  </div>
                </div>
              ))}
            </div>
            {/* Meta info */}
            <div className="mt-4 pt-3 border-t border-outline-variant grid grid-cols-2 gap-2 text-[12px]">
              <div><span className="text-secondary">Detected by:</span> <span className="font-medium text-on-surface">{d.detectedByName}</span></div>
              <div><span className="text-secondary">Section:</span> <span className="font-medium text-on-surface">{d.sectionName || 'N/A'}</span></div>
              <div><span className="text-secondary">Created:</span> <span className="font-medium text-on-surface">{d.createdAt ? new Date(d.createdAt).toLocaleDateString() : 'N/A'}</span></div>
              <div><span className="text-secondary">Plant ID:</span> <span className="font-medium text-on-surface">#{d.plantId || 'N/A'}</span></div>
            </div>
          </div>

          {/* Admin Review Form */}
          {isAdmin && (
            <div className="bg-surface-container-lowest rounded-xl border border-outline-variant p-4 shadow-sm flex-1 flex flex-col">
              <h3 className="text-[16px] font-semibold text-on-surface mb-4">Review Details</h3>
              <div className="space-y-4 flex-1">
                {/* Remedy */}
                <div>
                  <label className="block text-[12px] font-semibold text-secondary mb-1">Remediation Plan</label>
                  <textarea
                    value={remedy} onChange={(e) => setRemedy(e.target.value)}
                    className="w-full h-28 p-3 bg-surface border border-outline-variant rounded-lg text-[13px] text-on-surface resize-none"
                    placeholder="Auto-generated remedy text..."
                  />
                </div>
                {/* Notes */}
                <div>
                  <label className="block text-[12px] font-semibold text-secondary mb-1">Admin Notes</label>
                  <input
                    type="text" value={notes} onChange={(e) => setNotes(e.target.value)}
                    className="w-full p-3 bg-surface border border-outline-variant rounded-lg text-[13px] text-on-surface"
                    placeholder="Add notes for the record..."
                  />
                </div>

                {/* Assign Task — only show if approved */}
                {d.status === 'APPROVED' && (
                  <div className="pt-3 border-t border-outline-variant">
                    <h4 className="text-[14px] font-semibold text-on-surface mb-3">Assign Task</h4>
                    <div className="space-y-3">
                      <div>
                        <label className="block text-[12px] font-semibold text-secondary mb-1">Worker ID</label>
                        <input
                          type="number" value={workerId} onChange={(e) => setWorkerId(e.target.value)}
                          className="w-full p-2.5 bg-surface border border-outline-variant rounded-lg text-[13px] text-on-surface"
                          placeholder="e.g. 2"
                        />
                      </div>
                      <div>
                        <label className="block text-[12px] font-semibold text-secondary mb-1">Action</label>
                        <input
                          type="text" value={taskAction} onChange={(e) => setTaskAction(e.target.value)}
                          className="w-full p-2.5 bg-surface border border-outline-variant rounded-lg text-[13px] text-on-surface"
                          placeholder="e.g. Apply fungicide"
                        />
                      </div>
                      <div>
                        <label className="block text-[12px] font-semibold text-secondary mb-1">Description</label>
                        <input
                          type="text" value={taskDesc} onChange={(e) => setTaskDesc(e.target.value)}
                          className="w-full p-2.5 bg-surface border border-outline-variant rounded-lg text-[13px] text-on-surface"
                          placeholder="Detailed instructions..."
                        />
                      </div>
                      <button
                        onClick={handleAssign} disabled={submitting}
                        className="w-full bg-secondary text-on-secondary text-[12px] font-semibold py-2.5 rounded-lg hover:opacity-90 transition-opacity disabled:opacity-60 cursor-pointer"
                      >
                        Assign Task to Worker
                      </button>
                    </div>
                  </div>
                )}

                {/* Existing tasks */}
                {plan?.tasks?.length > 0 && (
                  <div className="pt-3 border-t border-outline-variant">
                    <h4 className="text-[14px] font-semibold text-on-surface mb-2">Assigned Tasks</h4>
                    <div className="space-y-2">
                      {plan.tasks.map((t) => (
                        <div key={t.taskId} className="flex items-center justify-between p-2.5 bg-surface-container-low rounded-lg">
                          <div>
                            <p className="text-[13px] font-medium text-on-surface">{t.action}</p>
                            <p className="text-[11px] text-secondary">{t.assignedToName} · {t.scheduledTime ? new Date(t.scheduledTime).toLocaleDateString() : 'No date'}</p>
                          </div>
                          <StatusChip status={t.status} />
                        </div>
                      ))}
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}

          {/* Treatment plan for non-admin */}
          {!isAdmin && plan && (
            <div className="bg-surface-container-lowest rounded-xl border border-outline-variant p-4 shadow-sm">
              <h3 className="text-[16px] font-semibold text-on-surface mb-3">Treatment Plan</h3>
              <div className="p-3 bg-surface-container-low rounded-lg">
                <p className="text-[13px] text-on-surface leading-relaxed">{plan.remedyText}</p>
              </div>
              {plan.adminNotes && (
                <div className="mt-3 p-3 bg-secondary-container rounded-lg">
                  <p className="text-[11px] font-semibold text-on-secondary-container uppercase tracking-wider mb-1">Admin Notes</p>
                  <p className="text-[13px] text-on-secondary-container">{plan.adminNotes}</p>
                </div>
              )}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
