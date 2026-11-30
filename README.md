# Nexo Postal: Simulador de Rotas

Aplicação JavaFX que simula a distribuição de uma rede de unidades dos Correios. Cada cidade é um vértice de um grafo e cada estrada é uma aresta com peso em km. O programa resolve dois problemas clássicos e mostra o resultado com a animação de um caminhão percorrendo a rota:

- **Menor caminho** entre duas cidades: algoritmo de **Dijkstra**.
- **Menor circuito** que visita todas as cidades e volta à origem (Problema do Caixeiro-Viajante): **Força Bruta**.

Projeto da disciplina Estrutura de Dados Não Lineares (ADS, IFRN).


- Dijkstra no grafo de 5 cidades
![Dijkstra no grafo de 5 cidades](imgs/img.png)

- Força Bruta no grafo de 5 cidades
![Força Bruta no grafo de 5 cidades](imgs/img_1.png)

-  Dijkstra no grafo de 18 cidades
![Dijkstra no grafo de 18 cidades](imgs/img_2.png)




## Como executar

Requisitos: **Java 21** e **Maven**.

```bash
mvn javafx:run   # abre a aplicação
mvn test         # roda os testes
```

## Grafos e número de cidades

Os dois grafos são os usados em aula: não direcionados, com pesos não negativos e **incompletos** (nem toda cidade tem estrada direta para todas as outras).

| Grafo | Cidades | Arestas | Dijkstra | Força Bruta |
|---|---|---|---|---|
| Pequeno | 5 | 8 | sim | sim |
| Grande | 18 | 44 | sim | não (inviável) |

## Algoritmos

### Dijkstra (`DijkstraService`)

Encontra o menor caminho entre uma origem e um destino. Guarda a menor distância conhecida até cada cidade, escolhe sempre a cidade pendente mais próxima da origem (fila de prioridade) e verifica se, passando por ela, dá para chegar mais perto das vizinhas (relaxamento). Ao escolher uma cidade, sua distância passa a ser definitiva. O caminho é reconstruído pelos predecessores.

- Segue a lógica dos slides (vetor de distâncias, conjunto de vértices fechados, relaxamento, vetor de predecessores), usando fila de prioridade para achar o mínimo.
- Só aceita pesos não negativos (`Graph.addEdge` rejeita negativos).
- **Complexidade da implementação:** O(V·E), pois percorre a lista de arestas a cada cidade processada. Com lista de adjacência seria O((V+E) log V).

### Força Bruta (`BruteForceService`)

Fixa a cidade de origem, gera **todas as permutações** das outras cidades, calcula o custo de cada circuito (incluindo a volta à origem) e guarda o menor. Permutações que usam uma aresta inexistente são descartadas.

- **Complexidade:** O(n!). Com a origem fixa são (n−1)! permutações.
- **Limite do projeto: 11 cidades.** Com 11 são 10! = 3,6 milhões de permutações (menos de 1 segundo). Acima disso a aplicação desabilita a opção.
- O problema é NP-Completo: não se conhece algoritmo exato eficiente para o caso geral.

## Resultados

| Grafo | Algoritmo | Entrada | Resultado |
|---|---|---|---|
| 5 cidades | Força Bruta | origem 1 | **15 km**, circuito 1 → 2 → 3 → 5 → 4 → 1; 24 permutações testadas, 8 válidas |
| 5 cidades | Dijkstra | 1 → 5 | **6 km** (empate: direto, ou via cidade 4) |
| 18 cidades | Dijkstra | 1 → 18 | **93 km**, caminho 1 → 13 → 14 → 17 → 18 |

Valores conferidos por métodos independentes (Held-Karp para o circuito e Floyd-Warshall para os caminhos) e cobertos por testes automatizados.

**Tempo da Força Bruta no grafo de 5 cidades:** **[PREENCHER]** (exibido no status da aplicação).

## Por que não há Força Bruta no grafo de 18 cidades

Seriam 17! ≈ 3,6 × 10¹⁴ circuitos. A cerca de 9 milhões de permutações por segundo, levaria **mais de um ano**. Por isso, no grafo de 18 cidades a aplicação desabilita a Força Bruta e mostra um aviso, deixando apenas o Dijkstra. É o ponto da aula: o custo cresce de forma fatorial.

| Cidades | Permutações (n−1)! |
|---|---|
| 5 | 24 |
| 11 (limite) | 3.628.800 |
| 12 | 39.916.800 |
| 18 | ≈ 3,6 × 10¹⁴ |

## Estrutura do projeto

```
src/main/java/br/com/caixeiro
├── Main.java          # inicia a aplicação JavaFX
├── model              # Node, Edge, Graph, DijkstraResult, TspResult
├── service            # DijkstraService, BruteForceService, GraphFactory
├── controller         # DashboardController (liga a interface aos algoritmos)
└── view               # DashboardView, GraphView, PostalTruckView
src/test/java/...      # testes JUnit 5 dos dois algoritmos
```

Os algoritmos ficam em `service`, sem dependência de JavaFX, e por isso são testados isoladamente.

## Testes

18 testes automatizados (JUnit 5), todos passando:

- **Força Bruta (11):** circuito válido, cada cidade uma vez, retorno à origem, ótimo de 15, distância igual à soma das arestas, contagem de permutações (24 testadas, 8 válidas), exemplo de 4 cidades dos slides (custo 11), grafo sem circuito, entradas inválidas e recusa acima do limite.
- **Dijkstra (7):** caminho entre duas cidades, origem igual ao destino, exemplo dos slides (0 → 3 = 9), destino inalcançável, distâncias no grafo de 18 cidades, nó fora do grafo e regressão da fila de prioridade.

## Limitações

- Layout fixo para os grafos de 5 e de 18 cidades.
- Grafos não direcionados.
- Força Bruta limitada a 11 cidades e executada na thread da interface.
- Dijkstra e Força Bruta são independentes: a Força Bruta só aceita circuitos que usam arestas existentes.