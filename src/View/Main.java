package View;

import Controller.ArquivoController;
import Controller.ClienteController;
import Controller.PedidoController;
import Model.Pedido;
import Controller.ProdutoController;
import Model.Cliente;
import Model.Produto;
import Util.LeitorUtil;

import java.util.Scanner;

public class Main {

    private static final String CAMINHO_CLIENTES = "clientes.csv";
    private static final String CAMINHO_PRODUTOS = "produtos.csv";
    private static final String CAMINHO_PEDIDOS = "pedidos.csv";

    private static final Scanner sc = new Scanner(System.in);
    private static ClienteController clientes = new ClienteController();
    private static ProdutoController produtos = new ProdutoController();
    private static PedidoController pedidos = new PedidoController();
    private static Pedido pedidoAtual;
    private static Cliente clienteAtual;
    private static Produto produtoAtual;

    public static void main(String[] args) {
        carregarDadosCSV();
        inicializarDados();
        menuPrincipal();
        sc.close();
        salvarDadosCSV();
    }

    private static void inicializarDados(){
        pedidoAtual = null;
        clienteAtual = null;
        produtoAtual = null;
    }

    private static void menuPrincipal(){
        int op;
        do {
            inicializarDados();
            System.out.println("\n=== E-Commerce - Menu Principal ===");
            System.out.println("1) Clientes");
            System.out.println("2) Produtos");
            System.out.println("3) Pedidos");
            System.out.println("0) Sair");
            System.out.print("Opção: ");
            op = LeitorUtil.readInt(sc);
            switch (op) {
                case 1 -> menuCliente();
                case 2 -> menuProduto();
                case 3 -> menuPedido();
                case 0 -> System.out.println("Encerrando...");
                default -> System.out.println("⚠️ Opção inválida.");
            }
        } while (op != 0);
    }

    private static void menuCliente(){
        int op;
        do {
            String cpfAtual = (clienteAtual == null) ? "" : " (CPF " + clienteAtual.getCpf() + ")";
            System.out.println("\n=== E-Commerce - Clientes ===");
            System.out.println("1) Cadastrar novo cliente");
            System.out.println("2) Localizar cliente (por CPF)");
            System.out.println("3) Listar clientes");
            System.out.println("4) Atualizar nome do cliente" + cpfAtual);
            System.out.println("5) Atualizar email do cliente" + cpfAtual);
            System.out.println("0) Voltar ao menu principal");
            System.out.print("Opção: ");
            op = LeitorUtil.readInt(sc);
            switch (op) {
                case 1 -> cadastrarCliente();
                case 2 -> localizarCliente();
                case 3 -> clientes.listar();
                case 4 -> executarSeClienteSelecionado(Main::atualizarNomeCliente);
                case 5 -> executarSeClienteSelecionado(Main::atualizarEmailCliente);
                case 0 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("⚠️ Opção inválida.");
            }
        } while (op != 0);
    }

    private static void executarSeClienteSelecionado(Runnable acao) {
        if (clienteAtual != null) {
            acao.run();
        } else {
            System.out.println("Nenhum cliente selecionado. Use a opção 2 para localizar.");
        }
    }

    private static void menuProduto(){
        int op;
        do {
            String nomeProdutoAtual = (produtoAtual == null) ? "" : " (" + produtoAtual.getNome() + ")";
            System.out.println("\n=== E-Commerce - Produtos ===");
            System.out.println("1) Cadastrar novo produto");
            System.out.println("2) Localizar produto");
            System.out.println("3) Listar produtos");
            System.out.println("4) Atualizar preço do produto" + nomeProdutoAtual);
            System.out.println("0) Voltar ao menu principal");
            System.out.print("Opção: ");
            op = LeitorUtil.readInt(sc);
            switch (op) {
                case 1 -> cadastrarProduto();
                case 2 -> localizarProduto();
                case 3 -> produtos.listar();
                case 4 -> executarSeProdutoSelecionado(Main::atualizarPrecoProduto);
                case 0 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("⚠️ Opção inválida.");
            }
        } while (op != 0);
    }

    private static void executarSeProdutoSelecionado(Runnable acao) {
        if (produtoAtual != null) {
            acao.run();
        } else {
            System.out.println("⚠️ Nenhum produto selecionado. Use a opção 2 para localizar.");
        }
    }

    private static void menuPedido(){
        int op;
        do {
            String idAtual = pedidoAtual == null ? "" : "(Pedido ID " + pedidoAtual.getId() + ")";
            System.out.println("\n=== E-Commerce - Pedidos ===");
            System.out.println("1) Cadastrar novo pedido");
            System.out.println("2) Localizar pedido (por número do pedido)");
            System.out.println("3) Listar pedidos de um cliente (por CPF)");
            System.out.println("4) Adicionar itens" + idAtual);
            System.out.println("5) Remover itens" + idAtual);
            System.out.println("6) Alterar quantidade" + idAtual);
            System.out.println("7) Finalizar Pedido"+ idAtual);
            System.out.println("8) Realizar Pagamento"+ idAtual);
            System.out.println("9) Realizar Entrega"+ idAtual);
            System.out.println("0) Voltar ao menu principal");
            System.out.print("Opção: ");
            op = LeitorUtil.readInt(sc);
            switch (op) {
                case 1 -> criarPedido();
                case 2 -> localizarPedido();
                case 3 -> listarPedidosCliente();
                case 4 -> executarSePedidoSelecionado(Main::adicionarItem);
                case 5 -> executarSePedidoSelecionado(Main::removerItem);
                case 6 -> executarSePedidoSelecionado(Main::atualizarQuantidadeItem);
                case 7 -> executarSePedidoSelecionado(Main::finalizarPedido);
                case 8 -> executarSePedidoSelecionado(Main::pagarPedido);
                case 9 -> executarSePedidoSelecionado(Main::entregarPedido);
                case 0 -> System.out.println("Voltando ao menu principal...");
                default -> System.out.println("⚠️ Opção inválida.");
            }
        } while (op != 0);
    }

    private static void executarSePedidoSelecionado(Runnable acao) {
        if (pedidoAtual != null) {
            acao.run();
        } else {
            System.out.println("⚠️ Nenhum pedido selecionado. Use a opção 2 para localizar.");
        }
    }

    private static void carregarDadosCSV() {
        System.out.println("Inicializando...");
        System.out.println("Carregando dados do CSV...");
        clientes = ArquivoController.lerClientesCSV(CAMINHO_CLIENTES);
        produtos = ArquivoController.lerProdutosCSV(CAMINHO_PRODUTOS);
        pedidos = ArquivoController.lerPedidosCSV(CAMINHO_PEDIDOS, clientes, produtos);
    }

    private static void salvarDadosCSV() {
        System.out.println("Salvando dados no CSV...");
        ArquivoController.salvarClientesCSV(clientes, CAMINHO_CLIENTES);
        ArquivoController.salvarProdutosCSV(produtos, CAMINHO_PRODUTOS);
        ArquivoController.salvarPedidosCSV(pedidos, CAMINHO_PEDIDOS);
    }

    private static void cadastrarCliente() {
        System.out.print("Nome: ");
        String nome = sc.nextLine().trim();
        System.out.print("CPF: ");
        String cpf = sc.nextLine().trim();
        System.out.print("Email: ");
        String email = sc.nextLine().trim();
        if (nome.isEmpty() || cpf.isEmpty() || email.isEmpty()) {
            System.out.println("⚠️ Nome, CPF e email são obrigatórios.");
            return;
        }
        clienteAtual = clientes.localizarCliente(cpf).orElse(null);
        if (clienteAtual != null) {
            System.out.println("⚠️ Cliente com esse CPF já está cadastrado:");
            System.out.println("Nome: " + clienteAtual.getNome());
            System.out.println("CPF: " + clienteAtual.getCpf());
            System.out.println("Email: " + clienteAtual.getEmail());
        } else {
            clienteAtual = new Cliente(nome, cpf, email);
            clientes.cadastrar(clienteAtual);
            System.out.println("✅ Cliente cadastrado com sucesso:");
            System.out.println("Nome: " + nome);
            System.out.println("CPF: " + cpf);
            System.out.println("Email: " + email);
        }
    }

    private static void localizarCliente() {
        System.out.print("Informe o CPF do cliente: ");
        String cpf = sc.nextLine().trim();
        if (cpf.isEmpty()) {
            System.out.println("⚠️ CPF do cliente obrigatório para busca.");
            return;
        }
        clienteAtual = clientes.localizarCliente(cpf).orElse(null);
        if (clienteAtual != null) {
            System.out.println("✅ Cliente localizado.");
            System.out.println(clienteAtual);
        } else {
            System.out.println("⚠️ Cliente não localizado. Selecione a opção 1 para cadastrar.");
        }
    }

    private static void atualizarNomeCliente() {
        System.out.print("Dados Atuais: ");
        System.out.println(clienteAtual);
        System.out.print("Informe o novo nome: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) {
            System.out.println("⚠️ Nome do cliente obrigatório para alteração.");
            return;
        }
        clienteAtual.setNome(nome);
        System.out.println("✅ Nome atualizado com sucesso.");
        System.out.println(clienteAtual);
    }

    private static void atualizarEmailCliente() {
        System.out.print("Dados Atuais: ");
        System.out.println(clienteAtual);
        System.out.print("Informe o novo email: ");
        String email = sc.nextLine().trim();
        if (email.isEmpty()) {
            System.out.println("⚠️ Email do cliente obrigatório para alteração.");
            return;
        }
        clienteAtual.setEmail(email);
        System.out.println("✅ Email atualizado com sucesso.");
        System.out.println(clienteAtual);
    }

    private static void cadastrarProduto() {
        System.out.print("Nome do produto: ");
        String nome = sc.nextLine().trim();
        System.out.print("Preço: ");
        double preco = LeitorUtil.readDouble(sc);
        if (nome.isEmpty()) {
            System.out.println("⚠️ Nome e preço são obrigatórios.");
            return;
        }
        try {
            if (preco <= 0) {
                System.out.println("⚠️ O preço deve ser maior que zero.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Preço inválido. Digite um número válido.");
            return;
        }
        produtoAtual = produtos.localizarProduto(nome).orElse(null);
        if (produtoAtual != null) {
            System.out.println("⚠️ Produto com esse nome já está cadastrado:");
            System.out.println("Nome: " + produtoAtual.getNome());
            System.out.println("Preço: " + produtoAtual.getValor());
        } else {
            produtoAtual = new Produto(nome, preco);
            produtos.cadastrar(produtoAtual);
            System.out.println("✅ Produto cadastrado com sucesso:");
            System.out.println("Nome: " + nome);
            System.out.println("Preço: " + preco);
        }
    }

    private static void localizarProduto() {
        System.out.print("Informe o nome do produto: ");
        String nome = sc.nextLine().trim();
        if (nome.isEmpty()) {
            System.out.println("⚠️ Nome do produto obrigatório para busca.");
            return;
        }
        produtoAtual = produtos.localizarProduto(nome).orElse(null);
        if (produtoAtual != null) {
            System.out.println("✅ Produto localizado:");
            System.out.println(produtoAtual);
        } else {
            System.out.println("⚠️ Produto não localizado. Selecione a opção 1 para cadastrar.");
        }
    }

    private static void atualizarPrecoProduto() {
        System.out.print("Dados Atuais: ");
        System.out.println(produtoAtual);
        System.out.print("Informe o novo preço: ");
        double novoPreco = LeitorUtil.readDouble(sc);
        try {
            if (novoPreco <= 0) {
                System.out.println("⚠️ O preço deve ser maior que zero.");
                return;
            }

            produtoAtual.setValor(novoPreco);
            System.out.println("✅ Preço atualizado com sucesso:");
            System.out.println("Nome: " + produtoAtual.getNome());
            System.out.println("Novo preço: " + produtoAtual.getValor());

        } catch (NumberFormatException e) {
            System.out.println("⚠️ Preço inválido. Digite um número válido.");
        }
    }

    private static void criarPedido() {
        System.out.print("CPF do cliente: ");
        String cpf = sc.nextLine().trim();

        Cliente cliente = clientes.localizarCliente(cpf).orElse(null);
        if (cliente == null) {
            System.out.println("⚠️ Cliente não localizado. Volte ao menu Cliente para cadastrar.");
            return;
        }

        int id = pedidos.getPedidos().stream()
                .mapToInt(Pedido::getId)
                .max()
                .orElse(0) + 1;

        pedidoAtual = new Pedido(cliente, id);
        pedidos.cadastrar(pedidoAtual);
        System.out.println("✅ Pedido cadastrado com sucesso:");
        pedidoAtual.imprimirPedido();
    }

    private static void localizarPedido() {
        System.out.print("Informe a ID do pedido: ");
        int id = LeitorUtil.readInt(sc);
        pedidoAtual = pedidos.localizarPedido(id).orElse(null);
        if (pedidoAtual != null) {
            System.out.println("✅ Pedido localizado:");
            pedidoAtual.imprimirPedido();
        } else {
            System.out.println("⚠️ Pedido não localizado. Selecione a opção 1 para criar um novo.");
        }
    }

    private static void listarPedidosCliente(){
        pedidoAtual = null;
        System.out.print("CPF do cliente: ");
        String cpf = sc.nextLine().trim();
        Cliente cliente = clientes.localizarCliente(cpf).orElse(null);
        if (cliente == null) {
            System.out.println("⚠️ Cliente não localizado. Volte ao menu Cliente para cadastrar.");
            return;
        }
        pedidos.listarPedidosDoCliente(cliente.getCpf());
    }

    private static void adicionarItem() {
        System.out.print("Nome do produto: ");
        String nome = sc.nextLine().trim();
        Produto produto = produtos.localizarProduto(nome).orElse(null);
        if (produto == null) {
            System.out.println("⚠️ Produto não localizado. Volte ao menu Produto para cadastrar.");
            return;
        }
        System.out.print("Quantidade: ");
        int qtd = LeitorUtil.readInt(sc);
        if (qtd <= 0) {
            System.out.println("⚠️ Quantidade inválida.");
            return;
        }
        pedidoAtual.adicionarItem(produto, qtd);
        System.out.println("✅ Item adicionado.");
        pedidoAtual.imprimirPedido();
    }

    private static void removerItem() {
        System.out.print("Nome do produto a remover: ");
        String nome = sc.nextLine().trim();
        Produto produto = produtos.localizarProduto(nome).orElse(null);
        if (produto == null) {
            System.out.println("⚠️ Produto não localizado no pedido.");
            return;
        }
        pedidoAtual.removerItem(nome);
        System.out.println("✅ Item removido.");
        pedidoAtual.imprimirPedido();
    }

    private static void atualizarQuantidadeItem() {
        System.out.print("Nome do produto: ");
        String nome = sc.nextLine().trim();
        Produto produto = produtos.localizarProduto(nome).orElse(null);
        if (produto == null) {
            System.out.println("⚠️ Produto não localizado no pedido.");
            return;
        }
        System.out.print("Nova quantidade: ");
        int qtd = LeitorUtil.readInt(sc);
        if (qtd <= 0) {
            System.out.println("⚠️ Quantidade inválida.");
            return;
        }
        pedidoAtual.atualizarQuantidadeItem(produto.getNome(), qtd);
        System.out.println("Quantidade atualizada.");
        pedidoAtual.imprimirPedido();
    }

    private static void pagarPedido() {
        pedidoAtual.pagar();
    }

    private static void entregarPedido() {
        pedidoAtual.entregar();
    }

    private static void finalizarPedido() {
        pedidoAtual.finalizar();
    }


}
