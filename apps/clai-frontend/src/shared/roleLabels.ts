export interface RoleInfo {
  codigo: string;
  rotulo: string;
  rotuloCurto: string;
  descricao: string;
  permissoes: string[];
}

export const ROLES_MAP: Record<string, RoleInfo> = {
  ROLE_ADMIN: {
    codigo: 'ROLE_ADMIN',
    rotulo: 'Administrador do Sistema',
    rotuloCurto: 'Administrador',
    descricao: 'Acesso administrativo completo ao sistema da CLAI e ao histórico de auditoria.',
    permissoes: [
      'Gerenciar cursos, disciplinas e contas de usuários do campus',
      'Cadastrar, editar, consultar e inativar estudantes',
      'Gerenciar estudos de caso, acompanhamentos, atendimentos, Planos de Ação e PEI/PEA',
      'Consultar o histórico de auditoria do sistema',
    ],
  },
  ROLE_CLAI: {
    codigo: 'ROLE_CLAI',
    rotulo: 'Equipe CLAI',
    rotuloCurto: 'Equipe CLAI',
    descricao: 'Equipe responsável pela triagem, estudo de caso, acompanhamento inclusivo e documentos pedagógicos.',
    permissoes: [
      'Cadastrar e atualizar prontuários de estudantes',
      'Elaborar e editar Estudos de Caso, Planos de Ação e PEI/PEA',
      'Conduzir ciclos de acompanhamento e registrar atendimentos',
    ],
  },
  ROLE_PEDAGOGICO: {
    codigo: 'ROLE_PEDAGOGICO',
    rotulo: 'Equipe Pedagógica',
    rotuloCurto: 'Pedagógico',
    descricao: 'Atuação psicopedagógica e pedagógica no suporte contínuo ao estudante.',
    permissoes: [
      'Registrar e atualizar Estudos de Caso e Planos de Ação',
      'Conduzir acompanhamentos, atendimentos e colaborar na elaboração do PEI/PEA',
    ],
  },
  ROLE_ASSISTENTE: {
    codigo: 'ROLE_ASSISTENTE',
    rotulo: 'Assistente de Alunos',
    rotuloCurto: 'Assistente',
    descricao: 'Apoio biopsicossocial e acompanhamento cotidiano dos estudantes.',
    permissoes: [
      'Consultar estudantes acompanhados e indicadores institucionais',
      'Apoiar o acompanhamento cotidiano junto à equipe da CLAI',
    ],
  },
  ROLE_COORDENADOR: {
    codigo: 'ROLE_COORDENADOR',
    rotulo: 'Coordenador de Curso',
    rotuloCurto: 'Coordenador',
    descricao: 'Articulação acadêmica entre o curso, docentes e a CLAI.',
    permissoes: [
      'Consultar estudantes acompanhados e indicadores preventivos do curso',
      'Acompanhar encaminhamentos pedagógicos e curriculares',
    ],
  },
  ROLE_PROFESSOR: {
    codigo: 'ROLE_PROFESSOR',
    rotulo: 'Docente (Professor)',
    rotuloCurto: 'Docente',
    descricao: 'Professor responsável por disciplinas com adaptações curriculares (PEA) e emissão do RAI.',
    permissoes: [
      'Consultar estudantes e informações acadêmicas',
      'Registrar e atualizar o Relatório de Acompanhamento Individualizado (RAI)',
    ],
  },
  ROLE_DDE: {
    codigo: 'ROLE_DDE',
    rotulo: 'Direção de Ensino (DDE)',
    rotuloCurto: 'DDE',
    descricao: 'Acompanhamento gerencial e institucional das ações inclusivas do campus.',
    permissoes: [
      'Visualizar indicadores consolidados e alertas preventivos no painel gerencial',
    ],
  },
};

export const TODAS_ROLES: RoleInfo[] = Object.values(ROLES_MAP);

export function normalizarCodigoRole(role: string): string {
  const limpo = role.trim().toUpperCase();
  return limpo.startsWith('ROLE_') ? limpo : `ROLE_${limpo}`;
}

export function obterInfoRole(role: string): RoleInfo {
  const chave = normalizarCodigoRole(role);
  return (
    ROLES_MAP[chave] ?? {
      codigo: chave,
      rotulo: role.replace(/^ROLE_/, ''),
      rotuloCurto: role.replace(/^ROLE_/, ''),
      descricao: 'Perfil de acesso atribuído ao usuário no sistema.',
      permissoes: ['Acesso autenticado às funcionalidades autorizadas para este perfil'],
    }
  );
}

export function formatarNomeRole(role: string): string {
  return obterInfoRole(role).rotulo;
}

export function possuiRoleAdmin(roles?: string[] | null): boolean {
  if (!Array.isArray(roles)) return false;
  return roles.some((r) => normalizarCodigoRole(r) === 'ROLE_ADMIN');
}

export function possuiAlgumaRole(
  roles: string[] | null | undefined,
  permitidas: string[],
): boolean {
  if (!Array.isArray(roles)) return false;
  const setPermitidas = new Set(permitidas.map(normalizarCodigoRole));
  return roles.some((r) => setPermitidas.has(normalizarCodigoRole(r)));
}
