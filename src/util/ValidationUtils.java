package util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Classe utilitária para validações e formatações
 */
public class ValidationUtils {
    
    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");
    
    private static final Pattern PHONE_PATTERN = 
        Pattern.compile("^\\(?\\d{2}\\)?[\\s-]?\\d{4,5}[\\s-]?\\d{4}$");
    
    private static final DateTimeFormatter INPUT_DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static boolean isEmailValido(String email) {
        return email != null && EMAIL_PATTERN.matcher(email).matches();
    }

    public static boolean isTelefoneValido(String telefone) {
        return telefone != null && PHONE_PATTERN.matcher(telefone).matches();
    }

    public static boolean isIdadeValida(int idade) {
        return idade >= 16 && idade <= 120;
    }

    public static boolean isNomeValido(String nome) {
        return nome != null && !nome.trim().isEmpty() && nome.trim().length() >= 2;
    }

    public static boolean isCidadeValida(String cidade) {
        return cidade != null && !cidade.trim().isEmpty() && cidade.trim().length() >= 2;
    }

    public static LocalDateTime parseDateTime(String dateTimeStr) throws DateTimeParseException {
        return LocalDateTime.parse(dateTimeStr, INPUT_DATE_FORMATTER);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(INPUT_DATE_FORMATTER);
    }

    public static boolean isDataFutura(LocalDateTime dateTime) {
        return dateTime.isAfter(LocalDateTime.now());
    }

    public static boolean isStringValida(String str) {
        return str != null && !str.trim().isEmpty();
    }

    /**
     * Normaliza uma string removendo espaços extras
     */
    public static String normalizarString(String str) {
        if (str == null) return "";
        return str.trim().replaceAll("\\s+", " ");
    }

    public static boolean isNumeroValido(int numero, int min, int max) {
        return numero >= min && numero <= max;
    }
}
