import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const mainNav = [
  { to: '/',            icon: 'dashboard',              label: 'Dashboard' },
  { to: '/plants',      icon: 'potted_plant',           label: 'Plants' },
  { to: '/diagnoses',   icon: 'biotech',                label: 'Diagnoses' },
  { to: '/sections',    icon: 'grid_view',              label: 'Sections' },
  { to: '/tasks',       icon: 'assignment_turned_in',   label: 'Tasks' },
];

export default function Sidebar() {
  const { user, isAdmin, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const linkClass = ({ isActive }) =>
    `flex items-center gap-3 px-3 py-2 rounded-lg text-[13px] font-medium transition-all duration-150 ${
      isActive
        ? 'bg-[color:color-mix(in_srgb,var(--color-primary-container)_15%,transparent)] text-primary scale-[0.98]'
        : 'text-on-surface-variant hover:text-on-surface hover:bg-surface-container-low'
    }`;

  return (
    <aside className="fixed left-0 top-0 h-screen w-64 border-r border-outline-variant bg-surface-container-lowest flex flex-col p-4 gap-y-1 z-50">
      {/* ── Brand ── */}
      <div className="flex items-center gap-3 px-3 py-4 mb-2">
        <div className="w-9 h-9 rounded-lg bg-primary flex items-center justify-center text-on-primary font-bold text-sm">
          A
        </div>
        <div className="flex flex-col">
          <span className="text-xl font-black text-primary tracking-tight leading-none">AgroLab</span>
          <span className="text-[11px] font-medium text-on-surface-variant uppercase tracking-wider mt-0.5">
            Plant Health System
          </span>
        </div>
      </div>

      {/* ── New Diagnostic CTA ── */}
      <div className="px-1 mb-4">
        <button
          onClick={() => navigate('/diagnoses/new')}
          className="w-full bg-primary hover:bg-on-primary-fixed-variant text-on-primary text-[12px] font-semibold py-2.5 rounded-lg flex items-center justify-center gap-2 transition-colors duration-200 shadow-sm cursor-pointer"
        >
          <span className="material-symbols-outlined text-[18px]">add</span>
          New Diagnostic
        </button>
      </div>

      {/* ── Navigation ── */}
      <nav className="flex-1 overflow-y-auto flex flex-col gap-y-0.5">
        {mainNav.map(({ to, icon, label }) => (
          <NavLink key={to} to={to} end={to === '/'} className={linkClass}>
            <span className="material-symbols-outlined text-[20px]">{icon}</span>
            {label}
          </NavLink>
        ))}
      </nav>

      {/* ── Footer ── */}
      <div className="mt-auto pt-4 border-t border-outline-variant flex flex-col gap-y-0.5">
        {/* User info */}
        <div className="flex items-center gap-3 px-3 py-2 mb-1">
          <div className="w-8 h-8 rounded-full bg-primary-container text-on-primary-container flex items-center justify-center text-[11px] font-bold shrink-0">
            {user?.name?.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase() || 'U'}
          </div>
          <div className="flex flex-col min-w-0">
            <span className="text-[13px] font-medium text-on-surface truncate">{user?.name || 'User'}</span>
            <span className="text-[11px] text-on-surface-variant truncate">{isAdmin ? 'Admin' : 'Worker'}</span>
          </div>
        </div>
        <button
          onClick={handleLogout}
          className="flex items-center gap-3 px-3 py-2 text-on-surface-variant hover:text-on-surface hover:bg-surface-container-low rounded-lg text-[13px] font-medium transition-colors cursor-pointer"
        >
          <span className="material-symbols-outlined text-[20px]">logout</span>
          Log Out
        </button>
      </div>
    </aside>
  );
}
