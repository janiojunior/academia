package br.unitins.tp1.model;

import java.util.HashSet;
import java.util.Set;

import at.favre.lib.crypto.bcrypt.BCrypt;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.UniqueConstraint;

@Entity 
public class Usuario extends DefaultEntity {
    private static final int CUSTO_BCRYPT = 12;

    private String login;
    private String senha;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "usuario_perfil",
            joinColumns = @JoinColumn(name = "id_usuario"),
            uniqueConstraints = @UniqueConstraint(columnNames = { "id_usuario", "id_perfil" }))
    @Column(name = "id_perfil", nullable = false)
    private Set<Perfil> perfis = new HashSet<>();

    @JoinColumn(name = "id_pessoa", nullable = false)
    @ManyToOne 
    private Pessoa pessoa;
    
    public Usuario() {
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public Set<Perfil> getPerfis() {
        return perfis;
    }

    public void setPerfis(Set<Perfil> perfis) {
        this.perfis = perfis;
    }

    public Pessoa getPessoa() {
        return pessoa;
    }

    public void setPessoa(Pessoa pessoa) {
        this.pessoa = pessoa;
    }

    public static String gerarHash(String senha) {
        return BCrypt.withDefaults()
                .hashToString(CUSTO_BCRYPT, senha.toCharArray());
    }

    public static boolean validarSenha(String senha, String hash) {
        return BCrypt.verifyer()
                .verify(senha.toCharArray(), hash)
                .verified;
    }

    public static void main(String[] args) {
        String senha1 = args.length > 0 ? args[0] : "senha123";
        String senha2 = args.length > 0 ? args[0] : "senha123";
        String senha3 = args.length > 0 ? args[0] : "senha124";
        String hash1 = gerarHash(senha1);
        String hash2 = gerarHash(senha2);
        String hash3 = gerarHash(senha3);

        System.out.println("Hash gerado: " + hash1);
        System.out.println("Senha válida: " + validarSenha(senha1, hash1));
        System.out.println("Senha inválida: " + validarSenha("senha-incorreta", hash1));

        System.out.println("Hash gerado: " + hash2);
        System.out.println("Senha válida: " + validarSenha(senha2, hash2));
        System.out.println("Senha inválida: " + validarSenha("senha-incorreta", hash2));

        System.out.println("Hash gerado: " + hash3);
        System.out.println("Senha válida: " + validarSenha(senha3, hash3));
        System.out.println("Senha inválida: " + validarSenha("senha-incorreta", hash3));    
    }
}
