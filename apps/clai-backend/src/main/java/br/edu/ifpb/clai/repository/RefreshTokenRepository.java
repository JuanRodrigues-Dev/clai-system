package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.RefreshToken;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    @EntityGraph(attributePaths = {"usuario", "usuario.roles"})
    Optional<RefreshToken> findByToken(String token);

    List<RefreshToken> findByUsuarioIdAndRevogadoFalse(Long usuarioId);
}
