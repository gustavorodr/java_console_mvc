# 🎉 Sistema de Eventos - Java Console MVC

Sistema de cadastro e notificação de eventos desenvolvido em Java seguindo o padrão arquitetural MVC (Model-View-Controller).

## 🚀 Como Executar

### Pré-requisitos
- Java JDK 11 ou superior
- Terminal/Console

### Compilação e Execução

### Opção 1: Script Automático
```bash
./run.sh
```

### Opção 2: Manual

1. **Compile o projeto:**
   ```bash
   javac -d . src/**/*.java src/*.java
   ```

2. **Execute a aplicação:**
   ```bash
   java Main
   ```

### Estrutura de Arquivos Gerados
```
data/
├── events.data    # Dados dos eventos
└── users.data     # Dados do usuário
```

## 🎮 Como Usar

### Primeiro Acesso
1. Execute a aplicação
2. Faça seu cadastro com dados válidos
3. Explore o menu principal

### Menu Principal
- **📅 Listar Eventos**: Visualize eventos por diferentes critérios
- **➕ Cadastrar Evento**: Adicione novos eventos ao sistema
- **✅ Confirmar Participação**: Confirme presença em eventos
- **👤 Meus Eventos**: Visualize seus eventos confirmados
- **❌ Cancelar Participação**: Cancele sua participação
- **🔍 Buscar Eventos**: Encontre eventos por nome
- **📊 Relatórios**: Visualize estatísticas do sistema
- **👤 Perfil**: Visualize seus dados cadastrais

### Exemplos de Uso

#### Cadastro de Evento
```
Nome: Festival de Música Eletrônica
Endereço: Parque Villa-Lobos, São Paulo
Categoria: Show
Data/Hora: 15/12/2025 20:00
Descrição: Grande festival com DJs internacionais
```

#### Formato de Data
- Use sempre: `dd/MM/yyyy HH:mm`
- Exemplo: `25/12/2025 14:30`
