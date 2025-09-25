package Model;

import Util.MoedaUtil;

public class Produto {

    private final String nome;
    private double valor;

    public Produto(String nome, double valor) {
        this.nome = nome;
        this.valor = valor;
    }

    public String getNome() {
        return nome;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Model.Produto{" +
                "nome='" + nome + '\'' +
                ", valor=" + MoedaUtil.formatarMoeda(valor) +
                '}';
    }
}
