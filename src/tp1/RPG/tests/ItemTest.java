package tp1.RPG.tests;

import tp1.RPG.*;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitários para a classe {@link Item}.
 *
 * @author Gabriel Siopa
 * @version 1.0
 */
class ItemTest {

    @Test
    @DisplayName("Criação de consumível com atributos corretos")
    void testCriacaoConsumivel() {
        Item pocao = new Item("Poção de Vida", Item.CONSUMIVEL, 10, 30, 1);
        assertEquals("Poção de Vida", pocao.getNome());
        assertEquals(Item.CONSUMIVEL, pocao.getTipo());
        assertEquals(10,             pocao.getPreco());
        assertEquals(30,             pocao.getEfeito());
        assertEquals(1,              pocao.getNivelMinimo());
    }

    @Test
    @DisplayName("isConsumivel / isArma / isArmadura corretos")
    void testTipos() {
        Item pocao    = new Item("Poção",  Item.CONSUMIVEL, 10, 30, 1);
        Item arma     = new Item("Espada", Item.ARMA,       25,  5, 1);
        Item armadura = new Item("Escudo", Item.ARMADURA,   20,  3, 1);

        assertTrue(pocao.isConsumivel());    assertFalse(pocao.isArma());    assertFalse(pocao.isArmadura());
        assertFalse(arma.isConsumivel());    assertTrue(arma.isArma());      assertFalse(arma.isArmadura());
        assertFalse(armadura.isConsumivel());assertFalse(armadura.isArma()); assertTrue(armadura.isArmadura());
    }

    @Test
    @DisplayName("disponivelPara: nível suficiente → verdadeiro")
    void testDisponivelParaOk() {
        Item espada = new Item("Espada", Item.ARMA, 25, 5, 3);
        assertTrue(espada.disponivelPara(3));
        assertTrue(espada.disponivelPara(10));
    }

    @Test
    @DisplayName("disponivelPara: nível insuficiente → falso")
    void testDisponivelParaNivelInsuficiente() {
        Item espada = new Item("Espada Lendária", Item.ARMA, 100, 25, 5);
        assertFalse(espada.disponivelPara(4));
        assertFalse(espada.disponivelPara(1));
    }

    @Test
    @DisplayName("toString contém nome e tipo corretamente")
    void testToString() {
        Item arma     = new Item("Espada Curta", Item.ARMA,     25,  5, 1);
        Item armadura = new Item("Escudo",       Item.ARMADURA, 20,  3, 1);
        Item pocao    = new Item("Poção",        Item.CONSUMIVEL,10, 30, 1);

        assertTrue(arma.toString().contains("Espada Curta"));
        assertTrue(arma.toString().contains("Arma"));
        assertTrue(armadura.toString().contains("Armadura"));
        assertTrue(pocao.toString().contains("Consumível"));
    }
}
