import view.ConsoleView;

/**
 * Classe principal do Sistema de Eventos
 * 
 * Este sistema implementa:
 * - Cadastro de usuários com validação
 * - Cadastro de eventos com categorias
 * - Confirmação e cancelamento de participação
 * - Listagem de eventos por diferentes critérios
 * - Persistência de dados em arquivos
 * - Interface de console amigável
 * 
 * @author Gustavo Costa
 * @version 1.0
 */
public class Main {
    public static void main(String[] args) {
        try {
            ConsoleView view = new ConsoleView();
            view.start();
        } catch (Exception e) {
            System.err.println("❌ Erro crítico na aplicação: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
