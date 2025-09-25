package Model;
import Controller.ItemPedido;
import Exceptions.PedidoException;
import Exceptions.StatusPedidoException;
import Model.Enum.StatusPedido;
import Service.EmailService;
import Util.MoedaUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Pedido {

    private final int id;
    private final Cliente cliente;
    private StatusPedido status = StatusPedido.ABERTO;
    private LocalDateTime dataHora = LocalDateTime.now(); // substitui data + hora
    private final List<ItemPedido> listaItem = new ArrayList<>();

    // Formatter personalizado
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public Pedido(Cliente cliente, int id) {
        this.cliente = cliente;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setStatus(StatusPedido status) {
        this.status = status;
    }

    public StatusPedido getStatus() {
        return status;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }

    public void setDataHora(LocalDateTime dataHora){
        this.dataHora = dataHora;
    }

    public List<ItemPedido> getListaItem() {
        return listaItem;
    }

    public double getTotal(){
        return listaItem.stream()
                .mapToDouble(ItemPedido::getTotal)
                .sum();
    }

    public void adicionarItemCSV(Produto produto, Integer quantidade){
        try {
            listaItem.add(new ItemPedido(produto, produto.getValor(), quantidade));
        } catch (StatusPedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public void adicionarItem(Produto produto, Integer quantidade){
        try {
            if(this.validarAlteracaoPedido()) {
                listaItem.add(new ItemPedido(produto, produto.getValor(), quantidade));
            }
        } catch (StatusPedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public void listarItens(){
        listaItem.forEach(
                ItemPedido::imprimirItem
        );
    }

    public void removerItem(String nomeProduto){
        try {
            if (this.validarAlteracaoPedido()) {
                listaItem.removeIf(item -> item.getProduto().getNome().equalsIgnoreCase(nomeProduto));
            }
        } catch (StatusPedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public void atualizarQuantidadeItem(String nomeProduto, int novaQuantidade){
        try {
            if(this.validarAlteracaoPedido()){
                listaItem.stream()
                        .filter(item -> item.getProduto().getNome().equals(nomeProduto))
                        .findFirst()
                        .ifPresent(item -> item.setQuantidade(novaQuantidade));
            }
        } catch (StatusPedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public boolean validarAlteracaoPedido() throws StatusPedidoException{
        if(!this.status.equals(StatusPedido.ABERTO)){
            throw new StatusPedidoException("⚠️ Alteração no pedido só pode ser feita com status Aberto.");
        }
        return true;
    }

    public boolean validarPagamento() throws StatusPedidoException{
        if(status.equals(StatusPedido.AGUARDANDO_PAGAMENTO)){
            return true;
        }
        throw new StatusPedidoException("⚠️ Pagamento só pode ser realizado para pedidos com status " + StatusPedido.AGUARDANDO_PAGAMENTO);
    }

    public boolean validarEntrega() throws StatusPedidoException{
        if(status.equals(StatusPedido.PAGO)){
            return true;
        }
        throw new StatusPedidoException("⚠️ Permitida entrega somente para pedido com status " + StatusPedido.PAGO);
    }

    public boolean validarFinalizacao() throws PedidoException {
        if(!listaItem.isEmpty() && getTotal() > 0){
            return true;
        }else{
            throw new PedidoException("⚠️ Para finalizar, pedido deve ter pelo menos 1 item adicionado.");
        }
    }

    public void finalizar(){
        try{
            if(validarFinalizacao()){
                System.out.println("✅ Pedido finalizado.");
                status = StatusPedido.AGUARDANDO_PAGAMENTO;
                EmailService emailService = new EmailService();
                String assunto = "Finalizaçao de pedido";
                String corpo = "Seu pedido #" + id + " foi finalizado! Estamos aguardando o pagamento.";
                emailService.enviarEmail(cliente.getEmail(), assunto, corpo);
            }else{
                System.out.println("⚠️ Para finalizar pedido deve ter pelo menos 1 item adicionado.");
            }
        } catch (PedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public void pagar(){
        try{
            if(validarPagamento()){
                System.out.println("✅ Pedido pago.");
                status = StatusPedido.PAGO;
                EmailService emailService = new EmailService();
                String assunto = "Confirmação de pagamento";
                String corpo = "Seu pedido #" + id + " foi pago com sucesso! Em breve você receberá a confirmação do envio.";
                emailService.enviarEmail(cliente.getEmail(), assunto, corpo);
            }
        } catch (StatusPedidoException e){
            System.out.println(e.getMessage());
        }
    }

    public void entregar(){
        try {
            if(validarEntrega()){
                System.out.println("✅ Pedido entregue.");
                status = StatusPedido.CONCLUIDO;
                EmailService emailService = new EmailService();
                String assunto = "Seu pedido foi entregue!";
                String corpo = "Pedido #" + id + " chegou ao destino.";
                emailService.enviarEmail(cliente.getEmail(), assunto, corpo);

            }
        } catch (StatusPedidoException e) {
            System.out.println(e.getMessage());
        }
    }

    public void imprimirPedido(){
        System.out.println("* Pedido id " + id + " criado em " + dataHora.format(FORMATTER) + " *");
        System.out.println("Cliente: " + cliente.getNome() + " - CPF: " + cliente.getCpf());
        System.out.println("Status: "+ status);
        System.out.println("=========Lista de Itens=========");
        listarItens();
        System.out.println("--------------------------------");
        System.out.println("Total: "+ MoedaUtil.formatarMoeda(getTotal()));
    }

    @Override
    public String toString() {
        return "Model.Pedido{" +
                "cliente=" + cliente +
                ", id Pedido=" + id +
                ", status=" + status +
                ", dataHora=" + dataHora.format(FORMATTER) +
                ", listaItem=" + listaItem +
            '}';

    }
}