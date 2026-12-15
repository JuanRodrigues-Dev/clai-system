package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    @EntityGraph(attributePaths = "roles")
    Optional<Usuario> findByEmail(String email);

    boolean existsByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = "roles")
    List<Usuario> findAllByOrderByEmailAsc();

    @Override
    @EntityGraph(attributePaths = "roles")
    Page<Usuario> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "roles")
    Page<Usuario> findByEmailContainingIgnoreCase(String email, Pageable pageable);

    @Query(
            value = """
                    SELECT r.nome
                    FROM roles r
                    INNER JOIN users_roles ur ON ur.role_id = r.id
                    WHERE ur.usuario_id = :usuarioId
                    ORDER BY r.nome
                    """,
            nativeQuery = true)
    List<String> findRoleNamesByUsuarioId(@Param("usuarioId") Long usuarioId);
}
