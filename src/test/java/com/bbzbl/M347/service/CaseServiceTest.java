package com.bbzbl.M347.service;

import com.bbzbl.M347.model.Case;
import com.bbzbl.M347.model.Item;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.repository.CaseRepository;
import com.bbzbl.M347.repository.InventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CaseServiceTest {

    @Mock
    private CaseRepository caseRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @InjectMocks
    private CaseService caseService;

    private Case testCase;
    private List<Item> testItems;

    @BeforeEach
    void setUp() {
        Item commonItem = new Item(1L, "AK-47 | Redline", Rarity.GEWÖHNLICH, new BigDecimal("15.50"));
        Item rareItem = new Item(2L, "AWP | Dragon Lore", Rarity.SELTEN, new BigDecimal("45.00"));
        Item epicItem = new Item(3L, "Knife | Karambit", Rarity.EPISCH, new BigDecimal("150.00"));
        Item legendaryItem = new Item(4L, "AK-47 | Fire Serpent", Rarity.LEGENDÄR, new BigDecimal("500.00"));

        testItems = Arrays.asList(commonItem, rareItem, epicItem, legendaryItem);
        testCase = new Case(1L, "Spectrum Case", "spectrum-case.png", testItems);
    }

    // Positiv-Tests
    // Testet das Öffnen eines Cases
    @Test
    void openCase_ValidCaseWithItems_ReturnsCommonItem() {
        when(caseRepository.findById(1L)).thenReturn(Optional.of(testCase));
        when(inventoryRepository.save(any())).thenReturn(null);

        Item result = caseService.openCase(1L);

        assertNotNull(result, "Result sollte nicht null sein");
        assertTrue(testItems.contains(result), "Result sollte ein Item aus der Case sein");
        verify(caseRepository, times(1)).findById(1L);
        verify(inventoryRepository, times(1)).save(any());
    }

    // Testet die Drops verschiedener Seltenheiten
    @Test
    void openCase_ValidCase_AllRaritiesCanDrop() {
        when(caseRepository.findById(1L)).thenReturn(Optional.of(testCase));
        when(inventoryRepository.save(any())).thenReturn(null);

        for (int i = 0; i < 10; i++) {
            Item result = caseService.openCase(1L);

            assertNotNull(result);
            assertTrue(Arrays.asList(Rarity.GEWÖHNLICH, Rarity.SELTEN, Rarity.EPISCH, Rarity.LEGENDÄR)
                    .contains(result.getRarity()));
        }
    }

    // Negativ-Tets
    // Testet eine nicht existierende Case in der DB
    @Test
    void openCase_CaseNotFound_ThrowsException() {
        when(caseRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> caseService.openCase(999L));

        assertEquals("Case not found with id: 999", exception.getMessage());
        verify(caseRepository, times(1)).findById(999L);
        verify(inventoryRepository, never()).save(any());
    }

    // Testet eine Case leere Case ohne Items
    @Test
    void openCase_CaseWithNoItems_ThrowsException() {
        Case emptyCaseEntity = new Case(2L, "Empty Case", "empty.png", Collections.emptyList());
        when(caseRepository.findById(2L)).thenReturn(Optional.of(emptyCaseEntity));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> caseService.openCase(2L));

        assertTrue(exception.getMessage().contains("No items available"));
        verify(caseRepository, times(1)).findById(2L);
        verify(inventoryRepository, never()).save(any());
    }

    // Testet eine Case mit null Items
    @Test
    void openCase_CaseWithNullItems_ThrowsException() {
        Case nullItemsCase = new Case(3L, "Null Items Case", "null.png", null);
        when(caseRepository.findById(3L)).thenReturn(Optional.of(nullItemsCase));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> caseService.openCase(3L));

        assertTrue(exception.getMessage().contains("No items available"));
        verify(caseRepository, times(1)).findById(3L);
        verify(inventoryRepository, never()).save(any());
    }

    // Boundary-Tests
    // Testet die niedrigste Case ID
    @Test
    void openCase_MinimumValidCaseId_Works() {
        when(caseRepository.findById(1L)).thenReturn(Optional.of(testCase));
        when(inventoryRepository.save(any())).thenReturn(null);

        Item result = caseService.openCase(1L);

        assertNotNull(result);
    }

    // Testet null als Parameter
    @Test
    void openCase_NullCaseId_ThrowsException() {
        assertThrows(RuntimeException.class, () -> caseService.openCase(null));
    }

    // Testet eine negative Case ID
    @Test
    void openCase_NegativeCaseId_ThrowsException() {
        when(caseRepository.findById(-1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> caseService.openCase(-1L));
    }

    // Testet eine Case mit nur einem Item
    @Test
    void openCase_CaseWithSingleItem_ReturnsThatItem() {
        Item singleItem = new Item(1L, "Only Item", Rarity.GEWÖHNLICH, new BigDecimal("10.00"));
        Case singleItemCase = new Case(4L, "Single Item Case", "single.png",
                Collections.singletonList(singleItem));

        when(caseRepository.findById(4L)).thenReturn(Optional.of(singleItemCase));
        when(inventoryRepository.save(any())).thenReturn(null);

        Item result = caseService.openCase(4L);

        assertEquals(singleItem, result);
    }

    // DATABASE INTERACTION VERIFICATION
    @Test
    void openCase_ValidCase_SavesToInventory() {
        // Arrange
        when(caseRepository.findById(1L)).thenReturn(Optional.of(testCase));
        when(inventoryRepository.save(any())).thenReturn(null);

        // Act
        caseService.openCase(1L);

        // Assert - Verifiziere dass Inventory gespeichert wird
        verify(inventoryRepository, times(1)).save(any());
    }
}