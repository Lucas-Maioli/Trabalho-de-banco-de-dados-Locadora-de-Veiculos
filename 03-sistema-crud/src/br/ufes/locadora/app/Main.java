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
                e.printStackTrace();
            }
        }
        sc.close();
    }

    private static void cadastrar() throws SQLException {
        Cliente c = new Cliente();
        System.out.println("\n--- Novo Cliente ---");
        System.out.print("Nome completo: ");
        String nome;
        do {
            nome = sc.nextLine().trim();
            if (nome.isEmpty()) {
                System.out.println("Nome obrigatório! Digite novamente.");
            }
        } while (nome.isEmpty());
        c.setNomeCliente(nome);

        System.out.print("CPF (11 dígitos): ");
        String cpf;
        do {
            cpf = sc.nextLine().trim();
            if (!cpf.matches("\\d{11}")) {
                System.out.println("CPF inválido! Digite exatamente 11 números.");
            }
        } while (!cpf.matches("\\d{11}"));
        c.setNuCpf(cpf);
        System.out.print("RG: ");
        String rg;
        do {
            rg = sc.nextLine().trim();
            if (rg.isEmpty() || rg.length() > 14) {
                System.out.println("RG inválido! Informe um RG com até 14 caracteres.");
            }
        } while (rg.isEmpty() || rg.length() > 14);
        c.setNuRg(rg);
        Date nascimento;
        do {
            nascimento = lerDataBr("Data de nascimento (DD/MM/AAAA): ");
            if (!nascimento.toLocalDate().isBefore(LocalDate.now())) {
                System.out.println("Data de nascimento inválida! Informe uma data anterior a hoje.");
            }
        } while (!nascimento.toLocalDate().isBefore(LocalDate.now()));

        c.setDtNascimento(nascimento);
        System.out.print("Telefone com DDD (11 dígitos): ");
        String telefone;
        do {
            telefone = sc.nextLine().trim();
            if (!telefone.matches("\\d{11}")) {
                System.out.println("Telefone inválido! Digite exatamente 11 números.");
            }
        } while (!telefone.matches("\\d{11}"));
        c.setNuTelefone(telefone);
        System.out.print("E-mail: ");
        String email;
        do {
            email = sc.nextLine().trim();
            if (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.out.println("E-mail inválido! Digite um endereço válido ou deixe vazio.");
            }
        } while (!email.isEmpty() && !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"));
        c.setDsEmail(email.isEmpty() ? null : email);
        System.out.print("Número CNH (11 dígitos): ");
        String cnh;
        do {
            cnh = sc.nextLine().trim();
            if (!cnh.matches("\\d{11}")) {
                System.out.println("CNH inválida! Digite exatamente 11 números.");
            }
        } while (!cnh.matches("\\d{11}"));
        c.setNuCnh(cnh);
        System.out.print("Categoria CNH (B, C, D, E, AB, AC, AD, AE): ");
        String categoria;
        do {
            categoria = sc.nextLine().trim().toUpperCase();
            if (!List.of("B", "C", "D", "E", "AB", "AC", "AD", "AE").contains(categoria)) {
                System.out.println("Categoria inválida! Informe B, C, D, E, AB, AC, AD ou AE.");
            }
        } while (!List.of("B", "C", "D", "E", "AB", "AC", "AD", "AE").contains(categoria));
        c.setTpCategoriaCnh(categoria);
        c.setDtValidadeCnh(lerDataBr("Validade CNH (DD/MM/AAAA): "));

        Date primeiraHabilitacao;
        do {
            primeiraHabilitacao = lerDataBr("Data 1ª Habilitação (DD/MM/AAAA): ");

            if (!primeiraHabilitacao.toLocalDate().isAfter(nascimento.toLocalDate())) {
                System.out.println("Data inválida! A primeira habilitação deve ser posterior ao nascimento.");
            }
        } while (!primeiraHabilitacao.toLocalDate().isAfter(nascimento.toLocalDate()));

        c.setDtPrimeiraHabilitacao(primeiraHabilitacao);
        System.out.println("--- Endereço ---");
        System.out.print("Logradouro: ");
        String log;
        do {
            log = sc.nextLine().trim();
            if (log.isEmpty() || log.length() > 100) {
                System.out.println("Logradouro inválido! Informe um texto de 1 a 100 caracteres.");
            }
        } while (log.isEmpty() || log.length() > 100);
        System.out.print("Número: ");
        String num;
        do {
            num = sc.nextLine().trim();
            if (num.isEmpty() || num.length() > 10) {
                System.out.println("Número inválido! Informe de 1 a 10 caracteres.");
            }
        } while (num.isEmpty() || num.length() > 10);
        System.out.print("Complemento (opcional): ");
        String comp = sc.nextLine().trim();

        if (comp.length() > 50) {
            do {
                System.out.println("Complemento inválido! Informe até 50 caracteres ou deixe vazio.");
                System.out.print("Complemento: ");
                comp = sc.nextLine().trim();
            } while (comp.length() > 50);
        }

        if (comp.isEmpty()) {
            comp = null;
        }
        System.out.print("Bairro: ");
        String bairro;
        do {
            bairro = sc.nextLine().trim();
            if (bairro.isEmpty() || bairro.length() > 60) {
                System.out.println("Bairro inválido! Informe de 1 a 60 caracteres.");
            }
        } while (bairro.isEmpty() || bairro.length() > 60);
        System.out.print("Cidade: ");
        String cidade;
        do {
            cidade = sc.nextLine().trim();
            if (cidade.isEmpty() || cidade.length() > 60) {
                System.out.println("Cidade inválida! Informe de 1 a 60 caracteres.");
            }
        } while (cidade.isEmpty() || cidade.length() > 60);
        System.out.print("UF (2 letras): ");
        String uf;
        List<String> ufs = List.of(
                "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES",
                "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR",
                "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC",
                "SP", "SE", "TO"
        );

        do {
            uf = sc.nextLine().trim().toUpperCase();
            if (!ufs.contains(uf)) {
                System.out.println("UF inválida! Informe a sigla de um estado brasileiro.");
            }
        } while (!ufs.contains(uf));
        System.out.print("CEP (8 dígitos): ");
        String cep;
        do {
            cep = sc.nextLine().trim();
            if (!cep.matches("\\d{8}")) {
                System.out.println("CEP inválido! Digite exatamente 8 números.");
            }
        } while (!cep.matches("\\d{8}"));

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
        String tel;
        do {
            tel = sc.nextLine().trim();
            if (!tel.isEmpty() && !tel.matches("\\d{11}")) {
                System.out.println("Telefone inválido! Digite exatamente 11 números ou pressione Enter para manter o atual.");
            }
        } while (!tel.isEmpty() && !tel.matches("\\d{11}"));

        if (!tel.isEmpty()) {
            c.setNuTelefone(tel);
        }

        System.out.print("Novo e-mail (" + c.getDsEmail() + "): ");
        String email;
        do {
            email = sc.nextLine().trim();

            if (!email.isEmpty() && (email.length() > 100 ||
                    !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))) {
                System.out.println("E-mail inválido! Digite um endereço válido com até 100 caracteres ou pressione Enter para manter o atual.");
            }
        } while (!email.isEmpty() && (email.length() > 100 ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")));

        if (!email.isEmpty()) {
            c.setDsEmail(email);
        }

        Endereco e = c.getEndereco();
        System.out.print("Novo logradouro (" + e.getDsLogradouro() + "): ");
        String log;
        do {
            log = sc.nextLine().trim();
            if (!log.isEmpty() && log.length() > 100) {
                System.out.println("Logradouro inválido! Informe até 100 caracteres ou pressione Enter para manter o atual.");
            }
        } while (!log.isEmpty() && log.length() > 100);

        if (!log.isEmpty()) {
            e.setDsLogradouro(log);
        }

        System.out.print("Novo número (" + e.getNuLogradouro() + "): ");
        String num;
        do {
            num = sc.nextLine().trim();
            if (!num.isEmpty() && num.length() > 10) {
                System.out.println("Número inválido! Informe até 10 caracteres ou pressione Enter para manter o atual.");
            }
        } while (!num.isEmpty() && num.length() > 10);

        if (!num.isEmpty()) {
            e.setNuLogradouro(num);
        }

        System.out.print("Novo bairro (" + e.getNomeBairro() + "): ");
        String bairro;
        do {
            bairro = sc.nextLine().trim();
            if (!bairro.isEmpty() && bairro.length() > 60) {
                System.out.println("Bairro inválido! Informe até 60 caracteres ou pressione Enter para manter o atual.");
            }
        } while (!bairro.isEmpty() && bairro.length() > 60);

        if (!bairro.isEmpty()) {
            e.setNomeBairro(bairro);
        }

        System.out.print("Nova cidade (" + e.getNomeCidade() + "): ");
        String cidade;
        do {
            cidade = sc.nextLine().trim();
            if (!cidade.isEmpty() && cidade.length() > 60) {
                System.out.println("Cidade inválida! Informe até 60 caracteres ou pressione Enter para manter a atual.");
            }
        } while (!cidade.isEmpty() && cidade.length() > 60);

        if (!cidade.isEmpty()) {
            e.setNomeCidade(cidade);
        }

        System.out.print("Nova UF (" + e.getSgUf() + "): ");
        String uf;
        List<String> ufs = List.of(
                "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES",
                "GO", "MA", "MT", "MS", "MG", "PA", "PB", "PR",
                "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC",
                "SP", "SE", "TO"
        );

        do {
            uf = sc.nextLine().trim().toUpperCase();
            if (!uf.isEmpty() && !ufs.contains(uf)) {
                System.out.println("UF inválida! Informe uma sigla válida ou pressione Enter para manter a atual.");
            }
        } while (!uf.isEmpty() && !ufs.contains(uf));

        if (!uf.isEmpty()) {
            e.setSgUf(uf);
        }

        System.out.print("Novo CEP (" + e.getNuCep() + "): ");
        String cep;
        do {
            cep = sc.nextLine().trim();
            if (!cep.isEmpty() && !cep.matches("\\d{8}")) {
                System.out.println("CEP inválido! Digite exatamente 8 números ou pressione Enter para manter o atual.");
            }
        } while (!cep.isEmpty() && !cep.matches("\\d{8}"));

        if (!cep.isEmpty()) {
            e.setNuCep(cep);
        }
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