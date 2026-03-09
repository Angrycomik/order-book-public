export default function Pagination({ page, totalPages, onPageChange }) {
  if (totalPages <= 1) return null;

  return (
    <div className="flex justify-center space-x-4 mt-4">
      <button
        disabled={page === 0}
        onClick={() => onPageChange(page - 1)}
        className="text-sm text-slate-400 hover:text-white disabled:opacity-30"
      >
        Previous
      </button>
      <span className="text-sm text-slate-500">
        Page {page + 1} of {totalPages}
      </span>
      <button
        disabled={page >= totalPages - 1}
        onClick={() => onPageChange(page + 1)}
        className="text-sm text-slate-400 hover:text-white disabled:opacity-30"
      >
        Next
      </button>
    </div>
  );
}
