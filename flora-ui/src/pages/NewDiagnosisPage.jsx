import { useState, useEffect, useCallback } from 'react';
import { useNavigate } from 'react-router-dom';
import { diagnosisAPI, sectionAPI, plantAPI } from '../api/axios';
import StatusChip from '../components/StatusChip';

export default function NewDiagnosisPage() {
  const [file, setFile] = useState(null);
  const [preview, setPreview] = useState(null);
  const [sections, setSections] = useState([]);
  const [plants, setPlants] = useState([]);
  const [sectionId, setSectionId] = useState('');
  const [plantId, setPlantId] = useState('');
  const [loading, setLoading] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [dragActive, setDragActive] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    sectionAPI.getAll().then(r => { if (r.data?.data) setSections(r.data.data); }).catch(() => {});
    plantAPI.getAll().then(r => { if (r.data?.data) setPlants(r.data.data); }).catch(() => {});
  }, []);

  const handleFile = (f) => {
    if (!f) return;
    if (!f.type.startsWith('image/')) { setError('Only image files are allowed'); return; }
    if (f.size > 10 * 1024 * 1024) { setError('File must be under 10MB'); return; }
    setFile(f);
    setError('');
    setResult(null);
    const reader = new FileReader();
    reader.onload = (e) => setPreview(e.target.result);
    reader.readAsDataURL(f);
  };

  const handleDrop = useCallback((e) => {
    e.preventDefault();
    setDragActive(false);
    if (e.dataTransfer.files?.[0]) handleFile(e.dataTransfer.files[0]);
  }, []);

  const handleSubmit = async () => {
    if (!file) { setError('Please upload an image'); return; }
    if (!sectionId) { setError('Please select a section'); return; }
    if (!plantId) { setError('Please select a plant'); return; }
    setLoading(true);
    setError('');
    try {
      const formData = new FormData();
      formData.append('file', file);
      formData.append('plantId', plantId);
      formData.append('sectionId', sectionId);
      const res = await diagnosisAPI.create(formData);
      if (res.data?.data) setResult(res.data.data);
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to process diagnosis');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <div className="mb-6">
        <h1 className="text-[24px] font-semibold text-on-surface leading-[1.3] mb-1">New Diagnostic Upload</h1>
        <p className="text-[14px] text-secondary">Upload an image of a plant leaf or fruit to run an automated health diagnostic.</p>
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6 max-w-[1200px]">
        {/* Left: Upload Form */}
        <div className="lg:col-span-2 flex flex-col gap-4">
          <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-6 shadow-[0_1px_3px_rgba(0,0,0,0.05)]">
            {/* Drop Zone */}
            <div
              onDragOver={(e) => { e.preventDefault(); setDragActive(true); }}
              onDragLeave={() => setDragActive(false)}
              onDrop={handleDrop}
              onClick={() => document.getElementById('file-input').click()}
              className={`border-2 border-dashed rounded-xl p-8 flex flex-col items-center justify-center text-center cursor-pointer transition-colors min-h-[280px] mb-6 ${
                dragActive
                  ? 'border-primary-container bg-[color:color-mix(in_srgb,var(--color-primary-container)_8%,transparent)]'
                  : preview
                    ? 'border-outline-variant bg-surface-container-low'
                    : 'border-outline-variant hover:bg-surface-container-low hover:border-primary/40'
              }`}
            >
              <input id="file-input" type="file" accept="image/*" className="hidden" onChange={(e) => handleFile(e.target.files?.[0])} />
              {preview ? (
                <div className="relative w-full max-h-[300px] overflow-hidden rounded-lg">
                  <img src={preview} alt="Preview" className="w-full max-h-[300px] object-contain" />
                  <button
                    onClick={(e) => { e.stopPropagation(); setFile(null); setPreview(null); setResult(null); }}
                    className="absolute top-2 right-2 w-8 h-8 rounded-full bg-inverse-surface text-inverse-on-surface flex items-center justify-center hover:opacity-80 transition-opacity cursor-pointer"
                  >
                    <span className="material-symbols-outlined text-[18px]">close</span>
                  </button>
                </div>
              ) : (
                <>
                  <div className="w-16 h-16 bg-surface-container rounded-full flex items-center justify-center mb-4 text-primary">
                    <span className="material-symbols-outlined text-[32px]">cloud_upload</span>
                  </div>
                  <h3 className="text-[16px] font-semibold text-on-surface mb-2">Drag and drop image here</h3>
                  <p className="text-[13px] text-secondary mb-4">PNG, JPG, or JPEG up to 10MB. Ensure lighting is even.</p>
                  <span className="bg-surface-container-lowest border border-outline text-secondary text-[12px] font-semibold px-4 py-2 rounded-lg">
                    Browse Files
                  </span>
                </>
              )}
            </div>

            {/* Form Fields */}
            <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
              <div>
                <label className="block text-[11px] font-semibold text-secondary mb-1.5 uppercase tracking-wider">Greenhouse Section</label>
                <div className="relative">
                  <select
                    value={sectionId} onChange={(e) => setSectionId(e.target.value)}
                    className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] appearance-none text-on-surface"
                  >
                    <option value="">Select a section...</option>
                    {sections.map(s => (
                      <option key={s.sectionId} value={s.sectionId}>{s.name}</option>
                    ))}
                  </select>
                  <span className="material-symbols-outlined absolute right-3 top-1/2 -translate-y-1/2 text-secondary pointer-events-none text-[20px]">expand_more</span>
                </div>
              </div>
              <div>
                <label className="block text-[11px] font-semibold text-secondary mb-1.5 uppercase tracking-wider">Plant (Inventory)</label>
                <div className="relative">
                  <select
                    value={plantId} onChange={(e) => setPlantId(e.target.value)}
                    className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] appearance-none text-on-surface"
                  >
                    <option value="">Select a plant...</option>
                    {plants.map(p => (
                      <option key={p.plantId} value={p.plantId}>Plant #{p.plantId} — {p.name || `Qty: ${p.quantity}`}</option>
                    ))}
                  </select>
                  <span className="material-symbols-outlined absolute right-3 top-1/2 -translate-y-1/2 text-secondary pointer-events-none text-[20px]">expand_more</span>
                </div>
              </div>
            </div>

            {error && (
              <div className="bg-error-container text-on-error-container text-[13px] px-4 py-3 rounded-lg mb-4 flex items-center gap-2">
                <span className="material-symbols-outlined text-[18px]">error</span> {error}
              </div>
            )}

            {/* Submit */}
            <div className="flex justify-end">
              <button
                onClick={handleSubmit} disabled={loading}
                className="bg-primary text-on-primary text-[12px] font-semibold px-6 py-2.5 rounded-lg hover:bg-on-primary-fixed-variant transition-colors flex items-center gap-2 shadow-sm disabled:opacity-60 cursor-pointer"
              >
                {loading ? (
                  <>
                    <span className="material-symbols-outlined text-[18px] animate-spin">progress_activity</span>
                    Analyzing...
                  </>
                ) : (
                  <>
                    <span className="material-symbols-outlined text-[18px]">biotech</span>
                    Run Diagnostic
                  </>
                )}
              </button>
            </div>
          </div>
        </div>

        {/* Right: Preview / Guidelines */}
        <div className="flex flex-col gap-4">
          {/* Analysis Preview */}
          <div className="bg-surface-container-lowest border border-outline-variant rounded-xl overflow-hidden shadow-[0_1px_3px_rgba(0,0,0,0.05)]">
            <div className="p-3 border-b border-outline-variant bg-surface-container-low flex items-center gap-2">
              <span className="material-symbols-outlined text-secondary text-[18px]">preview</span>
              <span className="text-[12px] font-semibold text-secondary uppercase tracking-wider">Analysis Preview</span>
            </div>
            <div className="p-4">
              {result ? (
                <div>
                  <div className="flex justify-between items-center mb-3">
                    <span className="text-[16px] font-semibold text-on-surface">
                      {result.diseaseName?.replace(/___/g, ' — ').replace(/_/g, ' ')}
                    </span>
                    <StatusChip status={result.status} />
                  </div>
                  <div className="mb-2">
                    <div className="flex justify-between text-[12px] font-semibold mb-1">
                      <span className="text-on-surface">Confidence</span>
                      <span className="text-primary">{result.confidenceScore?.toFixed(1)}%</span>
                    </div>
                    <div className="w-full bg-surface-container-highest rounded-full h-2 overflow-hidden">
                      <div className="bg-primary h-2 rounded-full transition-all duration-700" style={{ width: `${result.confidenceScore}%` }} />
                    </div>
                  </div>
                  {result.treatmentPlan && (
                    <div className="mt-4 p-3 bg-surface-container-low rounded-lg">
                      <p className="text-[11px] font-semibold text-secondary uppercase tracking-wider mb-1">Auto-Generated Remedy</p>
                      <p className="text-[13px] text-on-surface leading-relaxed">{result.treatmentPlan.remedyText}</p>
                    </div>
                  )}
                  <button
                    onClick={() => navigate(`/diagnoses/${result.diagnosisId}`)}
                    className="w-full mt-4 bg-primary text-on-primary text-[12px] font-semibold py-2 rounded-lg hover:bg-on-primary-fixed-variant transition-colors cursor-pointer"
                  >
                    View Full Details →
                  </button>
                </div>
              ) : (
                <div className="flex flex-col items-center justify-center text-center py-8">
                  <span className="material-symbols-outlined text-outline text-[32px] mb-2 opacity-40">image</span>
                  <p className="text-[13px] text-secondary">Upload an image to see predictions</p>
                </div>
              )}
            </div>
          </div>

          {/* Photo Guidelines */}
          <div className="bg-surface-container-low border border-outline-variant rounded-xl p-4">
            <h4 className="text-[16px] font-semibold text-on-surface mb-3 flex items-center gap-2">
              <span className="material-symbols-outlined text-primary text-[20px]">lightbulb</span>
              Photo Guidelines
            </h4>
            <ul className="flex flex-col gap-2 text-[13px] text-secondary">
              {[
                { icon: 'check_circle', color: 'text-primary', text: 'Ensure the affected area is in focus.' },
                { icon: 'check_circle', color: 'text-primary', text: 'Use natural or bright, even lighting.' },
                { icon: 'check_circle', color: 'text-primary', text: 'Avoid heavy shadows crossing the leaf.' },
                { icon: 'cancel', color: 'text-error', text: 'Do not upload blurry or motion-blurred images.' },
              ].map((item, i) => (
                <li key={i} className="flex items-start gap-2">
                  <span className={`material-symbols-outlined ${item.color} text-[16px] mt-0.5`}>{item.icon}</span>
                  {item.text}
                </li>
              ))}
            </ul>
          </div>
        </div>
      </div>
    </div>
  );
}
