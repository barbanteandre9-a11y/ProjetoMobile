CREATE TABLE IF NOT EXISTS usuario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    nome VARCHAR(150) NOT NULL,
    prontuario VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(150) NOT NULL,
    senha VARCHAR(150) NOT NULL,
    perfil VARCHAR(20) NOT NULL, -- 'Aluno' ou 'Profissional'
    especialidade VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS horario (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    profissional_id INTEGER NOT NULL,
    data VARCHAR(20) NOT NULL,
    horario VARCHAR(10) NOT NULL,
    disponivel INTEGER NOT NULL DEFAULT 1, -- 1 = livre, 0 = ocupado
    FOREIGN KEY(profissional_id) REFERENCES usuario(id)
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_horario_unico
ON horario (profissional_id, data, horario);
-- para impedir horários duplicados para o mesmo profissional

CREATE TABLE IF NOT EXISTS consulta (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    aluno_id INTEGER NOT NULL,
    profissional_id INTEGER NOT NULL,
    horario_id INTEGER,
    data VARCHAR(20) NOT NULL,
    horario VARCHAR(10) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Aguardando',
    link_meet VARCHAR(255),
    FOREIGN KEY(aluno_id) REFERENCES usuario(id),
    FOREIGN KEY(profissional_id) REFERENCES usuario(id),
    FOREIGN KEY(horario_id) REFERENCES horario(id)
);



-- Dados iniciais para teste
INSERT OR IGNORE INTO usuario (id, nome, prontuario, email, senha, perfil, especialidade)
VALUES
    (1, 'Ana Souza', 'HT123456', 'ana@aluno.ifsp.edu.br', '123456', 'Aluno', NULL),
    (2, 'Dr. João Silva', 'PR100001', 'joao@ifsp.edu.br', '123456', 'Profissional', 'Psicologia Clínica');

INSERT OR IGNORE INTO horario (id, profissional_id, data, horario, disponivel)
VALUES
    (1, 2, '25/11/2026', '09:00', 1),
    (2, 2, '25/11/2026', '10:00', 1),
    (3, 2, '25/11/2026', '14:00', 0);

INSERT OR IGNORE INTO consulta (id, aluno_id, profissional_id, horario_id, data, horario, status, link_meet)
VALUES
    (1, 1, 2, 3, '25/11/2026', '14:00', 'Disponível', 'https://meet.google.com/abc-defg-hij');
CREATE UNIQUE INDEX IF NOT EXISTS idx_consulta_aluno_data_horario ON consulta(aluno_id,data,horario) WHERE status <> 'Cancelado';
