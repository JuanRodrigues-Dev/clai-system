package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.PeaDisciplina;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PeaDisciplinaRepository extends JpaRepository<PeaDisciplina, Long> {

    List<PeaDisciplina> findByPeiId(Long peiId);

    Optional<PeaDisciplina> findByIdAndPeiId(Long id, Long peiId);

    boolean existsByPeiIdAndDisciplinaId(Long peiId, Long disciplinaId);
}
