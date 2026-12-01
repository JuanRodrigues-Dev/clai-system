import { FileWarning, Printer, X } from 'lucide-react';

interface DeclaracaoRecusaModalProps {
  aberto: boolean;
  onFechar: () => void;
  nomeEstudante: string;
  matricula: string;
  cursoEstudante?: string;
}

export function DeclaracaoRecusaModal({
  aberto,
  onFechar,
  nomeEstudante,
  matricula,
  cursoEstudante,
}: DeclaracaoRecusaModalProps) {
  if (!aberto) return null;

  const hoje = new Date();
  const dia = String(hoje.getDate()).padStart(2, '0');
  const mes = hoje.toLocaleDateString('pt-BR', { month: 'long' });
  const ano = hoje.getFullYear();

  return (
    <div
      role="dialog"
      aria-modal="true"
      aria-labelledby="titulo-declaracao-recusa"
      className="fixed inset-0 z-50 flex items-center justify-center bg-slate-900/60 p-4 print:static print:block print:bg-white print:p-0"
    >
      <div className="max-h-[90vh] w-full max-w-2xl overflow-y-auto rounded-2xl border border-slate-200 bg-white p-6 shadow-xl print:max-h-none print:max-w-none print:rounded-none print:border-0 print:p-8 print:shadow-none">
        <div className="flex items-start justify-between gap-4 border-b border-slate-100 pb-4 print:hidden">
          <div className="flex items-center gap-2.5">
            <span className="flex size-9 items-center justify-center rounded-xl bg-amber-50 text-amber-700">
              <FileWarning className="size-5" aria-hidden="true" />
            </span>
            <div>
              <h3 id="titulo-declaracao-recusa" className="text-base font-bold text-slate-900">
                Anexo IV — Declaração de Recusa do PEI
              </h3>
              <p className="text-xs text-slate-600">
                Resolução AR 57/2023 (IFPB) · Documento pronto para impressão e assinatura
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={onFechar}
            aria-label="Fechar declaração"
            className="rounded-lg p-1.5 text-slate-500 transition hover:bg-slate-100 hover:text-slate-800"
          >
            <X className="size-5" aria-hidden="true" />
          </button>
        </div>

        {/* Documento Oficial (Anexo IV) */}
        <article className="mt-5 space-y-5 rounded-xl border border-slate-200 bg-slate-50/40 p-6 text-sm leading-relaxed text-slate-800 print:mt-0 print:border-0 print:bg-white print:p-0">
          <header className="text-center space-y-1">
            <p className="text-xs font-bold uppercase tracking-wider text-slate-600">
              Instituto Federal de Educação, Ciência e Tecnologia da Paraíba — Campus Cajazeiras
            </p>
            <p className="text-xs font-semibold uppercase text-slate-500">
              Coordenação Local de Acessibilidade e Inclusão (CLAI)
            </p>
            <h4 className="pt-2 text-sm font-bold uppercase text-slate-900">
              ANEXO IV — DECLARAÇÃO DE RECUSA DE ADAPTAÇÕES CURRICULARES E ELABORAÇÃO DO PLANO
              EDUCACIONAL INDIVIDUALIZADO (PEI)
            </h4>
          </header>

          <div className="rounded-lg border border-slate-200 bg-white p-3.5 text-xs text-slate-700 grid gap-1 sm:grid-cols-2">
            <p>
              <strong>Estudante:</strong> {nomeEstudante}
            </p>
            <p>
              <strong>Matrícula:</strong> {matricula}
            </p>
            {cursoEstudante && (
              <p className="sm:col-span-2">
                <strong>Curso:</strong> {cursoEstudante}
              </p>
            )}
          </div>

          <p className="text-justify">
            Declaro, para os devidos fins, que eu,{' '}
            <strong>{nomeEstudante}</strong> (ou responsável legal:
            ____________________________________________), CPF nº _________________________, na
            condição de pessoa com necessidades específicas ou responsável legal, estou ciente do
            direito ao apoio, às adaptações curriculares, à elaboração de um Plano Educacional
            Individualizado (PEI) e demais procedimentos previstos no Regulamento da CLAI e na{' '}
            <strong>Resolução AR 57/2023</strong>. Declaro, outrossim, que me recuso a receber as
            adaptações curriculares e um Plano Educacional Individualizado.
          </p>

          <p className="pt-4 text-center">
            Cajazeiras - PB, {dia} de {mes} de {ano}.
          </p>

          <div className="pt-10 text-center">
            <div className="mx-auto w-80 border-t border-slate-700 pt-2 text-xs text-slate-700">
              Assinatura do estudante ou responsável legal, em caso de menor de 18 anos
            </div>
          </div>
        </article>

        <div className="mt-5 flex items-center justify-end gap-2.5 border-t border-slate-100 pt-4 print:hidden">
          <button
            type="button"
            onClick={onFechar}
            className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition hover:bg-slate-50"
          >
            Fechar
          </button>
          <button
            type="button"
            onClick={() => window.print()}
            className="inline-flex items-center gap-1.5 rounded-lg bg-blue-600 px-4 py-2 text-xs font-semibold text-white shadow-xs transition hover:bg-blue-700"
          >
            <Printer className="size-3.5" aria-hidden="true" />
            Imprimir / Salvar PDF
          </button>
        </div>
      </div>
    </div>
  );
}
