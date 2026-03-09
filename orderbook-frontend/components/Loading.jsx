export default function useLoading() {
  return (
    <div className="min-h-screen bg-zinc-950 flex items-center justify-center">
      <div className="text-white text-xl animate-pulse">Checking session…</div>
    </div>
  );
}
