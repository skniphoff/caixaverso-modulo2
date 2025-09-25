package Controller;

import Model.Produto;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProdutoController {

    private final List<Produto> listaProdutos = new ArrayList<>();

    public List<Produto> getListaProdutos() {
        return listaProdutos;
    }

    public void cadastrar(Produto produto){
        listaProdutos.add(produto);
    }

    public void listar(){
        listaProdutos.forEach(System.out::println);
    }

    public Optional<Produto> localizarProduto(String nome){
        return listaProdutos.stream()
                .filter(produto -> produto.getNome().equalsIgnoreCase(nome))
                .findFirst();
    }

}
