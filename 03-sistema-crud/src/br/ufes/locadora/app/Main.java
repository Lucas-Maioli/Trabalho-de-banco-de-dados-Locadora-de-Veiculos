package br.ufes.locadora.app;

import br.ufes.locadora.dao.ClienteDAO;
import br.ufes.locadora.model.Cliente;
import br.ufes.locadora.model.Endereco;

import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final ClienteDAO clienteDAO = new ClienteDAO();
    private static final DateTimeFormatter FORMATO_BR = DateTimeFormatter
            .ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    public static void main(String[] args) {
        int opcao = -1;
        while (opcao != 0) {
            System.out.println("\n==========================================");
            System.out.println("  LOCADORA DE VEÍCULOS - MÓDULO CLIENTES  ");
            System.out.println("==========================================");
            System.out.println("1 - Cadastrar novo cliente (Create)");
            System.out.println("2 - Listar todos os clientes (Read)");
            System.out.println("3 - Buscar cliente por ID (Read)");
            System.out.println("4 - Atualizar contato/endereço por ID (Update)");
            System.out.println("5 - Excluir/Inativar cliente (Delete)");
            System.out.println("0 - Sair");
            System.out.print("Escolha uma opção: ");

            try {
                opcao = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida.");
                continue;
            }

            try {
                switch (opcao) {
                    case 1 -> cadastrar();
                    case 2 -> listar();
                    case 3 -> buscarPorId();
                    case 4 -> atualizar();
                    case 5 -> excluir();
                    case 0 -> System.out.println("Encerrando o sistema...");
                    default -> System.out.println("Opção inválida.");
                }
            } catch (Exception e) {
                System.err.println("Erro na operação: " + e.getMessage());
            }
        }
        sc.close();
    }

    private static void cadastrar() throws SQLException {
        Cliente c = new Cliente();
        System.out.println("\n--- Novo Cliente ---");
        System.out.print("Nome completo: ");
        c.setNomeCliente(sc.nextLine());
        System.out.print("CPF (11 dígitos): ");
        c.setNuCpf(sc.nextLine());
        System.out.print("RG: ");
        c.setNuRg(sc.nextLine());
        c.setDtNascimento(lerDataBr("Data de nascimento (DD/MM/AAAA): "));
        System.out.print("Telefone com DDD (11 dígitos): ");
        c.setNuTelefone(sc.nextLine());
        System.out.print("E-mail: ");
        c.setDsEmail(sc.nextLine());
        System.out.print("Número CNH (11 dígitos): ");
        c.setNuCnh(sc.nextLine());
        System.out.print("Categoria CNH (B, C, D, E, AB, AC, AD, AE): ");
        c.setTpCategoriaCnh(sc.nextLine().toUpperCase());
        c.setDtValidadeCnh(lerDataBr("Validade CNH (DD/MM/AAAA): "));
        c.setDtPrimeiraHabilitacao(lerDataBr("Data 1ª Habilitação (DD/MM/AAAA): "));

        System.out.println("--- Endereço ---");
        System.out.print("Logradouro: ");
        String log = sc.nextLine();
        System.out.print("Número: ");
        String num = sc.nextLine();
        System.out.print("Complemento (opcional): ");
        String comp = sc.nextLine();
        if (comp.isBlank()) comp = null;
        System.out.print("Bairro: ");
        String bairro = sc.nextLine();
        System.out.print("Cidade: ");
        String cidade = sc.nextLine();
        System.out.print("UF (2 letras): ");
        String uf = sc.nextLine().toUpperCase();
        System.out.print("CEP (8 dígitos): ");
        String cep = sc.nextLine();

        c.setEndereco(new Endereco(log, num, comp, bairro, cidade, uf, cep));
        clienteDAO.inserir(c);
        System.out.println("Cliente cadastrado com ID: " + c.getIdCliente());
    }

    private static void listar() throws SQLException {
        List<Cliente> clientes = clienteDAO.listarTodos();
        System.out.println("\n--- Lista de Clientes (" + clientes.size() + ") ---");
        for (Cliente c : clientes) {
            System.out.printf("ID: %d | Nome: %s | CPF: %s | CNH: %s (%s) | Cidade: %s/%s | Situação: %s%n",
                    c.getIdCliente(), c.getNomeCliente(), mascararCpf(c.getNuCpf()),
                    c.getNuCnh(), c.getTpCategoriaCnh(),
                    c.getEndereco().getNomeCidade(), c.getEndereco().getSgUf(),
                    c.getTpSituacao());
        }
    }

    private static void buscarPorId() throws SQLException {
    System.out.print("\nInforme o ID do cliente: ");
    int id = lerInteiro();
    Cliente c = clienteDAO.buscarPorId(id);
    if (c == null) {
        System.out.println("Cliente não encontrado.");
        return;
    }
    exibirDetalhes(c);
}

private static void atualizar() throws SQLException {
    System.out.print("\nInforme o ID do cliente que deseja atualizar: ");
    int id = lerInteiro();
    Cliente c = clienteDAO.buscarPorId(id);
    if (c == null) {
        System.out.println("Cliente não encontrado.");
        return;
    }
    System.out.println("Editando: " + c.getNomeCliente() + " (ID: " + c.getIdCliente() + ")");
    System.out.print("Novo telefone (" + c.getNuTelefone() + "): ");
    String tel = sc.nextLine();
    if (!tel.isBlank()) c.setNuTelefone(tel);

    System.out.print("Novo e-mail (" + c.getDsEmail() + "): ");
    String email = sc.nextLine();
    if (!email.isBlank()) c.setDsEmail(email);

    Endereco e = c.getEndereco();
    System.out.print("Novo logradouro (" + e.getDsLogradouro() + "): ");
    String log = sc.nextLine();
    if (!log.isBlank()) e.setDsLogradouro(log);

    System.out.print("Novo número (" + e.getNuLogradouro() + "): ");
    String num = sc.nextLine();
    if (!num.isBlank()) e.setNuLogradouro(num);

    System.out.print("Novo bairro (" + e.getNomeBairro() + "): ");
    String bairro = sc.nextLine();
    if (!bairro.isBlank()) e.setNomeBairro(bairro);

    System.out.print("Nova cidade (" + e.getNomeCidade() + "): ");
    String cidade = sc.nextLine();
    if (!cidade.isBlank()) e.setNomeCidade(cidade);

    System.out.print("Nova UF (" + e.getSgUf() + "): ");
    String uf = sc.nextLine().toUpperCase();
    if (!uf.isBlank()) e.setSgUf(uf);

    System.out.print("Novo CEP (" + e.getNuCep() + "): ");
    String cep = sc.nextLine();
    if (!cep.isBlank()) e.setNuCep(cep);

    if (clienteDAO.atualizarContatoEEndereco(c)) {
        System.out.println("Dados atualizados com sucesso!");
    }
}

private static int lerInteiro() {
    while (true) {
        try {
            return Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.print("Digite um número inteiro válido: ");
        }
    }
}
    private static void excluir() throws SQLException {
        System.out.print("\nInforme o ID do cliente para exclusão: ");
        int id = Integer.parseInt(sc.nextLine());
        String resultado = clienteDAO.excluirOuInativar(id);
        System.out.println(resultado);
    }

    private static void exibirDetalhes(Cliente c) {
        Endereco e = c.getEndereco();
        System.out.println("\n--- Detalhes do Cliente ---");
        System.out.println("ID: " + c.getIdCliente());
        System.out.println("Nome: " + c.getNomeCliente());
        System.out.println("CPF: " + c.getNuCpf() + " | RG: " + c.getNuRg());
        System.out.println("Nascimento: " + formatarDataBr(c.getDtNascimento()));
        System.out.println("Telefone: " + c.getNuTelefone() + " | E-mail: " + c.getDsEmail());
        System.out.println("CNH: " + c.getNuCnh() + " (Cat. " + c.getTpCategoriaCnh()
                + ", Validade: " + formatarDataBr(c.getDtValidadeCnh())
                + ", 1ª Hab.: " + formatarDataBr(c.getDtPrimeiraHabilitacao()) + ")");
        System.out.println("Endereço: " + e.getDsLogradouro() + ", " + e.getNuLogradouro()
                + (e.getDsComplemento() != null ? " - " + e.getDsComplemento() : "")
                + " - " + e.getNomeBairro() + ", " + e.getNomeCidade() + "/" + e.getSgUf()
                + " (CEP: " + e.getNuCep() + ")");
        System.out.println("Situação: " + c.getTpSituacao());
    }

    private static Date lerDataBr(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            String entrada = sc.nextLine().trim();
            try {
                LocalDate data = LocalDate.parse(entrada, FORMATO_BR);
                return Date.valueOf(data);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida! Use o formato DD/MM/AAAA (ex.: 15/03/1995).");
            }
        }
    }

    private static String formatarDataBr(Date data) {
        if (data == null) return "";
        return data.toLocalDate().format(FORMATO_BR);
    }

    
    private static String mascararCpf(String cpf) {
        if (cpf == null || cpf.length() != 11) return cpf;
        return "***." + cpf.substring(3, 6) + "." + cpf.substring(6, 9) + "-**";
    }
}