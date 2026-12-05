package monitorium.sala.repository;

import monitorium.comum.excecao.MonitoriumException;
import monitorium.comum.repository.CsvRepository;
import monitorium.sala.model.Sala;

public class SalaCsvRepository extends CsvRepository<Sala> {

    public SalaCsvRepository() {
        super("sala.csv", "id;nome;localizacao;capacidade");
    }

    @Override
    protected String[] paraCampos(Sala s) {
        return new String[]{
            s.getId(),
            s.getNome(),
            s.getLocalizacao(),
            String.valueOf(s.getCapacidade()),
        };
    }

    @Override
    protected Sala deCampos(String[] s) {
       if (s.length != 4) {
            throw new MonitoriumException("Linha inválida em sala.csv: esperava 4 campos e veio " + s.length);
        }

        String id = s[0];
        String nome = s[1];
        String localizacao = s[2];
        String capacidade = s[3];

        return new Sala(id, nome, localizacao, Integer.parseInt(capacidade));
    }

    @Override
    protected String getId(Sala s) {
        return s.getId();
    }

}
