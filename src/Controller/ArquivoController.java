package Controller;

import Model.Cliente;
import Model.Enum.StatusPedido;
import Model.Pedido;
import Model.Produto;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.Map;

public class ArquivoController {

    public static final String CABECALHO_CLIENTES = "cpf,nome,email";
    public static final String CABECALHO_PRODUTOS = "nome,valor";
    public static final String CABECALHO_PEDIDOS = "id_pedido,data_hora,status,cpf_cliente,nome_cliente,email_cliente,nome_produto,quantidade,valor_unitario,valor_total_item";

    public static boolean erroAolimparCSV(String caminhoArquivo) {
        try (PrintWriter ignored = new PrintWriter(new FileWriter(caminhoArquivo))) {
            return false;
        } catch (IOException e) {
            System.out.println("⚠️ Erro ao limpar arquivo: " + e.getMessage());
            return true;
        }
    }

    public static ClienteController lerClientesCSV(String caminhoArquivo) {
        ClienteController clientes = new ClienteController();

        try (BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            boolean primeiraLinha = true;

            while ((linha = reader.readLine()) != null) {
                if (primeiraLinha) {
                    primeiraLinha = false; // pula cabeçalho
                    continue;
                }

                String[] partes = linha.split(",");
                if (partes.length == 3) {
                    String cpf = partes[0].trim();
                    String nome = partes[1].trim();
                    String email = partes[2].trim();
                    clientes.cadastrar(new Cliente(nome, cpf, email));
                }
            }

            System.out.println("✅ Clientes carregados com sucesso.");

        } catch (IOException e) {
            System.out.println("⚠️ Erro ao ler arquivo de clientes: " + e.getMessage());
        }
        return clientes;
    }

    public static ProdutoController lerProdutosCSV(String caminhoArquivo) {
        ProdutoController produtos = new ProdutoController();

        try (BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            boolean primeiraLinha = true;

            while ((linha = reader.readLine()) != null) {
                if (primeiraLinha) {
                    primeiraLinha = false; // pula cabeçalho
                    continue;
                }

                String[] partes = linha.split(",");
                if (partes.length == 2) {
                    String nome = partes[0].trim();
                    String valorStr = partes[1].trim().replace(",", ".");

                    try {
                        double valor = Double.parseDouble(valorStr);
                        produtos.cadastrar(new Produto(nome, valor));
                    } catch (NumberFormatException e) {
                        System.out.println("⚠️ Valor inválido para produto: " + nome);
                    }
                }
            }

            System.out.println("✅ Produtos carregados com sucesso.");

        } catch (IOException e) {
            System.out.println("⚠️ Erro ao ler arquivo de produtos: " + e.getMessage());
        }
        return produtos;
    }

    public static PedidoController lerPedidosCSV(String caminhoArquivo, ClienteController clientes, ProdutoController produtos) {
        PedidoController pedidos = new PedidoController();
        Map<Integer, Pedido> pedidosMap = new HashMap<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        try (BufferedReader reader = new BufferedReader(new FileReader(caminhoArquivo))) {
            String linha;
            boolean primeiraLinha = true;

            while ((linha = reader.readLine()) != null) {
                if (primeiraLinha) {
                    primeiraLinha = false;
                    continue;
                }

                String[] partes = linha.split(",");
                if (partes.length == 10) {
                    int id = Integer.parseInt(partes[0].trim());
                    LocalDateTime dataHora = LocalDateTime.parse(partes[1].trim(), formatter);
                    StatusPedido status = StatusPedido.valueOf(partes[2].trim());
                    String cpf = partes[3].trim();
                    String nome = partes[4].trim();
                    String email = partes[5].trim();
                    String nomeProduto = partes[6].trim();
                    int quantidade = Integer.parseInt(partes[7].trim());
                    double valorUnitario = Double.parseDouble(partes[8].trim().replace(",", "."));

                    // Localiza cliente ou salva novo se não existir
                    Cliente cliente = clientes.localizarCliente(cpf)
                            .orElseGet(() -> {
                                Cliente novo = new Cliente(nome, cpf, email);
                                clientes.cadastrar(novo);
                                return novo;
                            });

                    // Localiza produto ou salva novo se não existir
                    Produto produto = produtos.localizarProduto(nomeProduto)
                            .orElseGet(() -> {
                                Produto novo = new Produto(nomeProduto, valorUnitario);
                                produtos.cadastrar(novo);
                                return novo;
                            });

                    // Cria ou recupera pedido - mantem temporariamente no map para ler todos os itens do pedido de maneira correta
                    Pedido pedido = pedidosMap.get(id);
                    if (pedido == null) {
                        pedido = new Pedido(cliente, id);
                        pedido.setStatus(status);
                        pedido.setDataHora(dataHora); // precisa de setDataHora()
                        pedidosMap.put(id, pedido);
                        pedidos.cadastrar(pedido);
                    }

                    pedido.adicionarItemCSV(produto, quantidade);
                }
            }

            System.out.println("✅ Pedidos carregados com sucesso.");

        } catch (IOException | NumberFormatException | DateTimeParseException e) {
            System.out.println("⚠️ Erro ao ler pedidos: " + e.getMessage());
        }

        return pedidos;
    }

    public static void salvarClientesCSV(ClienteController clientes, String caminhoArquivo) {
        if (erroAolimparCSV(caminhoArquivo)) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo))) {
            writer.println(CABECALHO_CLIENTES);
            for (Cliente cliente : clientes.getListaClientes()) {
                writer.printf("%s,%s,%s%n",
                        cliente.getCpf(),
                        cliente.getNome(),
                        cliente.getEmail()
                );
            }

            System.out.println("✅ Arquivo de clientes salvo com sucesso.");

        } catch (IOException e) {
            System.out.println("⚠️ Erro ao salvar arquivo de clientes: " + e.getMessage());
        }
    }

    public static void salvarProdutosCSV(ProdutoController produtos, String caminhoArquivo) {
        if (erroAolimparCSV(caminhoArquivo)) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo))) {
            writer.println(CABECALHO_PRODUTOS);

            for (Produto produto : produtos.getListaProdutos()) {
                writer.printf("%s,%s%n",
                        produto.getNome(),
                        produto.getValor()
                );
            }

            System.out.println("✅ Arquivo de produtos salvo com sucesso.");

        } catch (IOException e) {
            System.out.println("⚠️ Erro ao salvar arquivo de produtos: " + e.getMessage());
        }
    }

    public static void salvarPedidosCSV(PedidoController pedidos, String caminhoArquivo) {
        if (erroAolimparCSV(caminhoArquivo)) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(caminhoArquivo))) {
            writer.println(CABECALHO_PEDIDOS);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Pedido pedido : pedidos.getPedidos()) {
                Cliente cliente = pedido.getCliente();

                for (ItemPedido item : pedido.getListaItem()) {
                    Produto produto = item.getProduto();
                    int quantidade = item.getQuantidade();
                    double valorUnitario = produto.getValor();
                    double valorTotalItem = valorUnitario * quantidade;

                    writer.printf("%d,%s,%s,%s,%s,%s,%s,%d,%s,%s%n",
                            pedido.getId(),
                            pedido.getDataHora().format(formatter),
                            pedido.getStatus(),
                            cliente.getCpf(),
                            cliente.getNome(),
                            cliente.getEmail(),
                            produto.getNome(),
                            quantidade,
                            valorUnitario,
                            valorTotalItem
                    );
                }
            }

            System.out.println("✅ Arquivo de pedidos salvo com sucesso.");

        } catch (IOException e) {
            System.out.println("⚠️ Erro ao salvar pedidos: " + e.getMessage());
        }
    }
}
