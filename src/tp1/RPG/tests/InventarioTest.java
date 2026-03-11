package tp1.RPG.tests;

import tp1.RPG.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a classe {@link Inventario}.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
class InventarioTest {

    private Inventario inv;
    private Item pocao;
    private Item espada;
    private Item armadura;

    @BeforeEach
    void setUp() {
        inv      = new Inventario();
        pocao    = new Item("Poção de Vida", Item.CONSUMIVEL, 10, 30, 1);
        espada   = new Item("Espada Curta",  Item.ARMA,       25,  5, 1);
        armadura = new Item("Escudo",        Item.ARMADURA,   20,  3, 1);
    }

    @Test
    @DisplayName("Inventário começa vazio e com 0 ouro")
    void testIniciaTazio() {
        assertTrue(inv.getItens().isEmpty());
        assertEquals(0, inv.getOuro());
        assertNull(inv.getArmaEquipada());
        assertNull(inv.getArmaduraEquipada());
    }

    @Test
    @DisplayName("Adicionar e remover item funciona corretamente")
    void testAdicionarRemover() {
        inv.adicionarItem(pocao);
        assertEquals(1, inv.getItens().size());
        inv.removerItem(pocao);
        assertTrue(inv.getItens().isEmpty());
    }

    @Test
    @DisplayName("Adicionar e gastar ouro")
    void testOuro() {
        inv.adicionarOuro(50);
        assertEquals(50, inv.getOuro());
        assertTrue(inv.gastarOuro(30));
        assertEquals(20, inv.getOuro());
    }

    @Test
    @DisplayName("gastarOuro com saldo insuficiente → falso e não altera ouro")
    void testGastarOuroInsuficiente() {
        inv.adicionarOuro(10);
        assertFalse(inv.gastarOuro(20));
        assertEquals(10, inv.getOuro());
    }

    @Test
    @DisplayName("Equipar arma: sai do inventário e fica em armaEquipada")
    void testEquiparArma() {
        inv.adicionarItem(espada);
        inv.equiparArma(espada);
        assertEquals(espada, inv.getArmaEquipada());
        assertFalse(inv.getItens().contains(espada));
        assertEquals(5, inv.getBonusAtaque());
    }

    @Test
    @DisplayName("Trocar arma: arma anterior volta ao inventário")
    void testTrocarArma() {
        Item espada2 = new Item("Machado", Item.ARMA, 50, 12, 3);
        inv.adicionarItem(espada);
        inv.adicionarItem(espada2);
        inv.equiparArma(espada);
        inv.equiparArma(espada2);
        assertEquals(espada2, inv.getArmaEquipada());
        assertTrue(inv.getItens().contains(espada));
        assertEquals(12, inv.getBonusAtaque());
    }

    @Test
    @DisplayName("Equipar armadura: sai do inventário e fica em armaduraEquipada")
    void testEquiparArmadura() {
        inv.adicionarItem(armadura);
        inv.equiparArmadura(armadura);
        assertEquals(armadura, inv.getArmaduraEquipada());
        assertFalse(inv.getItens().contains(armadura));
        assertEquals(3, inv.getBonusDefesa());
    }

    @Test
    @DisplayName("Sem equipamento: bónus ataque e defesa são 0")
    void testBonusSemEquipamento() {
        assertEquals(0, inv.getBonusAtaque());
        assertEquals(0, inv.getBonusDefesa());
    }
}
