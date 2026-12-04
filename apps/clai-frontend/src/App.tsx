import { lazy, Suspense } from 'react'
import { Navigate, Route, Routes } from 'react-router-dom'
import { LoaderCircle } from 'lucide-react'
import LoginPage from './features/auth/LoginPage'
import ProtectedRoute from './features/auth/ProtectedRoute'
import Layout from './shared/Layout'

const InicioPage = lazy(() => import('./features/inicio/InicioPage'))
const EstudantesListPage = lazy(() => import('./features/estudantes/EstudantesListPage'))
const EstudanteFormPage = lazy(() => import('./features/estudantes/EstudanteFormPage'))
const EstudanteDetalhePage = lazy(() => import('./features/estudantes/EstudanteDetalhePage'))
const ProntuariosPage = lazy(() => import('./features/estudantes/ProntuariosPage'))
const InformacoesAcademicasPage = lazy(() => import('./features/academico/InformacoesAcademicasPage'))
const AuditoriaPage = lazy(() => import('./features/auditoria/AuditoriaPage'))
const UsuariosPage = lazy(() => import('./features/usuarios/UsuariosPage'))
const MeuPerfilPage = lazy(() => import('./features/auth/MeuPerfilPage'))

function CarregandoPagina() {
  return (
    <div
      role="status"
      className="flex flex-col items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm"
    >
      <LoaderCircle className="size-7 animate-spin text-blue-600" aria-hidden="true" />
      <p className="text-sm font-medium text-slate-600">Carregando tela…</p>
    </div>
  )
}

export default function App() {
  return (
    <Suspense fallback={<CarregandoPagina />}>
      <Routes>
        <Route path="/login" element={<LoginPage />} />

        <Route element={<ProtectedRoute />}>
          <Route element={<Layout />}>
            <Route path="/inicio" element={<InicioPage />} />
            <Route path="/estudantes" element={<EstudantesListPage />} />
            <Route path="/estudantes/novo" element={<EstudanteFormPage />} />
            <Route path="/estudantes/:matricula" element={<EstudanteDetalhePage />} />
            <Route path="/estudantes/:matricula/editar" element={<EstudanteFormPage />} />
            <Route path="/prontuarios" element={<ProntuariosPage />} />
            <Route path="/informacoes-academicas" element={<InformacoesAcademicasPage />} />
            <Route path="/auditoria" element={<AuditoriaPage />} />
            <Route path="/usuarios" element={<UsuariosPage />} />
            <Route path="/perfil" element={<MeuPerfilPage />} />
          </Route>
        </Route>

        <Route path="*" element={<Navigate to="/estudantes" replace />} />
      </Routes>
    </Suspense>
  )
}
