import { useAuth } from '../context/AuthContext';

export default function TopNav() {
  const { user } = useAuth();

  return (
    <header className="bg-surface-container-lowest border-b border-outline-variant flex justify-between items-center h-14 px-6 w-full sticky top-0 z-40">
      {/* Left: Search */}
      <div className="flex items-center w-full max-w-md">
        <div className="relative w-full">
          <span className="material-symbols-outlined absolute left-3 top-1/2 -translate-y-1/2 text-on-surface-variant text-[20px]">
            search
          </span>
          <input
            type="text"
            placeholder="Search diagnostics, plants, or sections..."
            className="w-full bg-surface-container-low border border-outline-variant rounded-lg pl-10 pr-4 py-1.5 text-[13px] text-on-surface placeholder:text-on-surface-variant/70 transition-all"
          />
        </div>
      </div>

      {/* Right: Actions & Profile */}
      <div className="flex items-center gap-3 shrink-0">
        <button className="text-on-surface-variant hover:text-on-surface transition-colors relative flex items-center justify-center h-8 w-8 rounded-full hover:bg-surface-container cursor-pointer">
          <span className="material-symbols-outlined text-[20px]">notifications</span>
          <span className="absolute top-1 right-1.5 w-2 h-2 bg-error rounded-full border-2 border-surface-container-lowest"></span>
        </button>
        <button className="text-on-surface-variant hover:text-on-surface transition-colors flex items-center justify-center h-8 w-8 rounded-full hover:bg-surface-container cursor-pointer">
          <span className="material-symbols-outlined text-[20px]">settings</span>
        </button>
        <div className="h-8 w-8 rounded-full bg-primary-container text-on-primary-container border border-outline-variant overflow-hidden flex items-center justify-center text-[11px] font-bold">
          {user?.name?.split(' ').map(n => n[0]).join('').slice(0, 2).toUpperCase() || 'U'}
        </div>
      </div>
    </header>
  );
}
