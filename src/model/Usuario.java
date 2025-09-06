package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Usuario {
    private String nome;
    private String email;
    private String telefone;
    private String cidade;
    private int idade;
    private List<String> interessesCategorias;
    private List<Integer> eventosConfirmados;

    public Usuario() {
        this.interessesCategorias = new ArrayList<>();
        this.eventosConfirmados = new ArrayList<>();
    }

    public Usuario(String nome, String email, String telefone, String cidade, int idade) {
        this();
        this.nome = nome;
        this.email = email;
        this.telefone = telefone;
        this.cidade = cidade;
        this.idade = idade;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public List<String> getInteressesCategorias() {
        return interessesCategorias;
    }

    public void setInteressesCategorias(List<String> interessesCategorias) {
        this.interessesCategorias = interessesCategorias;
    }

    public List<Integer> getEventosConfirmados() {
        return eventosConfirmados;
    }

    public void setEventosConfirmados(List<Integer> eventosConfirmados) {
        this.eventosConfirmados = eventosConfirmados;
    }

    public void adicionarEventoConfirmado(int eventoId) {
        if (!eventosConfirmados.contains(eventoId)) {
            eventosConfirmados.add(eventoId);
        }
    }

    public void removerEventoConfirmado(int eventoId) {
        eventosConfirmados.remove(Integer.valueOf(eventoId));
    }

    public boolean isConfirmadoParaEvento(int eventoId) {
        return eventosConfirmados.contains(eventoId);
    }

    public void adicionarInteresse(String categoria) {
        if (!interessesCategorias.contains(categoria)) {
            interessesCategorias.add(categoria);
        }
    }

    @Override
    public String toString() {
        return String.format("Usuario{nome='%s', email='%s', telefone='%s', cidade='%s', idade=%d}",
                nome, email, telefone, cidade, idade);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return Objects.equals(email, usuario.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
