package br.edu.ifpb.clai.repository;

import br.edu.ifpb.clai.model.Rai;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RaiRepository extends JpaRepository<Rai, Long> {

    List<Rai> findByPeaDisciplinaIdOrderByDataAvaliacaoDescCriadoEmDesc(
        Long peaDisciplinaId
    );
}
