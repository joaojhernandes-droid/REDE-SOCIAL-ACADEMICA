// Usuario.java
package com.example.ap3;

public class Usuario {
    private int id;
    private String nomeCompleto;
    private String nomePublico;
    private int idade;
    private String curso;
    private String email;
    private String senha;
    private String fotoPath;

    // Construtores
    public Usuario() {}

    public Usuario(int id, String nomeCompleto, String nomePublico,
                   int idade, String curso, String email,
                   String senha, String fotoPath) {
        this.id = id;
        this.nomeCompleto = nomeCompleto;
        this.nomePublico = nomePublico;
        this.idade = idade;
        this.curso = curso;
        this.email = email;
        this.senha = senha;
        this.fotoPath = fotoPath;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto;
    }

    public String getNomePublico() {
        return nomePublico;
    }

    public void setNomePublico(String nomePublico) {
        this.nomePublico = nomePublico;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = curso;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getFotoPath() {
        return fotoPath;
    }

    public void setFotoPath(String fotoPath) {
        this.fotoPath = fotoPath;
    }
}