package br.ufes.locadora.dao;

import br.ufes.locadora.config.ConexaoBD;
import br.ufes.locadora.model.Cliente;
import br.ufes.locadora.model.Endereco;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    
    public void inserir(Cliente cliente) throws SQLException {
        String sqlEndereco = """
            INSERT INTO endereco (dsLogradouro, nuLogradouro, dsComplemento, nomeBairro, nomeCidade, sgUf, nuCep)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;

        String sqlCliente = """
            INSERT INTO cliente (
                nomeCliente, nuCpf, nuRg, dtNascimento, nuTelefone, dsEmail,
                nuCnh, tpCategoriaCnh, dtValidadeCnh, dtPrimeiraHabilitacao, tpSituacao, idEndereco
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'ATIVO', ?)
        """;

        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psEnd = conn.prepareStatement(sqlEndereco, Statement.RETURN_GENERATED_KEYS);
                 PreparedStatement psCli = conn.prepareStatement(sqlCliente, Statement.RETURN_GENERATED_KEYS)) {

                Endereco end = cliente.getEndereco();
                psEnd.setString(1, end.getDsLogradouro());
                psEnd.setString(2, end.getNuLogradouro());
                psEnd.setString(3, end.getDsComplemento());
                psEnd.setString(4, end.getNomeBairro());
                psEnd.setString(5, end.getNomeCidade());
                psEnd.setString(6, end.getSgUf());
                psEnd.setString(7, end.getNuCep());
                psEnd.executeUpdate();

                int idEnderecoGerado;
                try (ResultSet rsEnd = psEnd.getGeneratedKeys()) {
                    if (rsEnd.next()) {
                        idEnderecoGerado = rsEnd.getInt(1);
                        end.setIdEndereco(idEnderecoGerado);
                    } else {
                        throw new SQLException("Falha ao recuperar ID do endereço.");
                    }
                }

                psCli.setString(1, cliente.getNomeCliente());
                psCli.setString(2, cliente.getNuCpf());
                psCli.setString(3, cliente.getNuRg());
                psCli.setDate(4, cliente.getDtNascimento());
                psCli.setString(5, cliente.getNuTelefone());
                psCli.setString(6, cliente.getDsEmail());
                psCli.setString(7, cliente.getNuCnh());
                psCli.setString(8, cliente.getTpCategoriaCnh());
                psCli.setDate(9, cliente.getDtValidadeCnh());
                psCli.setDate(10, cliente.getDtPrimeiraHabilitacao());
                psCli.setInt(11, idEnderecoGerado);
                psCli.executeUpdate();

                try (ResultSet rsCli = psCli.getGeneratedKeys()) {
                    if (rsCli.next()) {
                        cliente.setIdCliente(rsCli.getInt(1));
                    }
                }

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // READ: Listar todos os clientes com endereço (JOIN)
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = """
            SELECT c.*, e.dsLogradouro, e.nuLogradouro, e.dsComplemento,
                   e.nomeBairro, e.nomeCidade, e.sgUf, e.nuCep
            FROM cliente c
            INNER JOIN endereco e ON c.idEndereco = e.idEndereco
            ORDER BY c.idCliente
        """;

        try (Connection conn = ConexaoBD.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        }
        return lista;
    }

    

    public Cliente buscarPorId(int id) throws SQLException {
    String sql = "SELECT c.*, e.dsLogradouro, e.nuLogradouro, e.dsComplemento, " +
                 "e.nomeBairro, e.nomeCidade, e.sgUf, e.nuCep " +
                 "FROM cliente c " +
                 "INNER JOIN endereco e ON c.idEndereco = e.idEndereco " +
                 "WHERE c.idCliente = ?";

   try (Connection conn = ConexaoBD.conectar();
     PreparedStatement stmt = conn.prepareStatement(sql)) {

    stmt.setInt(1, id);
    try (ResultSet rs = stmt.executeQuery()) {
        if (rs.next()) {
            return mapearCliente(rs);
        }
    }
}
    return null;
}

    // UPDATE: Atualizar contato, e-mail e endereço do cliente
    public boolean atualizarContatoEEndereco(Cliente cliente) throws SQLException {
        String sqlCliente = "UPDATE cliente SET nuTelefone = ?, dsEmail = ? WHERE idCliente = ?";
        String sqlEndereco = """
            UPDATE endereco
            SET dsLogradouro = ?, nuLogradouro = ?, dsComplemento = ?,
                nomeBairro = ?, nomeCidade = ?, sgUf = ?, nuCep = ?
            WHERE idEndereco = ?
        """;

        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psCli = conn.prepareStatement(sqlCliente);
                 PreparedStatement psEnd = conn.prepareStatement(sqlEndereco)) {

                psCli.setString(1, cliente.getNuTelefone());
                psCli.setString(2, cliente.getDsEmail());
                psCli.setInt(3, cliente.getIdCliente());
                int linhasCli = psCli.executeUpdate();

                Endereco end = cliente.getEndereco();
                psEnd.setString(1, end.getDsLogradouro());
                psEnd.setString(2, end.getNuLogradouro());
                psEnd.setString(3, end.getDsComplemento());
                psEnd.setString(4, end.getNomeBairro());
                psEnd.setString(5, end.getNomeCidade());
                psEnd.setString(6, end.getSgUf());
                psEnd.setString(7, end.getNuCep());
                psEnd.setInt(8, end.getIdEndereco());
                psEnd.executeUpdate();

                conn.commit();
                return linhasCli > 0;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // DELETE (com regra de negócio RNF1.5): Exclui se não tiver reservas/locações; caso contrário, inativa
    public String excluirOuInativar(int idCliente) throws SQLException {
        String sqlCheckReserva = "SELECT COUNT(*) FROM reserva WHERE idCliente = ?";
        String sqlCheckLocacao = "SELECT COUNT(*) FROM locacao WHERE idCliente = ?";
        String sqlBuscarEnd = "SELECT idEndereco FROM cliente WHERE idCliente = ?";
        String sqlInativar = "UPDATE cliente SET tpSituacao = 'INATIVO' WHERE idCliente = ?";
        String sqlDelCliente = "DELETE FROM cliente WHERE idCliente = ?";
        String sqlDelEndereco = "DELETE FROM endereco WHERE idEndereco = ?";

        try (Connection conn = ConexaoBD.conectar()) {
            conn.setAutoCommit(false);
            try {
                int idEndereco = -1;
                try (PreparedStatement ps = conn.prepareStatement(sqlBuscarEnd)) {
                    ps.setInt(1, idCliente);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            idEndereco = rs.getInt("idEndereco");
                        } else {
                            conn.rollback();
                            return "Cliente não encontrado.";
                        }
                    }
                }

                int totalVinculos = 0;
                try (PreparedStatement psR = conn.prepareStatement(sqlCheckReserva);
                     PreparedStatement psL = conn.prepareStatement(sqlCheckLocacao)) {
                    psR.setInt(1, idCliente);
                    try (ResultSet rs = psR.executeQuery()) {
                        if (rs.next()) totalVinculos += rs.getInt(1);
                    }
                    psL.setInt(1, idCliente);
                    try (ResultSet rs = psL.executeQuery()) {
                        if (rs.next()) totalVinculos += rs.getInt(1);
                    }
                }

                if (totalVinculos > 0) {
                    try (PreparedStatement psInat = conn.prepareStatement(sqlInativar)) {
                        psInat.setInt(1, idCliente);
                        psInat.executeUpdate();
                    }
                    conn.commit();
                    return "Cliente possui histórico de reservas/locações. Situação alterada para INATIVO (RNF1.5).";
                } else {
                    try (PreparedStatement psDelC = conn.prepareStatement(sqlDelCliente);
                         PreparedStatement psDelE = conn.prepareStatement(sqlDelEndereco)) {
                        psDelC.setInt(1, idCliente);
                        psDelC.executeUpdate();
                        psDelE.setInt(1, idEndereco);
                        psDelE.executeUpdate();
                    }
                    conn.commit();
                    return "Cliente e endereço excluídos permanentemente do banco de dados.";
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        Endereco end = new Endereco();
        end.setIdEndereco(rs.getInt("idEndereco"));
        end.setDsLogradouro(rs.getString("dsLogradouro"));
        end.setNuLogradouro(rs.getString("nuLogradouro"));
        end.setDsComplemento(rs.getString("dsComplemento"));
        end.setNomeBairro(rs.getString("nomeBairro"));
        end.setNomeCidade(rs.getString("nomeCidade"));
        end.setSgUf(rs.getString("sgUf"));
        end.setNuCep(rs.getString("nuCep"));

        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("idCliente"));
        c.setNomeCliente(rs.getString("nomeCliente"));
        c.setNuCpf(rs.getString("nuCpf"));
        c.setNuRg(rs.getString("nuRg"));
        c.setDtNascimento(rs.getDate("dtNascimento"));
        c.setNuTelefone(rs.getString("nuTelefone"));
        c.setDsEmail(rs.getString("dsEmail"));
        c.setNuCnh(rs.getString("nuCnh"));
        c.setTpCategoriaCnh(rs.getString("tpCategoriaCnh"));
        c.setDtValidadeCnh(rs.getDate("dtValidadeCnh"));
        c.setDtPrimeiraHabilitacao(rs.getDate("dtPrimeiraHabilitacao"));
        c.setTpSituacao(rs.getString("tpSituacao"));
        c.setEndereco(end);
        return c;
    }
}
