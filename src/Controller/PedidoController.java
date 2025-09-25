package Controller;

import Model.Pedido;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoController {

    private final List<Pedido> listaPedidos = new ArrayList<>();

    public void cadastrar(Pedido pedido){
        listaPedidos.add(pedido);
    }

    public List<Pedido> getPedidos(){
        return listaPedidos;
    }

    public Optional<Pedido> localizarPedido(int id){
        return listaPedidos.stream()
                .filter(pedido -> pedido.getId() == id)
                .findFirst();
    }

    public void listarPedidosDoCliente(String cpf) {
        List<Pedido> pedidosDoCliente = listaPedidos.stream()
                .filter(pedido -> pedido.getCliente().getCpf().equals(cpf))
                .toList();

        if (pedidosDoCliente.isEmpty()) {
            System.out.println("⚠️ Nenhum pedido encontrado para o CPF informado.");
        } else {
            pedidosDoCliente.forEach(Pedido::imprimirPedido);
        }
    }

}
