import { ArrowRight, ShieldAlert } from 'lucide-react';

interface AcessoRestritoCardProps {
  titulo: string;
  descricao: string;
  perfisAutorizados: string;
  textoBotaoAcao?: string;
  onAcao?: () => void;
}

export function AcessoRestritoCard({
  titulo,
  descricao,
  perfisAutorizados,
  textoBotaoAcao,
  onAcao,
}: AcessoRestritoCardProps) {
  return (
    <div
      role="status"
      className="mx-auto max-w-2xl rounded-2xl border border-slate-200 bg-white p-8 text-center shadow-sm"
    >
      <div className="mx-auto mb-4 flex size-14 items-center justify-center rounded-2xl bg-slate-100 text-slate-600">
        <ShieldAlert className="size-7 text-amber-600" aria-hidden="true" />
      </div>

      <span className="mb-2 inline-flex items-center rounded-full border border-amber-200 bg-amber-50 px-3 py-0.5 text-xs font-semibold text-amber-800">
        Acesso Restrito (LGPD)
      </span>

      <h3 className="text-lg font-bold text-slate-900">{titulo}</h3>
      <p className="mx-auto mt-2 max-w-xl text-sm leading-relaxed text-slate-600">{descricao}</p>

      <div className="mt-4 inline-block rounded-lg border border-slate-200 bg-slate-50 px-4 py-2 text-xs text-slate-700">
        <strong>Perfis com permissão:</strong> {perfisAutorizados}
      </div>

      {textoBotaoAcao && onAcao && (
        <div className="mt-6">
          <button
            type="button"
            onClick={onAcao}
            className="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-5 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-blue-700"
          >
            {textoBotaoAcao}
            <ArrowRight className="size-4" aria-hidden="true" />
          </button>
        </div>
      )}
    </div>
  );
}
