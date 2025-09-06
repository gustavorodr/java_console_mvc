package util;

import model.Evento;
import model.EventCategory;
import model.Usuario;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Classe responsável por gerenciar a persistência de dados em arquivos
 */
public class FileManager {
    private static final String EVENTS_FILE = "data/events.data";
    private static final String USERS_FILE = "data/users.data";
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final String DELIMITER = "|||";

    public static void salvarEventos(List<Evento> eventos) {
        try {
            File file = new File(EVENTS_FILE);
            file.getParentFile().mkdirs();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                for (Evento evento : eventos) {
                    String linha = eventoParaString(evento);
                    writer.println(linha);
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar eventos: " + e.getMessage());
        }
    }

    public static List<Evento> carregarEventos() {
        List<Evento> eventos = new ArrayList<>();
        File file = new File(EVENTS_FILE);
        
        if (!file.exists()) {
            return eventos;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (!linha.trim().isEmpty()) {
                    Evento evento = stringParaEvento(linha);
                    if (evento != null) {
                        eventos.add(evento);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar eventos: " + e.getMessage());
        }

        return eventos;
    }

    public static void salvarUsuario(Usuario usuario) {
        try {
            File file = new File(USERS_FILE);
            file.getParentFile().mkdirs();
            
            try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
                String linha = usuarioParaString(usuario);
                writer.println(linha);
            }
        } catch (IOException e) {
            System.err.println("Erro ao salvar usuário: " + e.getMessage());
        }
    }

    public static Usuario carregarUsuario() {
        File file = new File(USERS_FILE);
        
        if (!file.exists()) {
            return null;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String linha = reader.readLine();
            if (linha != null && !linha.trim().isEmpty()) {
                return stringParaUsuario(linha);
            }
        } catch (IOException e) {
            System.err.println("Erro ao carregar usuário: " + e.getMessage());
        }

        return null;
    }

    /**
     * Converte um evento para string para persistência
     */
    private static String eventoParaString(Evento evento) {
        StringBuilder sb = new StringBuilder();
        sb.append(evento.getId()).append(DELIMITER);
        sb.append(escaparString(evento.getNome())).append(DELIMITER);
        sb.append(escaparString(evento.getEndereco())).append(DELIMITER);
        sb.append(evento.getCategoria().name()).append(DELIMITER);
        sb.append(evento.getHorario().format(DATE_FORMATTER)).append(DELIMITER);
        sb.append(escaparString(evento.getDescricao())).append(DELIMITER);
        sb.append(escaparString(evento.getOrganizador() != null ? evento.getOrganizador() : "")).append(DELIMITER);
        sb.append(evento.getCapacidadeMaxima()).append(DELIMITER);
        sb.append(evento.getParticipantesConfirmados());
        return sb.toString();
    }

    /**
     * Converte uma string para evento
     */
    private static Evento stringParaEvento(String linha) {
        try {
            String[] partes = linha.split("\\|\\|\\|");
            if (partes.length >= 6) {
                Evento evento = new Evento();
                evento.setId(Integer.parseInt(partes[0]));
                evento.setNome(desescaparString(partes[1]));
                evento.setEndereco(desescaparString(partes[2]));
                evento.setCategoria(EventCategory.valueOf(partes[3]));
                evento.setHorario(LocalDateTime.parse(partes[4], DATE_FORMATTER));
                evento.setDescricao(desescaparString(partes[5]));
                
                if (partes.length > 6 && !partes[6].isEmpty()) {
                    evento.setOrganizador(desescaparString(partes[6]));
                }
                if (partes.length > 7) {
                    evento.setCapacidadeMaxima(Integer.parseInt(partes[7]));
                }
                if (partes.length > 8) {
                    evento.setParticipantesConfirmados(Integer.parseInt(partes[8]));
                }
                
                return evento;
            }
        } catch (Exception e) {
            System.err.println("Erro ao converter linha para evento: " + linha);
        }
        return null;
    }

    /**
     * Converte um usuário para string para persistência
     */
    private static String usuarioParaString(Usuario usuario) {
        StringBuilder sb = new StringBuilder();
        sb.append(escaparString(usuario.getNome())).append(DELIMITER);
        sb.append(escaparString(usuario.getEmail())).append(DELIMITER);
        sb.append(escaparString(usuario.getTelefone())).append(DELIMITER);
        sb.append(escaparString(usuario.getCidade())).append(DELIMITER);
        sb.append(usuario.getIdade()).append(DELIMITER);
        sb.append(String.join(",", usuario.getInteressesCategorias())).append(DELIMITER);
        sb.append(usuario.getEventosConfirmados().stream()
                .map(String::valueOf)
                .reduce((a, b) -> a + "," + b)
                .orElse(""));
        return sb.toString();
    }

    /**
     * Converte uma string para usuário
     */
    private static Usuario stringParaUsuario(String linha) {
        try {
            String[] partes = linha.split("\\|\\|\\|");
            if (partes.length >= 5) {
                Usuario usuario = new Usuario();
                usuario.setNome(desescaparString(partes[0]));
                usuario.setEmail(desescaparString(partes[1]));
                usuario.setTelefone(desescaparString(partes[2]));
                usuario.setCidade(desescaparString(partes[3]));
                usuario.setIdade(Integer.parseInt(partes[4]));
                
                if (partes.length > 5 && !partes[5].isEmpty()) {
                    List<String> interesses = new ArrayList<>(Arrays.asList(partes[5].split(",")));
                    usuario.setInteressesCategorias(interesses);
                }
                
                if (partes.length > 6 && !partes[6].isEmpty()) {
                    List<Integer> eventos = new ArrayList<>();
                    for (String eventoId : partes[6].split(",")) {
                        if (!eventoId.trim().isEmpty()) {
                            eventos.add(Integer.parseInt(eventoId.trim()));
                        }
                    }
                    usuario.setEventosConfirmados(eventos);
                }
                
                return usuario;
            }
        } catch (Exception e) {
            System.err.println("Erro ao converter linha para usuário: " + linha);
        }
        return null;
    }

    /**
     * Escapa caracteres especiais na string
     */
    private static String escaparString(String str) {
        if (str == null) return "";
        return str.replace("|", "&#124;").replace("\n", "&#10;").replace("\r", "&#13;");
    }

    /**
     * Desescapa caracteres especiais na string
     */
    private static String desescaparString(String str) {
        if (str == null) return "";
        return str.replace("&#124;", "|").replace("&#10;", "\n").replace("&#13;", "\r");
    }
}
