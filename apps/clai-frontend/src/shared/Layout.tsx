import { useEffect } from 'react'
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom'
import {
  BookOpen,
  ClipboardList,
  Home,
  LogOut,
  ShieldCheck,
  User,
  Users,
} from 'lucide-react'
import { useAuth } from '../features/auth/useAuth'
import claiLogo from '../assets/clai-logo.svg'

const links = [
  { to: '/inicio', label: 'Início', icon: Home },
  { to: '/estudantes', label: 'Estudantes', icon: Users },
  { to: '/prontuarios', label: 'Prontuários', icon: ClipboardList },
  { to: '/informacoes-academicas', label: 'Informações Acadêmicas', icon: BookOpen },
  { to: '/auditoria', label: 'Auditoria (LGPD)', icon: ShieldCheck },
]
const titulos: Record<string, string> = {
  '/inicio': 'Início',
  '/estudantes': 'Estudantes',
  '/estudantes/novo': 'Cadastrar estudante',
  '/prontuarios': 'Central de Prontuários',
  '/informacoes-academicas': 'Informações Acadêmicas',
  '/auditoria': 'Trilha de Auditoria (LGPD)',
  '/perfil': 'Meu perfil e permissões',
}

// fixo na Sprint 1 (único usuário: administrador global)
const NOME_USUARIO = 'Administrador'

function linkClass({ isActive }: { isActive: boolean }) {
  return `flex items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium transition focus:outline-none focus-visible:ring-2 focus-visible:ring-white ${
    isActive ? 'bg-blue-600 text-white' : 'text-blue-100 hover:bg-white/10'
  }`
}
function Avatar() {
  return (
    <span className="flex size-9 shrink-0 items-center justify-center rounded-full bg-blue-600 text-white">
      <User className="size-5" aria-hidden="true" />
    </span>
  )
}

export default function Layout() {
  const { signOut } = useAuth()
  const navigate = useNavigate()
  const { pathname } = useLocation()
  const titulo =
    titulos[pathname] ??
    (pathname.endsWith('/editar')
      ? 'Editar estudante'
      : pathname.startsWith('/estudantes/')
        ? 'Prontuário do estudante'
        : 'CLAI')

  useEffect(() => {
    document.title = `${titulo} · CLAI`
  }, [titulo])

  async function handleSignOut() {
    await signOut()
    navigate('/login', { replace: true })
  }

  return (
    <div className="min-h-screen bg-slate-50 lg:grid lg:grid-cols-[16rem_1fr]">
      {/* Sidebar (telas grandes) */}
      <aside className="sticky top-0 hidden h-screen flex-col bg-clai-950 px-4 py-6 text-white lg:flex">
        <img
          src={claiLogo}
          alt="CLAI"
          className="mb-8 h-14 w-auto self-start brightness-0 invert"
        />

        <nav aria-label="Principal" className="flex flex-1 flex-col gap-1">
          {links.map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} className={linkClass}>
              <Icon className="size-5" aria-hidden="true" />
              {label}
            </NavLink>
          ))}
        </nav>

        <div className="border-t border-white/10 pt-4">
          <NavLink
            to="/perfil"
            className={({ isActive }) =>
              `mb-2 flex items-center gap-3 rounded-lg px-3 py-2 transition focus:outline-none focus-visible:ring-2 focus-visible:ring-white ${
                isActive ? 'bg-blue-600 text-white' : 'text-white hover:bg-white/10'
              }`
            }
          >
            <Avatar />
            <div className="min-w-0 flex-1">
              <p className="truncate text-sm font-semibold">{NOME_USUARIO}</p>
              <p className="truncate text-xs text-blue-200">Ver perfil e permissões</p>
            </div>
          </NavLink>
          <button
              type="button"
              onClick={handleSignOut}
              className="flex w-full items-center gap-3 rounded-lg px-3 py-2.5 text-sm font-medium text-blue-100 transition hover:bg-white/10 focus:outline-none focus-visible:ring-2 focus-visible:ring-white"
            >
              <LogOut className="size-5" aria-hidden="true" />
              Sair
          </button>
       </div>
      </aside>

      <div className="flex min-w-0 flex-col">
        {/* Barra superior (telas pequenas): navegação + sair */}
        <div className="flex items-center justify-between bg-clai-950 px-4 py-3 text-white lg:hidden">
          <nav aria-label="Principal" className="flex flex-wrap gap-1">
            {links.map(({ to, label, icon: Icon }) => (
              <NavLink key={to} to={to} className={linkClass}>
                <Icon className="size-5" aria-hidden="true" />
                {label}
              </NavLink>
            ))}
          </nav>
          <div className="flex items-center gap-1">
            <NavLink
              to="/perfil"
              aria-label="Meu perfil e permissões"
              className="rounded-lg p-2 text-blue-100 hover:bg-white/10 focus:outline-none focus-visible:ring-2 focus-visible:ring-white"
            >
              <User className="size-5" aria-hidden="true" />
            </NavLink>
            <button
              type="button"
              onClick={handleSignOut}
              aria-label="Sair"
              className="rounded-lg p-2 text-blue-100 hover:bg-white/10 focus:outline-none focus-visible:ring-2 focus-visible:ring-white"
            >
              <LogOut className="size-5" aria-hidden="true" />
            </button>
          </div>
        </div>

        {/* Cabeçalho: título da página + usuário */}
        <header className="flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 lg:px-8">
          <h1 className="text-xl font-bold text-clai-950 lg:text-2xl">{titulo}</h1>
          <NavLink
            to="/perfil"
            className="hidden items-center gap-3 rounded-lg px-2.5 py-1.5 transition hover:bg-slate-100 focus:outline-none focus-visible:ring-2 focus-visible:ring-blue-600 lg:flex"
          >
            <Avatar />
            <span className="text-sm font-semibold text-slate-800">{NOME_USUARIO}</span>
          </NavLink>
        </header>

        <main className="mx-auto w-full max-w-6xl flex-1 px-4 py-6 lg:px-8 lg:py-8">
          <Outlet />
        </main>
      </div>
    </div>
  )
}
