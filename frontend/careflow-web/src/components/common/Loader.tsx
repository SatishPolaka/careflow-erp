export default function Loader({ label = "Loading..." }: { label?: string }) {
  return <div className="py-12 text-center text-slate-500">{label}</div>;
}