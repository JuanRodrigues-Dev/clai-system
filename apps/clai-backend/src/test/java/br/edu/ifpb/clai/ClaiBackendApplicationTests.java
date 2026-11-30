package br.edu.ifpb.clai;

import br.edu.ifpb.clai.repository.AcompanhamentoRepository;
import br.edu.ifpb.clai.repository.AlunoRepository;
import br.edu.ifpb.clai.repository.AtendimentoRepository;
import br.edu.ifpb.clai.repository.CursoRepository;
import br.edu.ifpb.clai.repository.DisciplinaRepository;
import br.edu.ifpb.clai.repository.EstudoDeCasoRepository;
import br.edu.ifpb.clai.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest(properties = """
        spring.autoconfigure.exclude=\
        org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration,\
        org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration,\
        org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration,\
        org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration
        """)
class ClaiBackendApplicationTests {

    @MockitoBean
    private AcompanhamentoRepository acompanhamentoRepository;

    @MockitoBean
    private AlunoRepository alunoRepository;

    @MockitoBean
    private AtendimentoRepository atendimentoRepository;

    @MockitoBean
    private CursoRepository cursoRepository;

    @MockitoBean
    private DisciplinaRepository disciplinaRepository;

    @MockitoBean
    private EstudoDeCasoRepository estudoDeCasoRepository;

    @MockitoBean
    private UsuarioRepository usuarioRepository;

	@Test
	void contextLoads() {
	}

}
