const statusConfig = {
  PENDING_REVIEW: { label: 'Pending Review', dotColor: 'bg-amber',        bg: 'bg-amber-light',     text: 'text-amber-dark' },
  APPROVED:       { label: 'Approved',       dotColor: 'bg-primary',      bg: 'bg-surface-container-high', text: 'text-on-surface' },
  REJECTED:       { label: 'Rejected',       dotColor: 'bg-error',        bg: 'bg-error-container', text: 'text-on-error-container' },
  PENDING:        { label: 'Pending',        dotColor: 'bg-amber',        bg: 'bg-amber-light',     text: 'text-amber-dark' },
  IN_PROGRESS:    { label: 'In Progress',    dotColor: 'bg-secondary',    bg: 'bg-secondary-container', text: 'text-on-secondary-container' },
  COMPLETED:      { label: 'Completed',      dotColor: 'bg-primary',      bg: 'bg-surface-container-high', text: 'text-on-surface' },
  CANCELLED:      { label: 'Cancelled',      dotColor: 'bg-outline',      bg: 'bg-surface-variant', text: 'text-on-surface-variant' },
};

export default function StatusChip({ status }) {
  const config = statusConfig[status] || { label: status, dotColor: 'bg-outline', bg: 'bg-surface-variant', text: 'text-on-surface-variant' };

  return (
    <span className={`inline-flex items-center gap-1.5 px-2.5 py-0.5 rounded-full ${config.bg} ${config.text} text-[11px] font-semibold`}>
      <span className={`w-1.5 h-1.5 rounded-full ${config.dotColor}`}></span>
      {config.label}
    </span>
  );
}
