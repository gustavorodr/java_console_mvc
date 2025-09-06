package controller;

import model.Evento;
import model.EventCategory;
import model.Usuario;
import util.FileManager;
import util.ValidationUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class EventController {
    private List<Evento> eventos;
    private Usuario usuarioLogado;

    public EventController() {
        this.eventos = new ArrayList<>();
        carregarDados();
    }

    public void carregarDados() {
        this.eventos = FileManager.carregarEventos();
        this.usuarioLogado = FileManager.carregarUsuario();
    }

    public void salvarDados() {
        FileManager.salvarEventos(eventos);
        if (usuarioLogado != null) {
            FileManager.salvarUsuario(usuarioLogado);
        }
    }

    public boolean cadastrarUsuario(String nome, String email, String telefone, 
                                   String cidade, int idade) {
        if (!ValidationUtils.isNomeValido(nome)) {
            throw new IllegalArgumentException("Nome inválido. Deve ter pelo menos 2 caracteres.");
        }
        if (!ValidationUtils.isEmailValido(email)) {
            throw new IllegalArgumentException("Email inválido.");
        }
        if (!ValidationUtils.isTelefoneValido(telefone)) {
            throw new IllegalArgumentException("Telefone inválido. Use formato: (XX) XXXXX-XXXX");
        }
        if (!ValidationUtils.isCidadeValida(cidade)) {
            throw new IllegalArgumentException("Cidade inválida.");
        }
        if (!ValidationUtils.isIdadeValida(idade)) {
            throw new IllegalArgumentException("Idade deve estar entre 16 e 120 anos.");
        }

        this.usuarioLogado = new Usuario(
            ValidationUtils.normalizarString(nome),
            email.toLowerCase().trim(),
            telefone.trim(),
            ValidationUtils.normalizarString(cidade),
            idade
        );

        salvarDados();
        return true;
    }

    public boolean cadastrarEvento(String nome, String endereco, EventCategory categoria,
                                  String dataHoraStr, String descricao, String organizador,
                                  int capacidadeMaxima) {
        try {
            if (!ValidationUtils.isStringValida(nome)) {
                throw new IllegalArgumentException("Nome do evento é obrigatório.");
            }
            if (!ValidationUtils.isStringValida(endereco)) {
                throw new IllegalArgumentException("Endereço do evento é obrigatório.");
            }
            if (!ValidationUtils.isStringValida(descricao)) {
                throw new IllegalArgumentException("Descrição do evento é obrigatória.");
            }

            LocalDateTime dataHora = ValidationUtils.parseDateTime(dataHoraStr);
            if (!ValidationUtils.isDataFutura(dataHora)) {
                throw new IllegalArgumentException("A data do evento deve ser no futuro.");
            }

            if (capacidadeMaxima < 0) {
                throw new IllegalArgumentException("Capacidade máxima deve ser um número positivo.");
            }

            Evento evento = new Evento(
                ValidationUtils.normalizarString(nome),
                ValidationUtils.normalizarString(endereco),
                categoria,
                dataHora,
                ValidationUtils.normalizarString(descricao),
                ValidationUtils.normalizarString(organizador),
                capacidadeMaxima
            );

            eventos.add(evento);
            salvarDados();
            return true;

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Formato de data inválido. Use: dd/MM/yyyy HH:mm");
        }
    }

    public List<Evento> listarEventos() {
        return new ArrayList<>(eventos);
    }

    public List<Evento> listarEventosFuturos() {
        return eventos.stream()
                .filter(Evento::isEventoFuturo)
                .sorted((e1, e2) -> e1.getHorario().compareTo(e2.getHorario()))
                .collect(Collectors.toList());
    }

    public List<Evento> listarEventosAcontecendoAgora() {
        return eventos.stream()
                .filter(Evento::isEventoOcorrendo)
                .collect(Collectors.toList());
    }

    public List<Evento> listarEventosPassados() {
        return eventos.stream()
                .filter(Evento::isEventoPassado)
                .sorted((e1, e2) -> e2.getHorario().compareTo(e1.getHorario()))
                .collect(Collectors.toList());
    }

    public List<Evento> listarEventosPorCategoria(EventCategory categoria) {
        return eventos.stream()
                .filter(e -> e.getCategoria() == categoria)
                .sorted((e1, e2) -> e1.getHorario().compareTo(e2.getHorario()))
                .collect(Collectors.toList());
    }

    public Evento buscarEventoPorId(int id) {
        return eventos.stream()
                .filter(e -> e.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public boolean confirmarParticipacao(int eventoId) {
        if (usuarioLogado == null) {
            throw new IllegalStateException("Usuário não está logado.");
        }

        Evento evento = buscarEventoPorId(eventoId);
        if (evento == null) {
            throw new IllegalArgumentException("Evento não encontrado.");
        }

        if (evento.isEventoPassado()) {
            throw new IllegalArgumentException("Não é possível confirmar participação em evento já realizado.");
        }

        if (!evento.temVagas()) {
            throw new IllegalArgumentException("Evento lotado. Não há mais vagas disponíveis.");
        }

        if (usuarioLogado.isConfirmadoParaEvento(eventoId)) {
            throw new IllegalArgumentException("Participação já confirmada para este evento.");
        }

        usuarioLogado.adicionarEventoConfirmado(eventoId);
        evento.incrementarParticipantes();
        salvarDados();
        return true;
    }

    public boolean cancelarParticipacao(int eventoId) {
        if (usuarioLogado == null) {
            throw new IllegalStateException("Usuário não está logado.");
        }

        Evento evento = buscarEventoPorId(eventoId);
        if (evento == null) {
            throw new IllegalArgumentException("Evento não encontrado.");
        }

        if (!usuarioLogado.isConfirmadoParaEvento(eventoId)) {
            throw new IllegalArgumentException("Participação não estava confirmada para este evento.");
        }

        usuarioLogado.removerEventoConfirmado(eventoId);
        evento.decrementarParticipantes();
        salvarDados();
        return true;
    }

    public List<Evento> listarEventosConfirmados() {
        if (usuarioLogado == null) {
            return new ArrayList<>();
        }

        return usuarioLogado.getEventosConfirmados().stream()
                .map(this::buscarEventoPorId)
                .filter(e -> e != null)
                .sorted((e1, e2) -> e1.getHorario().compareTo(e2.getHorario()))
                .collect(Collectors.toList());
    }

    public List<Evento> listarProximosEventos() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime proximas24h = agora.plusHours(24);

        return eventos.stream()
                .filter(e -> e.getHorario().isAfter(agora) && e.getHorario().isBefore(proximas24h))
                .sorted((e1, e2) -> e1.getHorario().compareTo(e2.getHorario()))
                .collect(Collectors.toList());
    }

    public List<Evento> buscarEventosPorNome(String nomeParcial) {
        String busca = nomeParcial.toLowerCase().trim();
        return eventos.stream()
                .filter(e -> e.getNome().toLowerCase().contains(busca))
                .sorted((e1, e2) -> e1.getHorario().compareTo(e2.getHorario()))
                .collect(Collectors.toList());
    }

    public Usuario getUsuarioLogado() {
        return usuarioLogado;
    }

    public boolean isUsuarioLogado() {
        return usuarioLogado != null;
    }

    public int getTotalEventos() {
        return eventos.size();
    }

    public int getTotalEventosFuturos() {
        return (int) eventos.stream().filter(Evento::isEventoFuturo).count();
    }
}
