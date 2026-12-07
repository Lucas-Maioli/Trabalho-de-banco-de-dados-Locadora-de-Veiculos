-- Script DDL Corrigido - Projeto Locadora de Veículos (COM10129 - Banco de Dados)

CREATE DATABASE IF NOT EXISTS locadora_veiculo
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE locadora_veiculo;

CREATE TABLE endereco (
    idEndereco INTEGER NOT NULL AUTO_INCREMENT,
    dsLogradouro VARCHAR(100) NOT NULL,
    nuLogradouro VARCHAR(10) NOT NULL,
    dsComplemento VARCHAR(50),
    nomeBairro VARCHAR(60) NOT NULL,
    nomeCidade VARCHAR(60) NOT NULL,
    sgUf CHAR(2) NOT NULL,
    nuCep CHAR(8) NOT NULL,

    CONSTRAINT pk_endereco PRIMARY KEY (idEndereco),
    CONSTRAINT ck_endereco_uf CHECK (sgUf IN (
        'AC','AL','AP','AM','BA','CE','DF','ES','GO','MA','MT','MS','MG',
        'PA','PB','PR','PE','PI','RJ','RN','RS','RO','RR','SC','SP','SE','TO'
    )),
    CONSTRAINT ck_endereco_cep CHECK (nuCep REGEXP '^[0-9]{8}$')
);

CREATE TABLE cliente (
    idCliente INTEGER NOT NULL AUTO_INCREMENT,
    nomeCliente VARCHAR(100) NOT NULL,
    nuCpf CHAR(11) NOT NULL,
    nuRg VARCHAR(14) NOT NULL,
    dtNascimento DATE NOT NULL,
    nuTelefone VARCHAR(11) NOT NULL,
    dsEmail VARCHAR(100),
    nuCnh CHAR(11) NOT NULL,
    tpCategoriaCnh VARCHAR(2) NOT NULL,
    dtValidadeCnh DATE NOT NULL,
    dtPrimeiraHabilitacao DATE NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ATIVO',
    idEndereco INTEGER NOT NULL,

    CONSTRAINT pk_cliente PRIMARY KEY (idCliente),
    CONSTRAINT uk_cliente_cpf UNIQUE (nuCpf),
    CONSTRAINT uk_cliente_cnh UNIQUE (nuCnh),
    CONSTRAINT uk_cliente_endereco UNIQUE (idEndereco),
    CONSTRAINT fk_cliente_endereco
        FOREIGN KEY (idEndereco) REFERENCES endereco(idEndereco),
    CONSTRAINT ck_cliente_cpf
        CHECK (nuCpf REGEXP '^[0-9]{11}$'),
    CONSTRAINT ck_cliente_categoria_cnh
        CHECK (tpCategoriaCnh IN ('B', 'C', 'D', 'E', 'AB', 'AC', 'AD', 'AE')),
    CONSTRAINT ck_cliente_habilitacao
        CHECK (dtPrimeiraHabilitacao > dtNascimento),
    CONSTRAINT ck_cliente_situacao
        CHECK (tpSituacao IN ('ATIVO', 'INATIVO'))
);

CREATE TABLE funcionario (
    idFuncionario INTEGER NOT NULL AUTO_INCREMENT,
    nomeFuncionario VARCHAR(100) NOT NULL,
    nuCpf CHAR(11) NOT NULL,
    dsEmail VARCHAR(100) NOT NULL,
    nuTelefone VARCHAR(11) NOT NULL,
    dtAdmissao DATE NOT NULL,
    tpPerfil VARCHAR(13) NOT NULL,
    dsLogin VARCHAR(30) NOT NULL,
    dsSenhaHash CHAR(60) NOT NULL,
    nuTentativasAcesso INTEGER NOT NULL DEFAULT 0,
    dtBloqueioAcesso DATETIME,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ATIVO',

    CONSTRAINT pk_funcionario PRIMARY KEY (idFuncionario),
    CONSTRAINT uk_funcionario_cpf UNIQUE (nuCpf),
    CONSTRAINT uk_funcionario_login UNIQUE (dsLogin),
    CONSTRAINT ck_funcionario_cpf
        CHECK (nuCpf REGEXP '^[0-9]{11}$'),
    CONSTRAINT ck_funcionario_perfil
        CHECK (tpPerfil IN ('ATENDENTE', 'GERENTE', 'ADMINISTRADOR')),
    CONSTRAINT ck_funcionario_tentativas
        CHECK (nuTentativasAcesso >= 0),
    CONSTRAINT ck_funcionario_situacao
        CHECK (tpSituacao IN ('ATIVO', 'INATIVO'))
);

CREATE TABLE categoria (
    idCategoria INTEGER NOT NULL AUTO_INCREMENT,
    nomeCategoria VARCHAR(40) NOT NULL,
    dsItensInclusos VARCHAR(255),
    vlDiaria DECIMAL(10,2) NOT NULL,
    vlTaxaReabastecimento DECIMAL(10,2) NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ATIVA',

    CONSTRAINT pk_categoria PRIMARY KEY (idCategoria),
    CONSTRAINT uk_categoria_nome UNIQUE (nomeCategoria),
    CONSTRAINT ck_categoria_diaria
        CHECK (vlDiaria > 0),
    CONSTRAINT ck_categoria_taxa
        CHECK (vlTaxaReabastecimento >= 0),
    CONSTRAINT ck_categoria_situacao
        CHECK (tpSituacao IN ('ATIVA', 'INATIVA'))
);

CREATE TABLE veiculo (
    idVeiculo INTEGER NOT NULL AUTO_INCREMENT,
    nuPlaca CHAR(7) NOT NULL,
    nuChassi CHAR(17) NOT NULL,
    nuRenavam CHAR(11) NOT NULL,
    nomeMarca VARCHAR(40) NOT NULL,
    nomeModelo VARCHAR(60) NOT NULL,
    nuAnoFabricacao INTEGER NOT NULL,
    dsCor VARCHAR(30) NOT NULL,
    nuKmAtual INTEGER NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'DISPONIVEL',
    idCategoria INTEGER NOT NULL,

    CONSTRAINT pk_veiculo PRIMARY KEY (idVeiculo),
    CONSTRAINT uk_veiculo_placa UNIQUE (nuPlaca),
    CONSTRAINT uk_veiculo_chassi UNIQUE (nuChassi),
    CONSTRAINT uk_veiculo_renavam UNIQUE (nuRenavam),
    CONSTRAINT ck_veiculo_placa
        CHECK (nuPlaca REGEXP '^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$'),
    CONSTRAINT ck_veiculo_km
        CHECK (nuKmAtual >= 0),
    CONSTRAINT ck_veiculo_situacao
        CHECK (tpSituacao IN ('DISPONIVEL', 'ALUGADO', 'MANUTENCAO', 'BAIXADO')),
    CONSTRAINT fk_veiculo_categoria
        FOREIGN KEY (idCategoria) REFERENCES categoria(idCategoria)
);

CREATE TABLE acessorio (
    idAcessorio INTEGER NOT NULL AUTO_INCREMENT,
    nomeAcessorio VARCHAR(60) NOT NULL,
    dsAcessorio VARCHAR(255),
    tpAcessorio VARCHAR(12) NOT NULL,
    vlDiaria DECIMAL(10,2) NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ATIVO',

    CONSTRAINT pk_acessorio PRIMARY KEY (idAcessorio),
    CONSTRAINT uk_acessorio_nome UNIQUE (nomeAcessorio),
    CONSTRAINT ck_acessorio_tipo
        CHECK (tpAcessorio IN ('EQUIPAMENTO', 'PROTECAO')),
    CONSTRAINT ck_acessorio_diaria
        CHECK (vlDiaria > 0),
    CONSTRAINT ck_acessorio_situacao
        CHECK (tpSituacao IN ('ATIVO', 'INATIVO'))
);

CREATE TABLE reserva (
    idReserva INTEGER NOT NULL AUTO_INCREMENT,
    dtReserva DATETIME NOT NULL,
    dtRetiradaPrevista DATETIME NOT NULL,
    dtDevolucaoPrevista DATETIME NOT NULL,
    vlDiaria DECIMAL(10,2) NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ATIVA',
    dtCancelamento DATETIME,
    dsMotivoCancelamento VARCHAR(255),
    idCliente INTEGER NOT NULL,
    idCategoria INTEGER NOT NULL,
    idFuncionario INTEGER NOT NULL,

    CONSTRAINT pk_reserva PRIMARY KEY (idReserva),
    CONSTRAINT ck_reserva_periodo
        CHECK (
            dtRetiradaPrevista >= dtReserva
            AND dtDevolucaoPrevista > dtRetiradaPrevista
        ),
    CONSTRAINT ck_reserva_diaria
        CHECK (vlDiaria > 0),
    CONSTRAINT ck_reserva_situacao
        CHECK (tpSituacao IN ('ATIVA', 'CONCLUIDA', 'CANCELADA')),
    CONSTRAINT ck_reserva_cancelamento
        CHECK (
            tpSituacao <> 'CANCELADA'
            OR (dtCancelamento IS NOT NULL AND dsMotivoCancelamento IS NOT NULL)
        ),
    CONSTRAINT fk_reserva_cliente
        FOREIGN KEY (idCliente) REFERENCES cliente(idCliente),
    CONSTRAINT fk_reserva_categoria
        FOREIGN KEY (idCategoria) REFERENCES categoria(idCategoria),
    CONSTRAINT fk_reserva_funcionario
        FOREIGN KEY (idFuncionario) REFERENCES funcionario(idFuncionario)
);

CREATE TABLE locacao (
    idLocacao INTEGER NOT NULL AUTO_INCREMENT,
    dtRetirada DATETIME NOT NULL,
    dtDevolucaoPrevista DATETIME NOT NULL,
    dtDevolucao DATETIME,
    nuKmInicial INTEGER NOT NULL,
    nuKmFinal INTEGER,
    nuCombustivelRetirada INTEGER NOT NULL,
    nuCombustivelDevolucao INTEGER,
    vlDiaria DECIMAL(10,2) NOT NULL,
    vlCaucao DECIMAL(10,2) NOT NULL,
    dsAvarias VARCHAR(255),
    vlAvarias DECIMAL(10,2),
    vlTotal DECIMAL(10,2),
    tpSituacao VARCHAR(10) NOT NULL DEFAULT 'ABERTA',
    dtCancelamento DATETIME,
    dsMotivoCancelamento VARCHAR(255),
    idCliente INTEGER NOT NULL,
    idVeiculo INTEGER NOT NULL,
    idReserva INTEGER,
    idFuncionarioRetirada INTEGER NOT NULL,
    idFuncionarioDevolucao INTEGER,

    CONSTRAINT pk_locacao PRIMARY KEY (idLocacao),
    CONSTRAINT uk_locacao_reserva UNIQUE (idReserva),
    CONSTRAINT ck_locacao_datas
        CHECK (
            dtDevolucaoPrevista > dtRetirada
            AND (dtDevolucao IS NULL OR dtDevolucao > dtRetirada)
        ),
    CONSTRAINT ck_locacao_km
        CHECK (
            nuKmInicial >= 0
            AND (nuKmFinal IS NULL OR nuKmFinal >= nuKmInicial)
        ),
    CONSTRAINT ck_locacao_combustivel
        CHECK (
            nuCombustivelRetirada BETWEEN 0 AND 8
            AND (nuCombustivelDevolucao IS NULL OR nuCombustivelDevolucao BETWEEN 0 AND 8)
        ),
    CONSTRAINT ck_locacao_valores
        CHECK (
            vlDiaria > 0
            AND vlCaucao >= 0
            AND (vlAvarias IS NULL OR vlAvarias >= 0)
            AND (vlTotal IS NULL OR vlTotal >= 0)
        ),
    CONSTRAINT ck_locacao_situacao
        CHECK (tpSituacao IN ('ABERTA', 'FINALIZADA', 'CANCELADA')),
    CONSTRAINT ck_locacao_finalizacao
        CHECK (
            tpSituacao <> 'FINALIZADA'
            OR (
                dtDevolucao IS NOT NULL
                AND nuKmFinal IS NOT NULL
                AND nuCombustivelDevolucao IS NOT NULL
                AND vlTotal IS NOT NULL
            )
        ),
    CONSTRAINT ck_locacao_cancelamento
        CHECK (
            tpSituacao <> 'CANCELADA'
            OR (
                dtCancelamento IS NOT NULL
                AND dsMotivoCancelamento IS NOT NULL
            )
        ),
    CONSTRAINT fk_locacao_cliente
        FOREIGN KEY (idCliente) REFERENCES cliente(idCliente),
    CONSTRAINT fk_locacao_veiculo
        FOREIGN KEY (idVeiculo) REFERENCES veiculo(idVeiculo),
    CONSTRAINT fk_locacao_reserva
        FOREIGN KEY (idReserva) REFERENCES reserva(idReserva),
    CONSTRAINT fk_locacao_func_retirada
        FOREIGN KEY (idFuncionarioRetirada) REFERENCES funcionario(idFuncionario),
    CONSTRAINT fk_locacao_func_devolucao
        FOREIGN KEY (idFuncionarioDevolucao) REFERENCES funcionario(idFuncionario)
);

CREATE TABLE locacao_acessorio (
    idLocacao INTEGER NOT NULL,
    idAcessorio INTEGER NOT NULL,
    qtAcessorio INTEGER NOT NULL,
    vlDiaria DECIMAL(10,2) NOT NULL,

    CONSTRAINT pk_locacao_acessorio PRIMARY KEY (idLocacao, idAcessorio),
    CONSTRAINT ck_locacao_acessorio_qtd CHECK (qtAcessorio >= 1),
    CONSTRAINT ck_locacao_acessorio_diaria CHECK (vlDiaria > 0),
    CONSTRAINT fk_locacao_acessorio_locacao
        FOREIGN KEY (idLocacao) REFERENCES locacao(idLocacao),
    CONSTRAINT fk_locacao_acessorio_acessorio
        FOREIGN KEY (idAcessorio) REFERENCES acessorio(idAcessorio)
);

CREATE TABLE pagamento (
    idPagamento INTEGER NOT NULL AUTO_INCREMENT,
    dtPagamento DATETIME NOT NULL,
    vlPagamento DECIMAL(10,2) NOT NULL,
    tpFormaPagamento VARCHAR(10) NOT NULL,
    tpSituacao VARCHAR(10) NOT NULL,
    idLocacao INTEGER NOT NULL,
    idFuncionario INTEGER NOT NULL,

    CONSTRAINT pk_pagamento PRIMARY KEY (idPagamento),
    CONSTRAINT ck_pagamento_valor CHECK (vlPagamento > 0),
    CONSTRAINT ck_pagamento_forma CHECK (tpFormaPagamento IN ('CREDITO', 'DEBITO', 'PIX', 'DINHEIRO')),
    CONSTRAINT ck_pagamento_situacao CHECK (tpSituacao IN ('PENDENTE', 'APROVADO', 'ESTORNADO')),
    CONSTRAINT fk_pagamento_locacao
        FOREIGN KEY (idLocacao) REFERENCES locacao(idLocacao),
    CONSTRAINT fk_pagamento_funcionario
        FOREIGN KEY (idFuncionario) REFERENCES funcionario(idFuncionario)
);

CREATE TABLE manutencao (
    idManutencao INTEGER NOT NULL AUTO_INCREMENT,
    tpManutencao VARCHAR(10) NOT NULL,
    dtInicio DATE NOT NULL,
    dtFim DATE,
    nuKmEntrada INTEGER NOT NULL,
    dsServico VARCHAR(255) NOT NULL,
    nomeOficina VARCHAR(100) NOT NULL,
    vlCusto DECIMAL(10,2),
    idVeiculo INTEGER NOT NULL,
    idFuncionario INTEGER NOT NULL,

    CONSTRAINT pk_manutencao PRIMARY KEY (idManutencao),
    CONSTRAINT ck_manutencao_tipo CHECK (tpManutencao IN ('PREVENTIVA', 'CORRETIVA')),
    CONSTRAINT ck_manutencao_datas CHECK (dtFim IS NULL OR dtFim >= dtInicio),
    CONSTRAINT ck_manutencao_km CHECK (nuKmEntrada >= 0),
    CONSTRAINT ck_manutencao_encerramento CHECK (
        dtFim IS NULL OR (vlCusto IS NOT NULL AND vlCusto >= 0)
    ),
    CONSTRAINT fk_manutencao_veiculo
        FOREIGN KEY (idVeiculo) REFERENCES veiculo(idVeiculo),
    CONSTRAINT fk_manutencao_funcionario
        FOREIGN KEY (idFuncionario) REFERENCES funcionario(idFuncionario)
);
