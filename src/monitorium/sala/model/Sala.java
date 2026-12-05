package monitorium.sala.model;


import monitorium.comum.util.Exigir;

public class Sala {
    private final String id;
    private String nome; // ex: "Lab. Software
    private String localizacao; // ex: "3º andar do módulo 2"
    private int capacidade;

    public Sala(String id, String nome, String localizacao, int capacidade) {
        this.id = Exigir.exigir(id, "id");
        this.nome = Exigir.exigir(nome, "nome");
        this.localizacao = Exigir.exigir(localizacao, "localização");
        this.capacidade = Exigir.exigir(capacidade, "capacidade");
    }

    public String getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLocalizacao() {
        return localizacao;
    }
    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public int getCapacidade() {
        return capacidade;
    }
    public void setCapacidade(int capacidade) {
        this.capacidade = capacidade;
    }

   
 
    
}
