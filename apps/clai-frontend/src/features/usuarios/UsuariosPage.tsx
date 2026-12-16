import { useCallback, useEffect, useState, type FormEvent } from 'react';
import {
  AlertCircle,
  CheckCircle2,
  LoaderCircle,
  Mail,
  Plus,
  Shield,
  UserCheck,
  UserPlus,
  UserX,
} from 'lucide-react';
import { usuarioService, type UsuarioGestao } from './usuarioService';
import { TODAS_ROLES, formatarNomeRole } from '../../shared/roleLabels';
import { extractErrorMessage } from '../../shared/errorHelper';
import { Paginacao } from '../../shared/Paginacao';
import { ConfirmarSenhaModal } from '../../shared/ConfirmarSenhaModal';

export default function UsuariosPage() {
  const [usuarios, setUsuarios] = useState<UsuarioGestao[]>([]);
  const [paginaAtual, setPaginaAtual] = useState(1);
  const [tamanhoPagina, setTamanhoPagina] = useState(10);
  const [totalUsuarios, setTotalUsuarios] = useState(0);
  const [totalPaginas, setTotalPaginas] = useState(1);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [sucesso, setSucesso] = useState<string | null>(null);

  const [usuarioParaInativar, setUsuarioParaInativar] = useState<UsuarioGestao | null>(null);
  const [confirmacaoCarregando, setConfirmacaoCarregando] = useState(false);
  const [erroConfirmacao, setErroConfirmacao] = useState<string | null>(null);

  const [exibirForm, setExibirForm] = useState(false);
  const [salvando, setSalvando] = useState(false);
  const [email, setEmail] = useState('');
  const [senha, setSenha] = useState('');
  const [rolesSelecionadas, setRolesSelecionadas] = useState<string[]>(['ROLE_CLAI']);

  const carregarUsuarios = useCallback(async () => {
    setCarregando(true);
    setErro(null);
    try {
      const pagina = await usuarioService.listarPaginado(paginaAtual, tamanhoPagina);
      setUsuarios(pagina.itens);
      setTotalUsuarios(pagina.total);
      setTotalPaginas(pagina.totalPaginas);
    } catch (err) {
      setErro(
        extractErrorMessage(
          err,
          'A gestão de usuários e perfis é restrita aos Administradores do Sistema.',
        ),
      );
    } finally {
      setCarregando(false);
    }
  }, [paginaAtual, tamanhoPagina]);

  useEffect(() => {
    void carregarUsuarios();
  }, [carregarUsuarios]);

  function alternarRole(codigo: string) {
    setRolesSelecionadas((prev) =>
      prev.includes(codigo) ? prev.filter((r) => r !== codigo) : [...prev, codigo],
    );
  }

  async function handleCriarUsuario(e: FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setErro(null);
    setSucesso(null);

    if (rolesSelecionadas.length === 0) {
      setErro('Selecione pelo menos um perfil de acesso para o novo usuário.');
      return;
    }

    setSalvando(true);
    try {
      await usuarioService.criar({
        email: email.trim(),
        senha,
        roles: rolesSelecionadas,
      });
      setSucesso(`Usuário ${email.trim()} cadastrado com sucesso!`);
      setEmail('');
      setSenha('');
      setRolesSelecionadas(['ROLE_CLAI']);
      setExibirForm(false);
      await carregarUsuarios();
    } catch (err) {
      setErro(extractErrorMessage(err, 'Não foi possível cadastrar o usuário.'));
    } finally {
      setSalvando(false);
    }
  }

  async function handleAlternarStatus(usuario: UsuarioGestao) {
    setErro(null);
    setSucesso(null);

    if (usuario.ativo) {
      setErroConfirmacao(null);
      setUsuarioParaInativar(usuario);
      return;
    }

    try {
      const atualizado = await usuarioService.alterarStatus(usuario.id, true);
      setUsuarios((prev) => prev.map((u) => (u.id === atualizado.id ? atualizado : u)));
      setSucesso(`Conta ${atualizado.email} reativada com sucesso.`);
    } catch (err) {
      setErro(extractErrorMessage(err, 'Nao foi possivel alterar o status do usuario.'));
    }
  }

  function fecharConfirmacao() {
    if (confirmacaoCarregando) return;

    setUsuarioParaInativar(null);
    setErroConfirmacao(null);
  }

  async function handleConfirmarInativacao(senhaConfirmacao: string) {
    if (!usuarioParaInativar) return;

    setConfirmacaoCarregando(true);
    setErroConfirmacao(null);

    try {
      const atualizado = await usuarioService.alterarStatus(
        usuarioParaInativar.id,
        false,
        senhaConfirmacao,
      );

      setUsuarios((prev) => prev.map((u) => (u.id === atualizado.id ? atualizado : u)));
      setSucesso(`Conta ${atualizado.email} inativada com sucesso.`);
      setUsuarioParaInativar(null);
    } catch (err) {
      setErroConfirmacao(
        extractErrorMessage(err, 'Nao foi possivel inativar o usuario.'),
      );
    } finally {
      setConfirmacaoCarregando(false);
    }
  }

  return (
    <div className="space-y-6">
      <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">
        <div className="flex flex-wrap items-start justify-between gap-4">
          <div className="flex items-start gap-3.5">
            <span className="flex size-12 shrink-0 items-center justify-center rounded-xl bg-blue-50 text-blue-600">
              <Shield className="size-6" aria-hidden="true" />
            </span>
            <div>
              <h2 className="text-lg font-bold text-slate-900">
                Usuários e Perfis de Acesso
              </h2>
              <p className="mt-1 max-w-2xl text-sm text-slate-600">
                Cadastre profissionais da Equipe CLAI, Pedagógico, Docentes, Coordenadores e
                Direção de Ensino, definindo os perfis de permissão de cada conta.
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={() => {
              setErro(null);
              setSucesso(null);
              setExibirForm((v) => !v);
            }}
            className="inline-flex items-center gap-2 rounded-lg bg-blue-600 px-4 py-2.5 text-xs font-semibold text-white shadow-xs transition hover:bg-blue-700"
          >
            <Plus className="size-4" aria-hidden="true" />
            {exibirForm ? 'Fechar formulário' : 'Novo Usuário'}
          </button>
        </div>

        {erro && (
          <div
            role="alert"
            className="mt-4 flex items-center gap-2.5 rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
          >
            <AlertCircle className="size-4 shrink-0" aria-hidden="true" />
            <span>{erro}</span>
          </div>
        )}

        {sucesso && (
          <div className="mt-4 flex items-center justify-between gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-4 py-3 text-sm text-emerald-800">
            <span className="inline-flex items-center gap-2">
              <CheckCircle2 className="size-4 shrink-0" aria-hidden="true" />
              {sucesso}
            </span>
            <button
              type="button"
              onClick={() => setSucesso(null)}
              className="text-xs font-semibold hover:underline"
            >
              Fechar
            </button>
          </div>
        )}

        {exibirForm && (
          <form
            onSubmit={handleCriarUsuario}
            className="mt-5 space-y-4 rounded-xl border border-blue-100 bg-blue-50/40 p-5"
          >
            <div className="flex items-center gap-2 text-sm font-bold text-slate-900">
              <UserPlus className="size-4 text-blue-600" aria-hidden="true" />
              Cadastrar Novo Profissional
            </div>

            <div className="grid gap-4 sm:grid-cols-2">
              <div>
                <label
                  htmlFor="usuario-email"
                  className="block text-xs font-semibold text-slate-700"
                >
                  E-mail institucional *
                </label>
                <input
                  id="usuario-email"
                  type="email"
                  required
                  placeholder="Ex.: professor@ifpb.edu.br"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
                />
              </div>

              <div>
                <label
                  htmlFor="usuario-senha"
                  className="block text-xs font-semibold text-slate-700"
                >
                  Senha inicial (mín. 6 caracteres) *
                </label>
                <input
                  id="usuario-senha"
                  type="password"
                  required
                  minLength={6}
                  placeholder="Digite uma senha temporária"
                  value={senha}
                  onChange={(e) => setSenha(e.target.value)}
                  className="mt-1 w-full rounded-lg border border-slate-300 bg-white px-3 py-2 text-sm text-slate-900 focus:border-blue-600 focus:ring-2 focus:ring-blue-600/20 focus:outline-none"
                />
              </div>
            </div>

            <div>
              <p className="text-xs font-semibold text-slate-700">
                Perfis de acesso atribuídos *
              </p>
              <div className="mt-2 grid gap-2 sm:grid-cols-2 lg:grid-cols-3">
                {TODAS_ROLES.map((role) => {
                  const marcada = rolesSelecionadas.includes(role.codigo);
                  return (
                    <label
                      key={role.codigo}
                      className={`flex cursor-pointer items-start gap-2.5 rounded-lg border p-3 text-xs transition ${
                        marcada
                          ? 'border-blue-500 bg-white ring-1 ring-blue-500'
                          : 'border-slate-200 bg-white/80 hover:border-slate-300'
                      }`}
                    >
                      <input
                        type="checkbox"
                        checked={marcada}
                        onChange={() => alternarRole(role.codigo)}
                        className="mt-0.5 rounded border-slate-300 text-blue-600 focus:ring-blue-600"
                      />
                      <span>
                        <span className="block font-semibold text-slate-900">{role.rotulo}</span>
                        <span className="mt-0.5 block text-[11px] text-slate-500">
                          {role.descricao}
                        </span>
                      </span>
                    </label>
                  );
                })}
              </div>
            </div>

            <div className="flex justify-end gap-2 pt-2">
              <button
                type="button"
                onClick={() => setExibirForm(false)}
                className="rounded-lg border border-slate-300 bg-white px-4 py-2 text-xs font-semibold text-slate-700 hover:bg-slate-50"
              >
                Cancelar
              </button>
              <button
                type="submit"
                disabled={salvando}
                className="rounded-lg bg-blue-600 px-4 py-2 text-xs font-semibold text-white hover:bg-blue-700 disabled:opacity-60"
              >
                {salvando ? 'Cadastrando...' : 'Criar Conta'}
              </button>
            </div>
          </form>
        )}
      </section>

      {carregando ? (
        <div
          role="status"
          className="flex flex-col items-center justify-center gap-2 rounded-xl border border-slate-200 bg-white px-6 py-16 text-center shadow-sm"
        >
          <LoaderCircle className="size-8 animate-spin text-blue-600" aria-hidden="true" />
          <p className="font-semibold text-slate-800">Carregando usuários cadastrados…</p>
        </div>
      ) : (
        <section className="overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
          <div className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-b border-slate-200 bg-slate-50 text-xs font-bold uppercase tracking-wider text-slate-600">
                  <th className="px-5 py-3.5">E-mail / Login</th>
                  <th className="px-5 py-3.5">Perfis de Acesso</th>
                  <th className="px-5 py-3.5">Situação</th>
                  <th className="px-5 py-3.5 text-right">Ações</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {usuarios.map((u) => (
                  <tr key={u.id} className="transition hover:bg-slate-50/70">
                    <td className="px-5 py-3.5 font-semibold text-slate-900">
                      <span className="inline-flex items-center gap-2">
                        <Mail className="size-4 text-blue-600" aria-hidden="true" />
                        {u.email}
                      </span>
                    </td>
                    <td className="px-5 py-3.5">
                      <div className="flex flex-wrap gap-1.5">
                        {u.roles.map((r) => (
                          <span
                            key={r}
                            className="inline-flex rounded-full border border-blue-200 bg-blue-50 px-2.5 py-0.5 text-xs font-semibold text-blue-700"
                          >
                            {formatarNomeRole(r)}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="px-5 py-3.5">
                      <span
                        className={`inline-flex rounded-full border px-2.5 py-0.5 text-xs font-semibold ${
                          u.ativo
                            ? 'border-emerald-200 bg-emerald-50 text-emerald-700'
                            : 'border-slate-200 bg-slate-100 text-slate-600'
                        }`}
                      >
                        {u.ativo ? 'Ativo' : 'Inativo'}
                      </span>
                    </td>
                    <td className="px-5 py-3.5 text-right">
                      <button
                        type="button"
                        onClick={() => void handleAlternarStatus(u)}
                        className={`inline-flex items-center gap-1.5 rounded-lg border px-3 py-1.5 text-xs font-semibold transition ${
                          u.ativo
                            ? 'border-red-200 bg-red-50 text-red-700 hover:bg-red-100'
                            : 'border-emerald-200 bg-emerald-50 text-emerald-700 hover:bg-emerald-100'
                        }`}
                      >
                        {u.ativo ? (
                          <>
                            <UserX className="size-3.5" aria-hidden="true" />
                            Inativar
                          </>
                        ) : (
                          <>
                            <UserCheck className="size-3.5" aria-hidden="true" />
                            Reativar
                          </>
                        )}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <Paginacao
            paginaAtual={paginaAtual}
            totalPaginas={totalPaginas}
            totalItens={totalUsuarios}
            itensNaPagina={usuarios.length}
            tamanhoPagina={tamanhoPagina}
            rotuloSingular="usuário"
            rotuloPlural="usuários"
            ariaLabel="Paginação de usuários"
            onMudarPagina={setPaginaAtual}
            onMudarTamanho={(novoTamanho) => {
              setTamanhoPagina(novoTamanho);
              setPaginaAtual(1);
            }}
          />
        </section>
      )}
      <ConfirmarSenhaModal
        aberto={usuarioParaInativar !== null}
        titulo="Confirmar inativacao de usuario"
        descricao={
          usuarioParaInativar
            ? `Informe sua senha para inativar a conta de ${usuarioParaInativar.email}.`
            : undefined
        }
        carregando={confirmacaoCarregando}
        erro={erroConfirmacao}
        onConfirmar={handleConfirmarInativacao}
        onFechar={fecharConfirmacao}
      />
    </div>
  );
}
