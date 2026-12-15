
package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Disciplina;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface DisciplinaRepository extends JpaRepository<Disciplina, Long>, JpaSpecificationExecutor<Disciplina> {

    List<Disciplina> findByAtivoTrue();

    List<Disciplina> findByCursoIdAndAtivoTrue(Long cursoId);

    Page<Disciplina> findByCursoIdAndAtivoTrue(Long cursoId, Pageable pageable);

    Optional<Disciplina> findByIdAndAtivoTrue(Long id);

    boolean existsByNomeIgnoreCaseAndCursoId(String nome, Long cursoId);

    boolean existsByNomeIgnoreCaseAndCursoIdAndIdNot(
        String nome,
        Long cursoId,
        Long id
    );
}
