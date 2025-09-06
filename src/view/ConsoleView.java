package view;

import controller.EventController;
import model.Evento;
import model.EventCategory;
import model.Usuario;

import java.util.List;
import java.util.Scanner;

public class ConsoleView {
    private Scanner scanner;
    private EventController controller;

    public ConsoleView() {
        this.scanner = new Scanner(System.in);
        this.controller = new EventController();
    }

    public void start() {
        showHeader();

        if (!controller.isUsuarioLogado()) {
            System.out.println("🔸 Bem-vindo! Vamos fazer seu cadastro primeiro.\n");
            if (!cadastrarUsuario()) {
                System.out.println("❌ Cadastro cancelado. Encerrando aplicação.");
                return;
            }
        } else {
            System.out.println("🔸 Bem-vindo de volta, " + controller.getUsuarioLogado().getNome() + "!");
        }

        boolean continuar = true;
        while (continuar) {
            try {
                exibirMenuPrincipal();
                int opcao = lerInteiro("Escolha uma opção: ");
                
                switch (opcao) {
                    case 1 -> listarEventosDisponiveis();
                    case 2 -> cadastrarNovoEvento();
                    case 3 -> confirmarParticipacaoEvento();
                    case 4 -> visualizarMeusEventos();
                    case 5 -> cancelarParticipacaoEvento();
                    case 6 -> buscarEventos();
                    case 7 -> exibirRelatorios();
                    case 8 -> exibirPerfilUsuario();
                    case 0 -> {
                        continuar = false;
                        System.out.println("👋 Obrigado por usar o sistema de eventos!");
                    }
                    default -> System.out.println("❌ Opção inválida! Tente novamente.");
                }
                
                if (continuar) {
                    pausar();
                }
                
            } catch (Exception e) {
                System.out.println("❌ Erro: " + e.getMessage());
                pausar();
            }
        }
    }

    private void showHeader() {
        limparTela();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    🎉 SISTEMA DE EVENTOS 🎉                  ║");
        System.out.println("║              Cadastro e Notificação de Eventos               ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void exibirMenuPrincipal() {
        limparTela();
        showHeader();
        
        System.out.println("📋 MENU PRINCIPAL");
        System.out.println("─".repeat(50));
        System.out.println("1. 📅 Listar Eventos Disponíveis");
        System.out.println("2. ➕ Cadastrar Novo Evento");
        System.out.println("3. ✅ Confirmar Participação em Evento");
        System.out.println("4. 👤 Visualizar Meus Eventos");
        System.out.println("5. ❌ Cancelar Participação em Evento");
        System.out.println("6. 🔍 Buscar Eventos");
        System.out.println("7. 📊 Relatórios");
        System.out.println("8. 👤 Meu Perfil");
        System.out.println("0. 🚪 Sair");
        System.out.println("─".repeat(50));
    }

    private boolean cadastrarUsuario() {
        System.out.println("📝 CADASTRO DE USUÁRIO");
        System.out.println("─".repeat(30));
        
        try {
            String nome = lerString("Nome completo: ");
            String email = lerString("Email: ");
            String telefone = lerString("Telefone (ex: (11) 99999-9999): ");
            String cidade = lerString("Cidade: ");
            int idade = lerInteiro("Idade: ");
            
            controller.cadastrarUsuario(nome, email, telefone, cidade, idade);
            System.out.println("✅ Usuário cadastrado com sucesso!");
            return true;
            
        } catch (Exception e) {
            System.out.println("❌ Erro no cadastro: " + e.getMessage());
            return false;
        }
    }


    private void listarEventosDisponiveis() {
        limparTela();
        System.out.println("📅 EVENTOS DISPONÍVEIS");
        System.out.println("─".repeat(50));
        
        System.out.println("Escolha uma opção:");
        System.out.println("1. Todos os eventos futuros");
        System.out.println("2. Eventos acontecendo agora");
        System.out.println("3. Próximos eventos (24h)");
        System.out.println("4. Eventos por categoria");
        System.out.println("0. Voltar");
        
        int opcao = lerInteiro("Opção: ");
        
        List<Evento> eventos = null;
        String titulo = "";
        
        switch (opcao) {
            case 1 -> {
                eventos = controller.listarEventosFuturos();
                titulo = "🔮 EVENTOS FUTUROS";
            }
            case 2 -> {
                eventos = controller.listarEventosAcontecendoAgora();
                titulo = "🔴 EVENTOS ACONTECENDO AGORA";
            }
            case 3 -> {
                eventos = controller.listarProximosEventos();
                titulo = "⏰ PRÓXIMOS EVENTOS (24H)";
            }
            case 4 -> {
                EventCategory categoria = escolherCategoria();
                if (categoria != null) {
                    eventos = controller.listarEventosPorCategoria(categoria);
                    titulo = "📂 EVENTOS - " + categoria.getDescription().toUpperCase();
                }
            }
            case 0 -> {
                return;
            }
            default -> {
                System.out.println("❌ Opção inválida!");
                return;
            }
        }
        
        if (eventos != null) {
            exibirListaEventos(eventos, titulo);
        }
    }

    private void cadastrarNovoEvento() {
        limparTela();
        System.out.println("➕ CADASTRAR NOVO EVENTO");
        System.out.println("─".repeat(30));
        
        try {
            String nome = lerString("Nome do evento: ");
            String endereco = lerString("Endereço: ");
            
            EventCategory categoria = escolherCategoria();
            if (categoria == null) return;
            
            String dataHora = lerString("Data e hora (dd/MM/yyyy HH:mm): ");
            String descricao = lerString("Descrição: ");
            String organizador = lerString("Organizador (opcional): ");
            int capacidade = lerInteiro("Capacidade máxima (0 = ilimitado): ");
            
            controller.cadastrarEvento(nome, endereco, categoria, dataHora, 
                                     descricao, organizador, capacidade);
            
            System.out.println("✅ Evento cadastrado com sucesso!");
            
        } catch (Exception e) {
            System.out.println("❌ Erro ao cadastrar evento: " + e.getMessage());
        }
    }

    private void confirmarParticipacaoEvento() {
        limparTela();
        System.out.println("✅ CONFIRMAR PARTICIPAÇÃO");
        System.out.println("─".repeat(30));
        
        List<Evento> eventos = controller.listarEventosFuturos();
        if (eventos.isEmpty()) {
            System.out.println("📭 Não há eventos futuros disponíveis.");
            return;
        }
        
        exibirListaEventos(eventos, "🎯 EVENTOS DISPONÍVEIS PARA PARTICIPAÇÃO");
        
        try {
            int eventoId = lerInteiro("Digite o ID do evento para confirmar participação (0 para cancelar): ");
            if (eventoId == 0) return;
            
            controller.confirmarParticipacao(eventoId);
            System.out.println("✅ Participação confirmada com sucesso!");
            
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void visualizarMeusEventos() {
        limparTela();
        System.out.println("👤 MEUS EVENTOS");
        System.out.println("─".repeat(20));
        
        List<Evento> eventosConfirmados = controller.listarEventosConfirmados();
        if (eventosConfirmados.isEmpty()) {
            System.out.println("📭 Você não tem participação confirmada em nenhum evento.");
            return;
        }
        
        exibirListaEventos(eventosConfirmados, "🎫 MEUS EVENTOS CONFIRMADOS");
    }

    private void cancelarParticipacaoEvento() {
        limparTela();
        System.out.println("❌ CANCELAR PARTICIPAÇÃO");
        System.out.println("─".repeat(25));
        
        List<Evento> eventosConfirmados = controller.listarEventosConfirmados();
        if (eventosConfirmados.isEmpty()) {
            System.out.println("📭 Você não tem participação confirmada em nenhum evento.");
            return;
        }
        
        exibirListaEventos(eventosConfirmados, "🎫 MEUS EVENTOS CONFIRMADOS");
        
        try {
            int eventoId = lerInteiro("Digite o ID do evento para cancelar participação (0 para voltar): ");
            if (eventoId == 0) return;
            
            controller.cancelarParticipacao(eventoId);
            System.out.println("✅ Participação cancelada com sucesso!");
            
        } catch (Exception e) {
            System.out.println("❌ Erro: " + e.getMessage());
        }
    }

    private void buscarEventos() {
        limparTela();
        System.out.println("🔍 BUSCAR EVENTOS");
        System.out.println("─".repeat(20));
        
        String busca = lerString("Digite parte do nome do evento: ");
        if (busca.trim().isEmpty()) return;
        
        List<Evento> resultados = controller.buscarEventosPorNome(busca);
        
        if (resultados.isEmpty()) {
            System.out.println("📭 Nenhum evento encontrado com o termo: " + busca);
        } else {
            exibirListaEventos(resultados, "🔍 RESULTADOS DA BUSCA: " + busca);
        }
    }

    private void exibirRelatorios() {
        limparTela();
        System.out.println("📊 RELATÓRIOS");
        System.out.println("─".repeat(15));
        
        System.out.println("📈 Estatísticas Gerais:");
        System.out.println("  • Total de eventos: " + controller.getTotalEventos());
        System.out.println("  • Eventos futuros: " + controller.getTotalEventosFuturos());
        System.out.println("  • Eventos passados: " + (controller.getTotalEventos() - controller.getTotalEventosFuturos()));
        
        List<Evento> eventosAcontecendo = controller.listarEventosAcontecendoAgora();
        System.out.println("  • Eventos acontecendo agora: " + eventosAcontecendo.size());
        
        if (!eventosAcontecendo.isEmpty()) {
            System.out.println("\n🔴 EVENTOS ACONTECENDO AGORA:");
            for (Evento evento : eventosAcontecendo) {
                System.out.println("  ▶ " + evento.getNome() + " - " + evento.getEndereco());
            }
        }
        
        System.out.println("\n📂 Eventos por Categoria:");
        for (EventCategory categoria : EventCategory.values()) {
            int count = controller.listarEventosPorCategoria(categoria).size();
            if (count > 0) {
                System.out.println("  • " + categoria.getDescription() + ": " + count);
            }
        }
    }

    private void exibirPerfilUsuario() {
        limparTela();
        System.out.println("👤 MEU PERFIL");
        System.out.println("─".repeat(15));
        
        Usuario usuario = controller.getUsuarioLogado();
        if (usuario != null) {
            System.out.println("Nome: " + usuario.getNome());
            System.out.println("Email: " + usuario.getEmail());
            System.out.println("Telefone: " + usuario.getTelefone());
            System.out.println("Cidade: " + usuario.getCidade());
            System.out.println("Idade: " + usuario.getIdade());
            System.out.println("Eventos confirmados: " + usuario.getEventosConfirmados().size());
        }
    }

    private EventCategory escolherCategoria() {
        System.out.println("\n📂 Categorias disponíveis:");
        EventCategory[] categorias = EventCategory.values();
        
        for (int i = 0; i < categorias.length; i++) {
            System.out.println((i + 1) + ". " + categorias[i].getDescription());
        }
        
        int opcao = lerInteiro("Escolha uma categoria (1-" + categorias.length + "): ");
        
        if (opcao >= 1 && opcao <= categorias.length) {
            return categorias[opcao - 1];
        } else {
            System.out.println("❌ Categoria inválida!");
            return null;
        }
    }

    private void exibirListaEventos(List<Evento> eventos, String titulo) {
        limparTela();
        System.out.println(titulo);
        System.out.println("═".repeat(titulo.length()));
        
        if (eventos.isEmpty()) {
            System.out.println("📭 Nenhum evento encontrado.");
            return;
        }
        
        for (Evento evento : eventos) {
            System.out.println("\n" + "─".repeat(60));
            System.out.println("🆔 ID: " + evento.getId());
            System.out.println("📝 Nome: " + evento.getNome());
            System.out.println("📂 Categoria: " + evento.getCategoria().getDescription());
            System.out.println("📅 Data/Hora: " + evento.getHorarioFormatado());
            System.out.println("📍 Local: " + evento.getEndereco());
            System.out.println("📄 Descrição: " + evento.getDescricao());
            System.out.println("🎯 Status: " + evento.getStatusEvento());
            
            if (evento.getOrganizador() != null && !evento.getOrganizador().isEmpty()) {
                System.out.println("👤 Organizador: " + evento.getOrganizador());
            }
            
            if (evento.getCapacidadeMaxima() > 0) {
                System.out.println("👥 Participantes: " + evento.getParticipantesConfirmados() + 
                                 "/" + evento.getCapacidadeMaxima());
            }
            
            if (controller.getUsuarioLogado() != null && 
                controller.getUsuarioLogado().isConfirmadoParaEvento(evento.getId())) {
                System.out.println("✅ VOCÊ ESTÁ PARTICIPANDO");
            }
        }
        System.out.println("\n" + "─".repeat(60));
    }

    private String lerString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Lê um input inteiro do usuário com validação
     */
    private int lerInteiro(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("❌ Por favor, digite um número válido.");
            }
        }
    }

    /**
     * Pausa a execução aguardando entrada do usuário
     */
    private void pausar() {
        System.out.println("\n⏸️  Pressione ENTER para continuar...");
        scanner.nextLine();
    }

    private void limparTela() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[2J\033[H");
            }
        } catch (Exception e) {
            // Se não conseguir limpar, imprime algumas linhas em branco
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
}
