package Controller;

import Model.Produto;
import Util.MoedaUtil;

public class ItemPedido {

    private final Produto produto;
    private final double valorProduto;
    private int quantidade;

    public ItemPedido(Produto produto, double valorProduto, int quantidade) {
        this.produto = produto;
        this.valorProduto = valorProduto;
        this.quantidade = quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public Produto getProduto() {
        return produto;
    }

    public double getTotal() {
        return valorProduto * quantidade;
    }

    public void imprimirItem(){
        System.out.println(produto.getNome() + " - " + MoedaUtil.formatarMoeda(valorProduto));
        System.out.println("   Quantidade: " + getQuantidade());
        System.out.println("   Valor: " + MoedaUtil.formatarMoeda(getTotal()));
    }

    @Override
    public String toString() {
        return "Controller.ItemPedido{" +
                "produto=" + produto +
                ", valorProduto=" + MoedaUtil.formatarMoeda(valorProduto) +
                ", quantidade=" + quantidade +
                ", valor Total=" + MoedaUtil.formatarMoeda(valorProduto * quantidade) +
                '}';
    }
}
