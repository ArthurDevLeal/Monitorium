package monitorium.grupo.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import monitorium.comum.excecao.ArquivoException;
import monitorium.comum.excecao.RegraNegocioException;
import monitorium.comum.sessao.UsuarioLogado;
import monitorium.comum.util.GerarId;
import monitorium.grupo.model.Material;
import monitorium.grupo.model.Mensagem;
import monitorium.grupo.repository.MaterialCSVRepository;
import monitorium.grupo.repository.MensagemCSVRepository;
import monitorium.monitoria.model.Disciplina;
import monitorium.monitoria.service.DisciplinaService;
import monitorium.usuario.model.Aluno;
import monitorium.usuario.model.Monitor;
import monitorium.usuario.model.Usuario;
import monitorium.usuario.repository.UsuarioCsvRepository;

public class GrupoEstudoService {

    private static final Path PASTA_MATERIAIS = Paths.get("dados", "materiais");

    private final MensagemCSVRepository mensagemRepository = new MensagemCSVRepository();
    private final MaterialCSVRepository materialRepository = new MaterialCSVRepository();
    private final DisciplinaService disciplinaService = new DisciplinaService();
    private final UsuarioCsvRepository usuarioRepository = new UsuarioCsvRepository();

    public List<Disciplina> listarDisciplinas() {
        exigirParticipante();
        List<Disciplina> disciplinas = new ArrayList<>(disciplinaService.listar());
        disciplinas.sort(Comparator.comparing(
                Disciplina::getNome, String.CASE_INSENSITIVE_ORDER));
        return disciplinas;
    }

    public Mensagem enviarMensagem(String disciplinaId, String conteudo) {
        Usuario usuario = exigirParticipante();
        exigirDisciplina(disciplinaId);

        if (conteudo == null || conteudo.isBlank()) {
            throw new RegraNegocioException("Digite uma mensagem antes de enviar.");
        }

        Mensagem mensagem = new Mensagem(
                GerarId.gerarId(),
                disciplinaId,
                usuario.getId(),
                conteudo.trim(),
                LocalDateTime.now()
        );
        mensagemRepository.salvar(mensagem);
        return mensagem;
    }

    public List<Mensagem> listarMensagens(String disciplinaId) {
        exigirParticipante();
        exigirDisciplina(disciplinaId);

        List<Mensagem> mensagens = new ArrayList<>();
        for (Mensagem mensagem : mensagemRepository.listarTodos()) {
            if (mensagem.getDisciplinaId().equals(disciplinaId)) {
                mensagens.add(mensagem);
            }
        }
        mensagens.sort(Comparator.comparing(Mensagem::getDataHora));
        return mensagens;
    }

    public Material enviarMaterial(String disciplinaId, File arquivo) {
        Usuario usuario = exigirMonitor();
        exigirDisciplina(disciplinaId);

        if (arquivo == null) {
            throw new RegraNegocioException("Selecione um arquivo para enviar.");
        }

        Path origem = arquivo.toPath().toAbsolutePath().normalize();
        if (!Files.isRegularFile(origem) || !Files.isReadable(origem)) {
            throw new RegraNegocioException("O arquivo selecionado não existe ou não pode ser lido.");
        }

        String nomeOriginal = origem.getFileName().toString();
        if (nomeOriginal.isBlank()) {
            throw new RegraNegocioException("Não foi possível identificar o nome do arquivo.");
        }

        String id = GerarId.gerarId();
        String nomeArmazenado = id + "_" + nomeOriginal;
        Path destino = PASTA_MATERIAIS.resolve(nomeArmazenado).normalize();

        if (!destino.startsWith(PASTA_MATERIAIS.normalize())) {
            throw new RegraNegocioException("Nome de arquivo inválido.");
        }

        try {
            Files.createDirectories(PASTA_MATERIAIS);
            Files.copy(origem, destino);
        } catch (IOException e) {
            throw new ArquivoException("Não foi possível copiar o material para a pasta do sistema.", e);
        }

        String caminhoRelativo = PASTA_MATERIAIS.resolve(nomeArmazenado)
                .toString().replace('\\', '/');
        Material material = new Material(
                id,
                disciplinaId,
                nomeOriginal,
                caminhoRelativo,
                usuario.getId(),
                LocalDateTime.now()
        );

        try {
            materialRepository.salvar(material);
            return material;
        } catch (RuntimeException e) {
            try {
                Files.deleteIfExists(destino);
            } catch (IOException erroAoExcluir) {
                e.addSuppressed(erroAoExcluir);
            }
            throw e;
        }
    }

    public List<Material> listarMateriais(String disciplinaId) {
        exigirParticipante();
        exigirDisciplina(disciplinaId);

        List<Material> materiais = new ArrayList<>();
        for (Material material : materialRepository.listarTodos()) {
            if (material.getDisciplinaId().equals(disciplinaId)) {
                materiais.add(material);
            }
        }
        materiais.sort(Comparator.comparing(Material::getDataEnvio).reversed());
        return materiais;
    }

    public Path caminhoDoMaterial(Material material) {
        exigirParticipante();
        if (material == null) {
            throw new RegraNegocioException("Selecione um material.");
        }

        Path pasta = PASTA_MATERIAIS.toAbsolutePath().normalize();
        Path caminho = Paths.get(material.getCaminhoArquivo()).toAbsolutePath().normalize();
        if (!caminho.startsWith(pasta)) {
            throw new RegraNegocioException("O caminho do material é inválido.");
        }
        if (!Files.isRegularFile(caminho)) {
            throw new ArquivoException("O arquivo deste material não foi encontrado na pasta do sistema.", null);
        }
        return caminho;
    }

    public String nomeDoUsuario(String usuarioId) {
        if (usuarioId == null || usuarioId.isBlank()) {
            return "Usuário desconhecido";
        }
        Usuario usuario = usuarioRepository.buscarPorId(usuarioId);
        return usuario == null ? "Usuário não encontrado" : usuario.getNome();
    }

    private Disciplina exigirDisciplina(String disciplinaId) {
        if (disciplinaId == null || disciplinaId.isBlank()) {
            throw new RegraNegocioException("Selecione uma disciplina.");
        }
        return disciplinaService.buscar(disciplinaId);
    }

    private Usuario exigirParticipante() {
        Usuario usuario = UsuarioLogado.get();
        if (!(usuario instanceof Aluno) && !(usuario instanceof Monitor)) {
            throw new RegraNegocioException(
                    "Somente alunos e monitores podem acessar os grupos de estudo.");
        }
        return usuario;
    }

    private Usuario exigirMonitor() {
        Usuario usuario = UsuarioLogado.get();
        if (!(usuario instanceof Monitor)) {
            throw new RegraNegocioException(
                    "Somente monitores podem compartilhar materiais.");
        }
        return usuario;
    }
}
