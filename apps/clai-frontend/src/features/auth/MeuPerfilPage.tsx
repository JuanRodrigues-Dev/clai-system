import { useEffect, useState } from 'react'
import {
  CheckCircle2,
  LoaderCircle,
  Mail,
  Moon,
  ShieldCheck,
  Sun,
  UserCheck,
} from 'lucide-react'
import type { PerfilUsuario } from '../../types/auth'
import { obterPerfilLogado } from './authService'
import { formatarNomeRole, obterInfoRole } from '../../shared/roleLabels'
import { aplicarTema, obterTemaSalvo, type TemaAplicacao } from '../../shared/theme'

export default function MeuPerfilPage() {
  const [perfil, setPerfil] = useState<PerfilUsuario | null>(null)
  const [carregando, setCarregando] = useState(true)
  const [tema, setTema] = useState<TemaAplicacao>(() => obterTemaSalvo())

  useEffect(() => {
    obterPerfilLogado()
      .then(setPerfil)
      .finally(() => setCarregando(false))
  }, [])

  function handleSelecionarTema(novoTema: TemaAplicacao) {
    setTema(novoTema)
    aplicarTema(novoTema)
  }

  function handleAlternarModoEscuro() {
    handleSelecionarTema(tema === 'dark' ? 'light' : 'dark')
  }

  if (carregando) {
    return (
      <div role="status" className="flex flex-col items-center gap-2 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm">
        <LoaderCircle className="size-8 animate-spin text-blue-600" aria-hidden="true" />
        <p className="font-semibold text-slate-800">Carregando dados do usuário…</p>
      </div>
    )
  }

  const dados = perfil ?? {
    email: 'admin@ifpb.edu.br',
    ativo: true,
    roles: ['ROLE_ADMIN'],
  }

  const modoEscuroAtivo = tema === 'dark'

  return (
    <div className="space-y-6">
      {/* Card de Dados da Conta */}
      <section aria-labelledby="titulo-dados-conta" className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-slate-100 pb-5">
          <div className="flex items-center gap-4">
            <div className="flex size-14 shrink-0 items-center justify-center rounded-full bg-blue-600 text-white">
              <UserCheck className="size-7" aria-hidden="true" />
            </div>
            <div>
              <h2 id="titulo-dados-conta" className="text-lg font-bold text-slate-900">
                Dados do Usuário Autenticado
              </h2>
              <p className="mt-0.5 text-sm text-slate-600">
                Informações da sua conta institucional e credenciais de acesso na CLAI.
              </p>
            </div>
          </div>

          <span
            className={`inline-flex items-center gap-1.5 rounded-full px-3 py-1 text-xs font-semibold ${
              dados.ativo ? 'bg-emerald-50 text-emerald-700 border border-emerald-200' : 'bg-red-50 text-red-700 border border-red-200'
            }`}
          >
            <CheckCircle2 className="size-3.5" aria-hidden="true" />
            {dados.ativo ? 'Conta Ativa' : 'Conta Inativa'}
          </span>
        </div>

        <dl className="mt-5 grid gap-4 sm:grid-cols-2">
          <div className="rounded-lg border border-slate-100 bg-slate-50/70 p-4">
            <dt className="flex items-center gap-2 text-xs font-medium uppercase tracking-wide text-slate-500">
              <Mail className="size-4 text-blue-600" aria-hidden="true" />
              E-mail Institucional / Login
            </dt>
            <dd className="mt-1.5 text-base font-semibold text-slate-900 break-all">
              {dados.email}
            </dd>
          </div>

          <div className="rounded-lg border border-slate-100 bg-slate-50/70 p-4">
            <dt className="flex items-center gap-2 text-xs font-medium uppercase tracking-wide text-slate-500">
              <ShieldCheck className="size-4 text-blue-600" aria-hidden="true" />
              Perfis Vinculados ({dados.roles.length})
            </dt>
            <dd className="mt-2 flex flex-wrap gap-2">
              {dados.roles.map((role) => (
                <span
                  key={role}
                  className="inline-flex items-center rounded-md bg-blue-50 px-2.5 py-1 text-xs font-semibold text-blue-700 ring-1 ring-inset ring-blue-600/20"
                >
                  {formatarNomeRole(role)}
                </span>
              ))}
            </dd>
          </div>
        </dl>
      </section>

      {/* Card de Preferências de Aparência (Modo Escuro disponível para todos os perfis da CLAI) */}
      <section aria-labelledby="titulo-preferencias-tema" className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-wrap items-center justify-between gap-4 border-b border-slate-100 pb-4">
          <div className="flex items-center gap-3">
            <div className="flex size-11 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-700">
              {modoEscuroAtivo ? (
                <Moon className="size-5" aria-hidden="true" />
              ) : (
                <Sun className="size-5" aria-hidden="true" />
              )}
            </div>
            <div>
              <h2 id="titulo-preferencias-tema" className="text-lg font-bold text-slate-900">
                Aparência e Conforto Visual
              </h2>
              <p className="mt-0.5 text-sm text-slate-600">
                Alterne entre o tema claro e o modo escuro conforme sua preferência de leitura.
              </p>
            </div>
          </div>

          <button
            type="button"
            role="switch"
            aria-checked={modoEscuroAtivo}
            aria-label="Ativar modo escuro"
            onClick={handleAlternarModoEscuro}
            className={`inline-flex items-center gap-2.5 rounded-full border px-3.5 py-1.5 text-xs font-semibold transition focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 ${
              modoEscuroAtivo
                ? 'border-blue-600 bg-blue-600 text-white'
                : 'border-slate-300 bg-slate-100 text-slate-700 hover:bg-slate-200'
            }`}
          >
            <span
              className={`size-2.5 rounded-full transition ${
                modoEscuroAtivo ? 'bg-white' : 'bg-slate-400'
              }`}
              aria-hidden="true"
            />
            {modoEscuroAtivo ? 'Modo Escuro Ativado' : 'Modo Escuro Desativado'}
          </button>
        </div>

        <div className="mt-5 grid gap-4 sm:grid-cols-2">
          <button
            type="button"
            aria-pressed={!modoEscuroAtivo}
            onClick={() => handleSelecionarTema('light')}
            className={`flex items-start gap-3.5 rounded-xl border p-4 text-left transition focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 ${
              !modoEscuroAtivo
                ? 'border-blue-600 bg-blue-50/70 ring-1 ring-blue-600/20'
                : 'border-slate-200 bg-white hover:border-blue-300 hover:bg-slate-50'
            }`}
          >
            <span
              className={`flex size-10 shrink-0 items-center justify-center rounded-lg ${
                !modoEscuroAtivo ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-600'
              }`}
            >
              <Sun className="size-5" aria-hidden="true" />
            </span>
            <div>
              <span className="block text-sm font-bold text-slate-900">Modo Claro</span>
              <span className="mt-0.5 block text-xs text-slate-600">
                Aparência institucional padrão com superfícies claras de alto brilho.
              </span>
            </div>
          </button>

          <button
            type="button"
            aria-pressed={modoEscuroAtivo}
            onClick={() => handleSelecionarTema('dark')}
            className={`flex items-start gap-3.5 rounded-xl border p-4 text-left transition focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 ${
              modoEscuroAtivo
                ? 'border-blue-600 bg-blue-50/70 ring-1 ring-blue-600/20'
                : 'border-slate-200 bg-white hover:border-blue-300 hover:bg-slate-50'
            }`}
          >
            <span
              className={`flex size-10 shrink-0 items-center justify-center rounded-lg ${
                modoEscuroAtivo ? 'bg-blue-600 text-white' : 'bg-slate-100 text-slate-600'
              }`}
            >
              <Moon className="size-5" aria-hidden="true" />
            </span>
            <div>
              <span className="block text-sm font-bold text-slate-900">Modo Escuro</span>
              <span className="mt-0.5 block text-xs text-slate-600">
                Reduz a luminosidade da tela em ambientes com pouca luz, mantendo impressões em fundo claro.
              </span>
            </div>
          </button>
        </div>
      </section>

      {/* Card de Permissões e Perfis de Acesso */}
      <section aria-labelledby="titulo-permissoes" className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="border-b border-slate-100 pb-4">
          <h2 id="titulo-permissoes" className="text-lg font-bold text-slate-900">
            Perfis e Permissões no Sistema
          </h2>
          <p className="mt-0.5 text-sm text-slate-600">
            Detalhamento das permissões concedidas aos perfis atribuídos ao seu usuário.
          </p>
        </div>

        <div className="mt-5 grid gap-4 md:grid-cols-2">
          {dados.roles.map((role) => {
            const info = obterInfoRole(role)
            return (
              <div key={role} className="rounded-xl border border-slate-200 p-5">
                <div className="flex items-center justify-between gap-2">
                  <h3 className="font-semibold text-slate-900">{info.rotulo}</h3>
                  <span className="rounded-full bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700">
                    {info.rotuloCurto}
                  </span>
                </div>
                <p className="mt-1.5 text-sm text-slate-600">{info.descricao}</p>

                <p className="mt-4 text-xs font-semibold uppercase tracking-wide text-slate-500">
                  Ações permitidas:
                </p>
                <ul className="mt-2 space-y-1.5 text-sm text-slate-700">
                  {info.permissoes.map((permissao) => (
                    <li key={permissao} className="flex items-start gap-2">
                      <CheckCircle2 className="mt-0.5 size-4 shrink-0 text-emerald-600" aria-hidden="true" />
                      <span>{permissao}</span>
                    </li>
                  ))}
                </ul>
              </div>
            )
          })}
        </div>
      </section>
    </div>
  )
}
