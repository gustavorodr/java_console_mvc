package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class Evento {
    private static int contadorId = 1;
    
    private int id;
    private String nome;
    private String endereco;
    private EventCategory categoria;
    private LocalDateTime horario;
    private String descricao;
    private String organizador;
    private int capacidadeMaxima;
    private int participantesConfirmados;

    public Evento() {
        this.id = contadorId++;
        this.participantesConfirmados = 0;
    }

    public Evento(String nome, String endereco, EventCategory categoria, 
                  LocalDateTime horario, String descricao) {
        this();
        this.nome = nome;
        this.endereco = endereco;
        this.categoria = categoria;
        this.horario = horario;
        this.descricao = descricao;
    }

    public Evento(String nome, String endereco, EventCategory categoria, 
                  LocalDateTime horario, String descricao, String organizador, 
                  int capacidadeMaxima) {
        this(nome, endereco, categoria, horario, descricao);
        this.organizador = organizador;
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
        if (id >= contadorId) {
            contadorId = id + 1;
        }
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public EventCategory getCategoria() {
        return categoria;
    }

    public void setCategoria(EventCategory categoria) {
        this.categoria = categoria;
    }

    public LocalDateTime getHorario() {
        return horario;
    }

    public void setHorario(LocalDateTime horario) {
        this.horario = horario;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getOrganizador() {
        return organizador;
    }

    public void setOrganizador(String organizador) {
        this.organizador = organizador;
    }

    public int getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(int capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public int getParticipantesConfirmados() {
        return participantesConfirmados;
    }

    public void setParticipantesConfirmados(int participantesConfirmados) {
        this.participantesConfirmados = participantesConfirmados;
    }

    public boolean isEventoOcorrendo() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime fimEvento = horario.plusHours(3); // Assumindo 3 horas de duração
        return agora.isAfter(horario) && agora.isBefore(fimEvento);
    }

    public boolean isEventoPassado() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime fimEvento = horario.plusHours(3);
        return agora.isAfter(fimEvento);
    }

    public boolean isEventoFuturo() {
        return LocalDateTime.now().isBefore(horario);
    }

    public boolean temVagas() {
        return capacidadeMaxima <= 0 || participantesConfirmados < capacidadeMaxima;
    }

    public void incrementarParticipantes() {
        if (temVagas()) {
            participantesConfirmados++;
        }
    }

    public void decrementarParticipantes() {
        if (participantesConfirmados > 0) {
            participantesConfirmados--;
        }
    }

    public String getHorarioFormatado() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return horario.format(formatter);
    }

    public String getStatusEvento() {
        if (isEventoOcorrendo()) {
            return "ACONTECENDO AGORA";
        } else if (isEventoPassado()) {
            return "FINALIZADO";
        } else {
            return "FUTURO";
        }
    }

    @Override
    public String toString() {
        return String.format("Evento{id=%d, nome='%s', categoria=%s, horario=%s, endereco='%s'}",
                id, nome, categoria, getHorarioFormatado(), endereco);
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID: ").append(id).append("\n");
        sb.append("Nome: ").append(nome).append("\n");
        sb.append("Categoria: ").append(categoria.getDescription()).append("\n");
        sb.append("Data/Hora: ").append(getHorarioFormatado()).append("\n");
        sb.append("Endereço: ").append(endereco).append("\n");
        sb.append("Descrição: ").append(descricao).append("\n");
        sb.append("Status: ").append(getStatusEvento()).append("\n");
        if (organizador != null) {
            sb.append("Organizador: ").append(organizador).append("\n");
        }
        if (capacidadeMaxima > 0) {
            sb.append("Participantes: ").append(participantesConfirmados)
              .append("/").append(capacidadeMaxima).append("\n");
        }
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Evento evento = (Evento) o;
        return id == evento.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
