import { useState, useEffect } from 'react';
import { sectionAPI } from '../api/axios';

export default function SectionsPage() {
  const [sections, setSections] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [editId, setEditId] = useState(null);
  const [name, setName] = useState('');
  const [desc, setDesc] = useState('');
  const [error, setError] = useState('');
  const [submitting, setSubmitting] = useState(false);

  useEffect(() => { loadSections(); }, []);

  const loadSections = async () => {
    try {
      const res = await sectionAPI.getAll();
      if (res.data?.data) setSections(res.data.data);
    } catch (e) { console.error(e); }
    finally { setLoading(false); }
  };

  const resetForm = () => { setShowForm(false); setEditId(null); setName(''); setDesc(''); setError(''); };

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!name.trim()) { setError('Name is required'); return; }
    setSubmitting(true);
    setError('');
    try {
      if (editId) {
        await sectionAPI.update(editId, name, desc);
      } else {
        await sectionAPI.create(name, desc);
      }
      resetForm();
      loadSections();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to save section');
    } finally { setSubmitting(false); }
  };

  const handleEdit = (s) => {
    setEditId(s.sectionId);
    setName(s.name);
    setDesc(s.description || '');
    setShowForm(true);
    setError('');
  };

  const handleDelete = async (id) => {
    if (!confirm('Delete this section?')) return;
    try {
      await sectionAPI.delete(id);
      loadSections();
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to delete');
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
        <div>
          <h1 className="text-[20px] font-semibold text-on-surface leading-[1.4]">Sections</h1>
          <p className="text-[13px] text-on-surface-variant">Manage greenhouse sections for plant organization.</p>
        </div>
        <button
          onClick={() => { resetForm(); setShowForm(true); }}
          className="px-4 py-2 bg-primary text-on-primary text-[12px] font-semibold rounded-lg flex items-center gap-1.5 hover:bg-on-primary-fixed-variant transition-colors shadow-sm cursor-pointer"
        >
          <span className="material-symbols-outlined text-[16px]">add</span>
          Add Section
        </button>
      </div>

      {/* Create/Edit Form */}
      {showForm && (
        <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-6 mb-6 shadow-sm">
          <h2 className="text-[16px] font-semibold text-on-surface mb-4">{editId ? 'Edit Section' : 'New Section'}</h2>
          {error && (
            <div className="bg-error-container text-on-error-container text-[13px] px-4 py-2 rounded-lg mb-3 flex items-center gap-2">
              <span className="material-symbols-outlined text-[16px]">error</span> {error}
            </div>
          )}
          <form onSubmit={handleSubmit} className="flex items-end gap-3">
            <div className="flex-1">
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Name</label>
              <input
                type="text" value={name} onChange={(e) => setName(e.target.value)} required
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface"
                placeholder="e.g. Greenhouse Alpha"
              />
            </div>
            <div className="flex-1">
              <label className="block text-[11px] font-semibold text-secondary mb-1 uppercase tracking-wider">Description</label>
              <input
                type="text" value={desc} onChange={(e) => setDesc(e.target.value)}
                className="w-full bg-surface-container-lowest border border-outline-variant rounded-lg px-3 py-2.5 text-[14px] text-on-surface"
                placeholder="Optional description"
              />
            </div>
            <button
              type="submit" disabled={submitting}
              className="px-5 py-2.5 bg-primary text-on-primary text-[12px] font-semibold rounded-lg hover:bg-on-primary-fixed-variant transition-colors disabled:opacity-60 cursor-pointer whitespace-nowrap"
            >
              {submitting ? 'Saving...' : editId ? 'Update' : 'Create'}
            </button>
            <button
              type="button" onClick={resetForm}
              className="px-4 py-2.5 border border-outline-variant text-secondary text-[12px] font-semibold rounded-lg hover:bg-surface-container-low transition-colors cursor-pointer"
            >
              Cancel
            </button>
          </form>
        </div>
      )}

      {/* Table */}
      <div className="bg-surface-container-lowest border border-outline-variant rounded-xl overflow-hidden shadow-sm">
        <table className="w-full text-left border-collapse">
          <thead className="bg-surface-container">
            <tr>
              <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50 w-16">ID</th>
              <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Name</th>
              <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider border-r border-outline-variant/50">Description</th>
              <th className="table-cell-padding py-2.5 text-[12px] font-semibold text-on-surface-variant uppercase tracking-wider w-28 text-center">Actions</th>
            </tr>
          </thead>
          <tbody className="text-[13px] text-on-surface divide-y divide-outline-variant/60">
            {sections.length === 0 ? (
              <tr>
                <td colSpan={4} className="text-center py-16 text-on-surface-variant">
                  <span className="material-symbols-outlined text-[40px] opacity-30 block mb-2">grid_view</span>
                  <p className="text-[14px] font-medium">No sections yet</p>
                  <p className="text-[12px]">Create your first greenhouse section</p>
                </td>
              </tr>
            ) : (
              sections.map((s) => (
                <tr key={s.sectionId} className="table-row-tight hover:bg-surface-container-low transition-colors group">
                  <td className="table-cell-padding border-r border-outline-variant/30 font-medium text-on-surface-variant">
                    #{s.sectionId}
                  </td>
                  <td className="table-cell-padding border-r border-outline-variant/30 font-medium">{s.name}</td>
                  <td className="table-cell-padding border-r border-outline-variant/30 text-on-surface-variant">{s.description || '—'}</td>
                  <td className="table-cell-padding text-center">
                    <div className="flex items-center justify-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                      <button onClick={() => handleEdit(s)} className="p-1 rounded hover:bg-surface-container text-on-surface-variant hover:text-primary cursor-pointer">
                        <span className="material-symbols-outlined text-[18px]">edit</span>
                      </button>
                      <button onClick={() => handleDelete(s.sectionId)} className="p-1 rounded hover:bg-error-container text-on-surface-variant hover:text-error cursor-pointer">
                        <span className="material-symbols-outlined text-[18px]">delete</span>
                      </button>
                    </div>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
        <div className="bg-surface-container-lowest border-t border-outline-variant p-2 flex items-center justify-between text-[12px] text-on-surface-variant px-3">
          <span>{sections.length} section{sections.length !== 1 ? 's' : ''}</span>
        </div>
      </div>
    </div>
  );
}
