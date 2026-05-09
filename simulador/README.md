# Simulador de Algoritmos de Substituição de Páginas

Projeto desenvolvido para a disciplina de **Sistemas Operacionais** do curso de Ciência da Computação na **Universidade de Fortaleza (UNIFOR)**.

---

## 1. Descrição

Este simulador compara o desempenho de quatro algoritmos de gerenciamento de memória virtual. O programa recebe uma sequência de páginas e o número de frames disponíveis, calcula as faltas de página para cada algoritmo e apresenta os resultados tanto no console quanto em uma interface gráfica com gráfico de barras comparativo.

---

## 2. Algoritmos Implementados

Foram escolhidos 4 dos 6 algoritmos estudados em sala:

| # | Algoritmo | Justificativa da escolha |
|---|-----------|--------------------------|
| 1 | **FIFO** (First In, First Out) | Algoritmo base; o mais simples de entender e implementar. |
| 2 | **LRU** (Least Recently Used) | Melhoria prática do FIFO; considera o histórico de acessos recentes. |
| 3 | **Relógio** (Clock / Segunda Chance) | Aproximação eficiente do LRU com menor overhead de implementação. |
| 4 | **Ótimo** (Belady's Algorithm) | Limite teórico inferior; serve como referência máxima de desempenho. |

> Juntos, esses quatro algoritmos cobrem um espectro completo: do mais simples ao ideal teórico, permitindo uma comparação didática significativa.

---

## 3. Tecnologias

- **Linguagem:** Java (sem dependências externas)
- **Interface gráfica:** Swing + Java2D (nativo do JDK)

---

## 4. Como Executar

O projeto está consolidado em um único arquivo (`Simulador.java`) para facilitar a portabilidade.

### Pré-requisito
- **Java JDK 8 ou superior** instalado.  
  Verificar com: `java -version`

### Opção A — VS Code / IDE

1. Abra a pasta do projeto no VS Code (com a extensão *Extension Pack for Java* instalada).
2. Abra o arquivo `Simulador.java`.
3. Clique no botão **Run** (ícone de Play) no canto superior direito.

### Opção B — Terminal / Linha de Comando

Execute os comandos abaixo dentro da pasta onde está o arquivo:

```bash
# 1. Compilar
javac -encoding UTF-8 Simulador.java

# 2. Rodar
java -Dfile.encoding=UTF-8 Simulador
```

> **Nota:** os parâmetros `-encoding UTF-8` e `-Dfile.encoding=UTF-8` garantem que acentos e caracteres especiais sejam exibidos corretamente em qualquer sistema operacional.

---

## 5. Funcionalidades

- **Entrada customizável:** sequência de páginas digitada diretamente na interface (separadas por espaço, vírgula ou ponto e vírgula).
- **Ajuste de frames:** spinner para definir o número de quadros de memória (1 a 20).
- **Saída no console:** exibe os resultados em formato texto ao iniciar e a cada simulação.
- **Interface gráfica (bônus):** cartões individuais com o total de faltas por algoritmo.
- **Gráfico de barras (bônus):** comparativo visual gerado automaticamente após cada simulação.

---

## 6. Exemplo de Saída (Console)

```
=== Simulador de Substituicao de Paginas ===
Sequencia : [1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5]
Frames    : 3

Metodo 1 (FIFO)    - 9 faltas de pagina
Metodo 2 (LRU)     - 10 faltas de pagina
Metodo 3 (Relogio) - 9 faltas de pagina
Metodo 4 (Otimo)   - 7 faltas de pagina
```

---

## 7. Estrutura do Projeto

```
Simulador.java   ← arquivo único com todo o código-fonte
README.md        ← este arquivo
```

---

## 8. Link para o Repositório

🔗 [https://github.com/SEU_USUARIO/SEU_REPOSITORIO](https://github.com/SEU_USUARIO/SEU_REPOSITORIO)

> Substitua o link acima pelo endereço real do seu repositório no GitHub antes de entregar.

---

## 👩‍💻 Autores

- **Lara Stephanny Lima Gomes**
- **Matheus Martins da Costa Lima**