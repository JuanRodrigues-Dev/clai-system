package br.edu.ifpb.clai.service;

import br.edu.ifpb.clai.config.Auditar;
import br.edu.ifpb.clai.model.Role;
import br.edu.ifpb.clai.model.Usuario;
import br.edu.ifpb.clai.model.dto.UsuarioCreateRequest;
import br.edu.ifpb.clai.model.dto.UsuarioGestaoResponse;
import br.edu.ifpb.clai.repository.RoleRepository;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import br.edu.ifpb.clai.service.exception.ConflitoDeDadosException;
import br.edu.ifpb.clai.service.exception.RecursoNaoEncontradoException;
import br.edu.ifpb.clai.service.exception.RegraDeNegocioException;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final ConfirmacaoSenhaService confirmacaoSenhaService;

    public UsuarioService(
            UsuarioRepository usuarioRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            ConfirmacaoSenhaService confirmacaoSenhaService) {
        this.usuarioRepository = usuarioRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.confirmacaoSenhaService = confirmacaoSenhaService;
    }

    @Auditar(recurso = "USUARIO", acao = "LEITURA")
    @Transactional(readOnly = true)
    public List<UsuarioGestaoResponse> listarTodos() {
        return usuarioRepository.findAllByOrderByEmailAsc().stream()
                .map(UsuarioGestaoResponse::fromEntity)
                .toList();
    }

    @Auditar(recurso = "USUARIO", acao = "LEITURA")
    @Transactional(readOnly = true)
    public Page<UsuarioGestaoResponse> listarPaginado(String busca, Pageable pageable) {
        Page<Usuario> pagina = (busca != null && !busca.isBlank())
                ? usuarioRepository.findByEmailContainingIgnoreCase(busca.trim(), pageable)
                : usuarioRepository.findAll(pageable);
        return pagina.map(UsuarioGestaoResponse::fromEntity);
    }

    @Auditar(recurso = "USUARIO", acao = "CRIACAO")
    @Transactional
    public UsuarioGestaoResponse criar(UsuarioCreateRequest request) {
        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new ConflitoDeDadosException("Já existe um usuário cadastrado com este e-mail.");
        }

        Set<Role> rolesEntidades = resolverRoles(request.roles());
        Usuario novoUsuario = new Usuario(emailNormalizado, passwordEncoder.encode(request.senha()));
        novoUsuario.definirRoles(rolesEntidades);

        Usuario salvo = usuarioRepository.save(novoUsuario);
        return UsuarioGestaoResponse.fromEntity(salvo);
    }

    @Auditar(recurso = "USUARIO", acao = "ATUALIZACAO")
    @Transactional
    public UsuarioGestaoResponse alterarStatus(
            Long id,
            boolean ativo,
            String emailUsuarioLogado,
            String senha) {
        Usuario usuario = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        if (!ativo && emailUsuarioLogado != null && usuario.getEmail().equalsIgnoreCase(emailUsuarioLogado.trim())) {
            throw new RegraDeNegocioException("Você não pode inativar a sua própria conta de administrador.");
        }

        if (!ativo) {
            confirmacaoSenhaService.validarSenhaUsuarioAutenticado(senha);
        }

        usuario.setAtivo(ativo);
        Usuario salvo = usuarioRepository.save(usuario);
        if (!ativo) {
            refreshTokenService.revogarTodosDoUsuario(salvo.getId() != null ? salvo.getId() : id);
        }
        return UsuarioGestaoResponse.fromEntity(salvo);
    }

    private Set<Role> resolverRoles(List<String> nomesRoles) {
        Set<Role> resolvidas = new LinkedHashSet<>();
        for (String raw : nomesRoles) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String normalizado = raw.trim().toUpperCase();
            if (!normalizado.startsWith("ROLE_")) {
                normalizado = "ROLE_" + normalizado;
            }
            String nomeFinal = normalizado;
            Role role = roleRepository.findByNome(nomeFinal)
                    .orElseThrow(() -> new RegraDeNegocioException("Perfil de acesso inválido: " + nomeFinal));
            resolvidas.add(role);
        }
        if (resolvidas.isEmpty()) {
            throw new RegraDeNegocioException("Selecione ao menos um perfil de acesso válido.");
        }
        return resolvidas;
    }
}
