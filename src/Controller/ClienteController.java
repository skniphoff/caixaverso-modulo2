package Controller;

import Model.Cliente;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClienteController {

    private final List<Cliente> listaClientes = new ArrayList<>();

    public List<Cliente> getListaClientes() {
        return listaClientes;
    }

    public void cadastrar(Cliente cliente){
        listaClientes.add(cliente);
    }

    public void listar(){
        listaClientes.forEach(System.out::println);
    }

    public Optional<Cliente> localizarCliente(String cpf){
        return listaClientes.stream()
                .filter(cliente -> cliente.getCpf().equals(cpf))
                .findFirst();
    }

}
