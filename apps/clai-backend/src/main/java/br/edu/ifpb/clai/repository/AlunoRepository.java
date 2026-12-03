
package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Aluno;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface AlunoRepository extends JpaRepository<Aluno, UUID>, JpaSpecificationExecutor<Aluno> {

    Optional<Aluno> findByMatriculaAndAtivoTrue(String matricula);

    Page<Aluno> findByAtivoTrue(Pageable pageable);

    boolean existsByMatricula(String matricula);

    Optional<Aluno> findByMatricula(String matricula);

    long countByAtivoTrue();
}
