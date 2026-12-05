package monitorium.grupo.repository;

import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.repository.CsvRepository;
import monitorium.grupo.model.Mensagem;
import java.time.LocalDateTime;

public class MensagemCSVRepository extends CsvRepository<Mensagem> {

    public MensagemCSVRepository() {
        super("mensagens.csv", "id;disciplinaId;usuarioId;conteudo;dataHora");
    }

    @Override
    protected String[] paraCampos(Mensagem mensagem) {
        return new String[]{
            mensagem.getId(),
            mensagem.getDisciplinaId(),
            mensagem.getUsuarioId(),
            mensagem.getConteudo(),
            mensagem.getDataHora().toString()
        };
    }

    @Override
    protected Mensagem deCampos(String[] campos) {
        if (campos.length != 5) {
            throw new MonitoriumException(
                    "Linha inválida em mensagens.csv: esperava 5 campos e veio "
                    + campos.length);
        }

        try {
            return new Mensagem(
                    campos[0],
                    campos[1],
                    campos[2],
                    campos[3],
                    LocalDateTime.parse(campos[4])
            );
        } catch (RuntimeException e) {
            throw new MonitoriumException(
                    "Não foi possível interpretar uma mensagem de mensagens.csv.", e);
        }
    }

    @Override
    protected String getId(Mensagem mensagem) {
        return mensagem.getId();
    }
}
