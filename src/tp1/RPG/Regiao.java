package tp1.RPG;

import java.util.Random;

/**
 * Representa uma região do mapa do jogo, com inimigos próprios, boss e fórmula de dificuldade.
 * A dificuldade escala com o nível do jogador (máximo nível 10) somado ao {@code nivelBase} da região,
 * garantindo que cada região começa onde a anterior terminou.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
public class Regiao {

    public static final String FLORESTA = "Floresta";
    public static final String DESERTO  = "Deserto";
    public static final String NEVE     = "Neve";
    public static final String TREVAS   = "Trevas Eternas";

    private String   nome;
    private String   emojiHeader;
    private String   emojiExplora;
    private String[] nomesInimigos;
    private int[][]  statsInimigos; // { vida, ataque, defesa, exp, ouro }
    private String   bossNome;
    private String   bossRaca;
    private int[]    bossStats;
    private int      nivelBase;        // offset de nivel para escala (0=Floresta, 9=Deserto, 18=Neve, 30=Trevas)
    private int      bonusPorNivel;    // incremento por nivel efetivo

    public Regiao(String nome, String emojiHeader, String emojiExplora,
                  String[] nomesInimigos, int[][] statsInimigos,
                  String bossNome, String bossRaca, int[] bossStats,
                  int nivelBase, int bonusPorNivel) {
        this.nome          = nome;
        this.emojiHeader   = emojiHeader;
        this.emojiExplora  = emojiExplora;
        this.nomesInimigos = nomesInimigos;
        this.statsInimigos = statsInimigos;
        this.bossNome      = bossNome;
        this.bossRaca      = bossRaca;
        this.bossStats     = bossStats;
        this.nivelBase     = nivelBase;
        this.bonusPorNivel = bonusPorNivel;
    }

    public String getNome()         { return nome; }
    public String getEmojiHeader()  { return emojiHeader; }
    public String getEmojiExplora() { return emojiExplora; }
    public String getBossNome()     { return bossNome; }
    public String getBossRaca()     { return bossRaca; }

    // ---------- Geração de inimigos ----------

    /**
     * Gera um inimigo aleatório da região, escalado com o nível do jogador (cap: 10).
     *
     * @param nivelJogador nível atual do personagem
     * @param rnd          gerador de números aleatórios
     * @return novo {@link Inimigo} com stats escalados
     */
    public Inimigo gerarInimigoAleatorio(int nivelJogador, Random rnd) {
        int efetivo   = Math.min(nivelJogador, 10) + nivelBase;
        int bonus     = (efetivo - 1) * bonusPorNivel;
        int bonusOuro = (efetivo - 1) * (bonusPorNivel / 2 + 1);
        int idx = rnd.nextInt(nomesInimigos.length);
        int[] s = statsInimigos[idx];
        return new Inimigo(
            nomesInimigos[idx],
            s[0] + bonus,            // vida
            s[1] + bonus / 4,        // ataque (escala mais lento)
            s[2],                    // defesa fixa por region
            s[3] + bonus / 2,        // exp
            s[4] + bonusOuro         // ouro
        );
    }

    /**
     * Gera o boss da região, escalado com o nível do jogador (cap: 10, bónus dobrado).
     *
     * @param nivelJogador nível atual do personagem
     * @return novo {@link Inimigo} representando o boss
     */
    public Inimigo gerarBoss(int nivelJogador) {
        int efetivo   = Math.min(nivelJogador, 10) + nivelBase;
        int bonus     = (efetivo - 1) * bonusPorNivel * 2;   // boss escala mais
        int bonusOuro = (efetivo - 1) * bonusPorNivel;
        String nomeCompleto = bossNome + " [" + bossRaca + " Lv." + (nivelJogador + 2) + "]";
        return new Inimigo(
            nomeCompleto,
            bossStats[0] + bonus,
            bossStats[1] + bonus / 6,
            bossStats[2],
            bossStats[3] + bonus,
            bossStats[4] + bonusOuro
        );
    }

    // ---------- Factories ----------

    /**
     * FLORESTA — nivelBase=0, bonusPorNivel=4
     * Nivel 1: bonus=0  | Nivel 10: bonus=36
     * Monstros relativamente fracos, serve de tutorial.
     */
    public static Regiao criarFloresta() {
        String[] n = {
            "Goblin", "Lobo", "Aranha Gigante", "Bandido",
            "Javali Selvagem", "Serpente Venenosa", "Troll das Arvores", "Duende Sombrio"
        };
        int[][] s = {
            {  60,  9,  2,  20,  5 }, {  50, 11,  1,  18,  4 },
            {  70, 10,  3,  22,  6 }, {  80, 13,  3,  28, 10 },
            {  90, 12,  4,  25,  7 }, {  55, 14,  1,  24,  8 },
            { 160, 16,  8,  60, 25 }, {  75, 12,  5,  30, 12 }
        };
        // Boss: Rei dos Goblins — moderado
        int[] b = { 450, 24, 10, 150, 80 };
        return new Regiao(FLORESTA, "🏕️ ", "🌲", n, s,
                "Rei dos Goblins 👑", "Goblin Rei", b, 0, 4);
    }

    /**
     * DESERTO — nivelBase=9, bonusPorNivel=5
     * No nivel 1 do jogador: efetivo=10, bonus=36 (= Floresta nivel 10)
     * No nivel 10: efetivo=19, bonus=90
     */
    public static Regiao criarDeserto() {
        String[] n = {
            "Escorpiao Gigante", "Mumia", "Ladrao da Areia", "Serpente do Deserto",
            "Abutre Mutante", "Espirito do Calor", "Guerreiro Esqueleto", "Camelo Demoniaco"
        };
        int[][] s = {
            {  90, 13,  3,  30,  9 }, { 110, 12,  6,  55, 14 },
            {  80, 15,  2,  32, 16 }, {  95, 13,  4,  35, 11 },
            { 100, 14,  5,  40, 13 }, { 110, 12,  7,  45, 16 },
            { 120, 16,  9,  60, 21 }, { 130, 17,  7,  65, 23 }
        };
        // Boss: Farao — mais difícil
        int[] b = { 750, 34, 15, 220, 130 };
        return new Regiao(DESERTO, "🏜️ ", "🌵", n, s,
                "Farao Amaldicoado 💀", "Lich", b, 9, 5);
    }

    /**
     * NEVE — nivelBase=18, bonusPorNivel=6
     * No nivel 1: efetivo=19, bonus=108 (já parte do nivel 10 do Deserto)
     * No nivel 10: efetivo=28, bonus=162
     */
    public static Regiao criarNeve() {
        String[] n = {
            "Lobo Artico", "Yeti", "Espirito do Gelo", "Urso Polar Sombrio",
            "Guerreiro Viking Morto-Vivo", "Golem de Gelo", "Corvo das Trevas", "Cacador Congelado"
        };
        int[][] s = {
            { 130, 15,  4,  38, 10 }, { 200, 20,  9,  70, 22 },
            { 140, 17,  6,  48, 14 }, { 220, 22, 12,  80, 26 },
            { 180, 20, 10,  70, 24 }, { 240, 18, 16,  88, 30 },
            { 110, 22,  3,  44, 12 }, { 160, 24,  7,  65, 22 }
        };
        // Boss: Dragão do Gelo — muito difícil
        int[] b = { 1200, 42, 20, 280, 180 };
        return new Regiao(NEVE, "❄️ ", "🌨️", n, s,
                "Dragao do Gelo 🐉", "Dragao Anciao", b, 18, 6);
    }

    /**
     * TREVAS ETERNAS — nivelBase=30, bonusPorNivel=7
     * Inimigos MUITO fortes. Boss Final requer estrategia total.
     */
    public static Regiao criarTrevasEternas() {
        String[] n = {
            "Sombra Demoniaca", "Anjo Caido", "Guardiao do Vazio",
            "Espectro Anciao", "Demonio de Sangue"
        };
        int[][] s = {
            { 200, 28,  6,  80, 25 }, { 250, 32, 10,  95, 32 },
            { 300, 26, 15, 100, 38 }, { 270, 35,  9, 110, 42 },
            { 320, 38, 12, 120, 48 }
        };
        // Boss: O Deus das Trevas — vida=2000 de base, atq=65, def=30 — requer poções e boa armadura!
        // vida=2000 de base, atq=65, def=30 — boss quase impossivel sem preparacao!
        int[] b = { 2000, 65, 30, 500, 300 };
        return new Regiao(TREVAS, "🌑", "🔥", n, s,
                "O Deus das Trevas", "Entidade Primordial", b, 30, 7);
    }
}
