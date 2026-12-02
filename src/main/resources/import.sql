-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

insert into estado (nome, sigla, idregiao, version) values('Tocantins', 'TO', 3, 0);
insert into estado (nome, sigla, idregiao, version) values('Goias', 'GO', 1, 0);
insert into estado (nome, sigla, idregiao, version) values('Rio de Janeiro', 'RJ', 4, 0);
insert into estado (nome, sigla, version) values('Sao Paulo', 'SP', 0);

insert into municipio (nome, id_estado, version) values ('Palmas', 1, 0);
insert into municipio (nome, id_estado, version) values ('Araguaina', 1, 0);
insert into municipio (nome, id_estado, version) values ('Gurupi', 1, 0);
insert into municipio (nome, id_estado, version) values ('Porto Nacional', 1, 0);
insert into municipio (nome, id_estado, version) values ('Goiania', 2, 0);
insert into municipio (nome, id_estado, version) values ('Anapolis', 2, 0);
insert into municipio (nome, id_estado, version) values ('Rio Verde', 2, 0);
insert into municipio (nome, id_estado, version) values ('Niteroi', 3, 0);
insert into municipio (nome, id_estado, version) values ('Petropolis', 3, 0);
insert into municipio (nome, id_estado, version) values ('Cabo Frio', 3, 0);

insert into pessoa (nome, cpf, email, version) values ('Ana Clara Souza', '12345678901', 'ana.clara@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Bruno Martins Lima', '12345678902', 'bruno.martins@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Carla Fernanda Alves', '12345678903', 'carla.alves@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Diego Pereira Rocha', '12345678904', 'diego.rocha@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Elisa Gomes Santos', '12345678905', 'elisa.santos@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Fabiana Costa Melo', '98765432101', 'fabiana.melo@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Gustavo Henrique Dias', '98765432102', 'gustavo.dias@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Helena Ribeiro Castro', '98765432103', 'helena.castro@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Igor Carvalho Nunes', '98765432104', 'igor.nunes@email.com', 0);
insert into pessoa (nome, cpf, email, version) values ('Juliana Mendes Araujo', '98765432105', 'juliana.mendes@email.com', 0);

insert into paciente (id_pessoa, telefone, endereco, version) values (1, '63991234567', 'Rua das Palmeiras, 120', 0);
insert into paciente (id_pessoa, telefone, endereco, version) values (2, '63992345678', 'Avenida Tocantins, 450', 0);
insert into paciente (id_pessoa, telefone, endereco, version) values (3, '63993456789', 'Quadra 204 Sul, Alameda 10', 0);
insert into paciente (id_pessoa, telefone, endereco, version) values (4, '63994567890', 'Rua Rio Branco, 88', 0);
insert into paciente (id_pessoa, telefone, endereco, version) values (5, '63995678901', 'Avenida JK, 1500', 0);

insert into psicologo (id_pessoa, crp, version) values (6, 'CRP-23/1001', 0);
insert into psicologo (id_pessoa, crp, version) values (7, 'CRP-23/1002', 0);
insert into psicologo (id_pessoa, crp, version) values (8, 'CRP-23/1003', 0);
insert into psicologo (id_pessoa, crp, version) values (9, 'CRP-23/1004', 0);
insert into psicologo (id_pessoa, crp, version) values (10, 'CRP-23/1005', 0);

insert into usuario (login, senha, id_pessoa, version) values ('admin', '$2a$12$GLmWQ.IvygIKHl4MP4QrPOclFw7IVzQ3Fc3NBg.rGNTyGTDboHkxO', 1, 0);
insert into usuario (login, senha, id_pessoa, version) values ('psicologo', '$2a$12$GLmWQ.IvygIKHl4MP4QrPOclFw7IVzQ3Fc3NBg.rGNTyGTDboHkxO', 6, 0);
insert into usuario (login, senha, id_pessoa, version) values ('paciente', '$2a$12$GLmWQ.IvygIKHl4MP4QrPOclFw7IVzQ3Fc3NBg.rGNTyGTDboHkxO', 2, 0);
insert into usuario (login, senha, id_pessoa, version) values ('atendente', '$2a$12$GLmWQ.IvygIKHl4MP4QrPOclFw7IVzQ3Fc3NBg.rGNTyGTDboHkxO', 3, 0);

insert into usuario_perfil (id_usuario, id_perfil) values (1, 1);
insert into usuario_perfil (id_usuario, id_perfil) values (2, 2);
insert into usuario_perfil (id_usuario, id_perfil) values (3, 3);
insert into usuario_perfil (id_usuario, id_perfil) values (4, 4);

insert into PlanoAcesso (nome, descricao, valor, duracaoDias, ativo, version)
values ('Essencial', 'Acesso essencial ao sistema', 49.90, 30, true, 0);
insert into PlanoAcesso (nome, descricao, valor, duracaoDias, ativo, version)
values ('Profissional', 'Acesso profissional ao sistema', 89.90, 30, true, 0);
insert into PlanoAcesso (nome, descricao, valor, duracaoDias, ativo, version)
values ('Anual', 'Acesso anual ao sistema', 499.90, 365, true, 0);

alter sequence if exists pessoa_id_seq restart with 11;