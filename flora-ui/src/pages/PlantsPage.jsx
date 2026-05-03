import { useState, useEffect } from 'react';
import { plantAPI, sectionAPI } from '../api/axios';
import { useAuth } from '../context/AuthContext';

export default function PlantsPage() {
  const [plants, setPlants] = useState([]);
  const [sections, setSections] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({ name: '', species: '', ageInDays: '', quantity: '', sectionName: '' });
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);
  const { isAdmin } = useAuth();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    try {
      const [plantRes, sectionRes] = await Promise.all([
        plantAPI.getAll(),
        sectionAPI.getAll()
      ]);
      if (plantRes.data?.data) setPlants(plantRes.data.data);
      if (sectionRes.data?.data) setSections(sectionRes.data.data);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  const handleReset = () => {
    setShowForm(false);
    setFormData({ name: '', species: '', ageInDays: '', quantity: '', sectionName: '' });
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    setError('');
    try {
      await plantAPI.create(formData);
      handleReset();
      loadData();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to add plant');
    } finally {
      setSubmitting(false);
    }
  };

  const handleDelete = async (id) => {
    if (!confirm('Delete this plant from inventory?')) return;
    try {
      await plantAPI.delete(id);
      loadData();
    } catch (e) {
      alert(e.response?.data?.message || 'Delete failed');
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
    <div className="flex flex-col h-full">
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 mb-4">
        <div>
          <h1 className="text-[20px] font-semibold text-on-surface leading-[1.4]">Plant Inventory</h1>
          <p className="text-[13px] text-on-surface-variant">Manage and track all plants across greenhouse sections.</p>
        </div>
        {isAdmin && (
          <button
            onClick={() => setShowForm(true)}
            className="px-4 py-2 bg-primary text-on-primary text-[12px] font-semibold rounded-md flex items-center gap-1.5 hover:bg-on-primary-fixed-variant transition-colors shadow-sm cursor-pointer"
          >
            <span className="material-symbols-outlined text-[16px]">add</span>
            Add Plant
          </button>
        )}
      </div>

      {showForm && (
        <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-6 mb-6 shadow-sm">
          <h2 className="text-[16px] font-semibold text-on-surface mb-4">Add New Plant</h2>
          {error && (
            <div className="bg-error-container text-on-error-container text-[13px] px-4 py-2 rounded-lg mb-3 flex items-center gap-2">
              <span className="material-symbols-outlined text-[16px]">error</span> {error}
            </div>
          )}
          <form onSubmit={handleSubmit} className="grid grid-cols-1 md:grid-cols-3 gap-4">
            <div>
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Name</label>
              <input
                type="text" required
                value={formData.name} onChange={e => setFormData({...formData, name: e.target.value})}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2 text-[14px] text-on-surface"
                placeholder="e.g. Tomato Hybrid"
              />
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Species</label>
              <input
                type="text" required
                value={formData.species} onChange={e => setFormData({...formData, species: e.target.value})}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2 text-[14px] text-on-surface"
                placeholder="e.g. Solanum lycopersicum"
              />
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Section</label>
              <select
                required
                value={formData.sectionName} onChange={e => setFormData({...formData, sectionName: e.target.value})}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2 text-[14px] text-on-surface"
              >
                <option value="">Select Section</option>
                {sections.map(s => <option key={s.sectionId} value={s.name}>{s.name}</option>)}
              </select>
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Age (Days)</label>
              <input
                type="number" required
                value={formData.ageInDays} onChange={e => setFormData({...formData, ageInDays: e.target.value})}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2 text-[14px] text-on-surface"
                placeholder="e.g. 15"
              />
            </div>
            <div>
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Quantity</label>
              <input
                type="number" required
                value={formData.quantity} onChange={e => setFormData({...formData, quantity: e.target.value})}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2 text-[14px] text-on-surface"
                placeholder="e.g. 50"
              />
            </div>
            <div className="md:col-span-3 flex justify-end gap-2 mt-2">
              <button
                type="button" onClick={handleReset}
                className="px-4 py-2 border border-outline-variant text-secondary text-[12px] font-semibold rounded-lg hover:bg-surface-container-low transition-colors cursor-pointer"
              >
                Cancel
              </button>
              <button
                type="submit" disabled={submitting}
                className="px-6 py-2 bg-primary text-on-primary text-[12px] font-semibold rounded-lg hover:bg-on-primary-fixed-variant transition-colors shadow-sm disabled:opacity-60 cursor-pointer"
              >
                {submitting ? 'Saving...' : 'Add to Inventory'}
              </button>
            </div>
          </form>
        </div>
      )}

      <div className="bg-surface-container-lowest border border-outline-variant rounded-xl overflow-hidden flex-1 flex flex-col shadow-sm">
        <div className="overflow-x-auto flex-1">
          <table className="w-full text-left border-collapse whitespace-nowrap">
            <thead className="bg-surface-container sticky top-0 z-10">
              <tr>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-16">ID</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Plant Name</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Species</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-32">Section</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-24">Age</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-24">Qty</th>
                <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider w-12 text-center"></th>
              </tr>
            </thead>
            <tbody className="text-[13px] text-on-surface divide-y divide-outline-variant/60">
              {plants.length === 0 ? (
                <tr>
                  <td colSpan={7} className="text-center py-16 text-on-surface-variant">
                    <span className="material-symbols-outlined text-[40px] opacity-30 block mb-2">potted_plant</span>
                    <p className="text-[14px] font-medium">No plants in inventory</p>
                  </td>
                </tr>
              ) : (
                plants.map((p) => (
                  <tr key={p.plantId} className="table-row-tight hover:bg-surface-container-low transition-colors group">
                    <td className="table-cell-padding border-r border-outline-variant/30 font-medium text-on-surface-variant">
                      #{p.plantId}
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30 font-medium">{p.name}</td>
                    <td className="table-cell-padding border-r border-outline-variant/30 italic text-on-surface-variant">{p.species}</td>
                    <td className="table-cell-padding border-r border-outline-variant/30">
                      <span className="inline-flex items-center px-2 py-0.5 rounded-sm bg-surface-container-high text-on-surface-variant text-[11px] font-medium border border-outline-variant/30">
                        {p.sectionName}
                      </span>
                    </td>
                    <td className="table-cell-padding border-r border-outline-variant/30">{p.ageInDays} days</td>
                    <td className="table-cell-padding border-r border-outline-variant/30 font-semibold">{p.quantity}</td>
                    <td className="table-cell-padding text-center">
                      {isAdmin && (
                        <button
                          onClick={() => handleDelete(p.plantId)}
                          className="text-on-surface-variant hover:text-error opacity-0 group-hover:opacity-100 transition-opacity p-0.5 rounded hover:bg-error-container cursor-pointer"
                        >
                          <span className="material-symbols-outlined text-[18px]">delete</span>
                        </button>
                      )}
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
        <div className="bg-surface-container-lowest border-t border-outline-variant p-2 flex items-center justify-between text-[12px] text-on-surface-variant px-3">
          <span>{plants.length} plant records found</span>
        </div>
      </div>
    </div>
  );
}
