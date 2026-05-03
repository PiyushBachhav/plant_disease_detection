export default function StatCard({ label, value, icon, iconBg, iconColor, subtitle, trend }) {
  return (
    <div className="bg-surface-container-lowest border border-outline-variant rounded-xl p-4 flex flex-col justify-between hover:shadow-[0px_1px_3px_rgba(0,0,0,0.08)] transition-shadow">
      <div className="flex items-center justify-between mb-2">
        <span className="text-[12px] font-semibold tracking-wide text-on-surface-variant">{label}</span>
        <div className={`w-8 h-8 rounded-full ${iconBg || 'bg-surface-container'} flex items-center justify-center`}>
          <span className={`material-symbols-outlined text-[18px] ${iconColor || 'text-primary'}`}>{icon}</span>
        </div>
      </div>
      <div>
        <div className="text-[36px] font-bold text-on-surface leading-[1.2] tracking-tight stat-value">
          {typeof value === 'number' ? value.toLocaleString() : value}
        </div>
        {(subtitle || trend) && (
          <div className="flex items-center gap-1 text-[13px] mt-1">
            {trend && (
              <span className={`flex items-center ${trend > 0 ? 'text-primary' : trend < 0 ? 'text-error' : 'text-on-surface-variant'}`}>
                <span className="material-symbols-outlined text-[14px]">
                  {trend > 0 ? 'arrow_upward' : trend < 0 ? 'arrow_downward' : 'horizontal_rule'}
                </span>
                {trend !== 0 && `${Math.abs(trend)}%`}
              </span>
            )}
            {subtitle && <span className="text-on-surface-variant">{subtitle}</span>}
          </div>
        )}
      </div>
    </div>
  );
}
