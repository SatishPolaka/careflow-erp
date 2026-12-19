export default function EmptyState({ title, subtitle }: { title: string; subtitle?: string }) {
  return (
    <div className="py-12 text-center border-2 border-dashed border-slate-200 rounded-lg">
      <p className="text-slate-700 font-medium">{title}</p>
      {subtitle && <p className="text-sm text-slate-500 mt-1">{subtitle}</p>}
    </div>
  );
}