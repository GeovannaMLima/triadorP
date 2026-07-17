CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE IF NOT EXISTS usuarios (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(20) NOT NULL DEFAULT 'SERVIDOR',
    criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS processos (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    numero_processo VARCHAR(30) NOT NULL UNIQUE,
    classe VARCHAR(100),
    vara VARCHAR(100),
    texto_peticao TEXT NOT NULL,
    data_distribuicao DATE NOT NULL DEFAULT CURRENT_DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'AGUARDANDO_TRIAGEM',
    prioridade_legal BOOLEAN NOT NULL DEFAULT FALSE,
    score_ia NUMERIC(5,2),
    unidade_origem VARCHAR(150),
    data_protocolo_fisico DATE,
    situacao_legado VARCHAR(50),
    criado_em TIMESTAMP NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS auditoria_ia (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    processo_id UUID NOT NULL REFERENCES processos(id) ON DELETE CASCADE,
    score_sugerido NUMERIC(5,2) NOT NULL,
    justificativa TEXT NOT NULL,
    modelo_usado VARCHAR(50) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_processos_status ON processos(status);
CREATE INDEX IF NOT EXISTS idx_processos_prioridade ON processos(prioridade_legal DESC, score_ia DESC);
CREATE INDEX IF NOT EXISTS idx_auditoria_processo ON auditoria_ia(processo_id);

INSERT INTO usuarios (nome, email, senha_hash, perfil)
VALUES ('Gestor Demo', 'gestor@toadalab.jus.br', '$2a$10$placeholderHashTrocarDepois', 'GESTOR')
ON CONFLICT (email) DO NOTHING;
