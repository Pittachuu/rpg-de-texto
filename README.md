# 🗡️ RPG de Texto em Java

> Jogo RPG de texto baseado em combate por turnos, escrito em Java puro para execução na consola.
> **Autor:** Gabriel Siopa | **Versão:** 1.0 | **Java:** 21+

---

## 🤖 Desenvolvimento com IA

Este projeto foi desenvolvido exclusivamente com a assistente de IA **Antigravity (Google DeepMind)**.
A IA foi utilizada para:
- Geração e refatorização de código Java
- Criação de testes unitários com JUnit 5
- Documentação (Javadoc, README, arquitetura)
- Remoção de complexidade desnecessária

---

## 🎮 Como Jogar

### Pré-requisitos
- Java 21 ou superior instalado

### Compilar
```bash
cd tp1
javac -encoding UTF-8 -d out src/tp1/RPG/*.java
```

### Executar
```bash
java -cp out tp1.RPG.Jogo
```

### Executar testes
```bash
javac -encoding UTF-8 -cp "out;src/tp1/RPG/lib/junit-standalone.jar" -d out src/tp1/RPG/tests/*.java
java -jar src/tp1/RPG/lib/junit-standalone.jar execute --class-path out --scan-class-path
```

---

## ✨ Funcionalidades

### 🏕️ Regiões e Progressão
O jogo tem 4 regiões com dificuldade crescente:

| Região | Desbloqueio | Boss |
|--------|------------|------|
| 🏕️ Floresta | Início do jogo | Rei dos Goblins 👑 |
| 🏜️ Deserto | Após boss da Floresta | Faraó Amaldiçoado 💀 |
| ❄️ Neve | Após boss do Deserto | Dragão do Gelo 🐉 |
| 🌑 Trevas Eternas | Após boss da Neve (secreto) | O Deus das Trevas |

- Cada região tem **8 monstros únicos**
- O **boss** aparece após **10 explorações**
- Podes **mudar de região** livremente após desbloqueio

### ⚔️ Personagem
Personagem único com stats iniciais: **100 vida · 15 ataque · 8 defesa**

Ao subir de nível ganha automaticamente: **+20 vida máx · +3 ataque · +2 defesa**

### 🏪 Loja
Itens disponíveis conforme o nível do jogador:

| Tipo | Itens (nível mínimo) |
|------|---------------------|
| Consumíveis | Poção de Vida (1), Poção Grande (3), Elixir de Cura (6) |
| Armas | Espada Curta (1), Machado de Ferro (3), Espada de Aço (5), Espada Lendária (8) |
| Armaduras | Escudo de Madeira (1), Armadura de Couro (3), Peitoral de Ferro (5), Armadura Lendária (8) |

Armas e armaduras não podem ser compradas em duplicado.

### ⚔️ Combate
Em cada turno o jogador escolhe:
1. **Atacar** – dano físico (ataque − defesa inimigo)
2. **Fugir** – 60% de chance de sucesso (impossível em boss)
3. **Usar item** – consumível do inventário

---

## 🏗️ Estrutura do Projeto

```
tp1/
├── src/tp1/RPG/
│   ├── Jogo.java          ← Ponto de entrada (main)
│   ├── Personagem.java    ← Herói jogável
│   ├── Inimigo.java       ← Inimigos e bosses
│   ├── Batalha.java       ← Combate por turnos
│   ├── Inventario.java    ← Gestão de itens e equipamento
│   ├── Item.java          ← Modelo de item
│   ├── Regiao.java        ← Regiões e geração de inimigos
│   ├── Loja.java          ← Loja de itens
│   ├── lib/
│   │   └── junit-standalone.jar
│   └── tests/
│       ├── ItemTest.java
│       ├── InventarioTest.java
│       └── PersonagemTest.java
└── out/                   ← Classes compiladas
```

---

## 📊 Testes Unitários

| Ficheiro | Testes |
|----------|--------|
| `ItemTest` | 5 |
| `InventarioTest` | 8 |
| `PersonagemTest` | 8 |
| **Total** | **21 ✅ 0 ❌** |
