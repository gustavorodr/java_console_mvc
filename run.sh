#!/bin/bash

echo "🔧 Compilando Sistema de Eventos..."

# Limpa compilações anteriores
find . -name "*.class" -delete

javac -d . src/**/*.java src/*.java

if [ $? -eq 0 ]; then
    echo "✅ Compilação concluída com sucesso!"
    echo "🚀 Iniciando aplicação..."
    echo ""
    java Main
else
    echo "❌ Erro na compilação!"
    exit 1
fi
