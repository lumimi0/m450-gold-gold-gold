package com.bbzbl.M347.config;

import com.bbzbl.M347.model.Item;
import com.bbzbl.M347.model.Case;
import com.bbzbl.M347.model.Rarity;
import com.bbzbl.M347.repository.ItemRepository;
import com.bbzbl.M347.repository.CaseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Component
public class DataLoader implements CommandLineRunner {

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private CaseRepository caseRepository;

    @Override
    public void run(String... args) throws Exception {
        // Prüfe ob bereits Daten vorhanden sind
        if (itemRepository.count() > 0) {
            System.out.println("Daten bereits vorhanden, überspringe Initialisierung");
            return;
        }

        System.out.println("Initialisiere Datenbank mit Testdaten...");

        // Items erstellen
        List<Item> items = createItems();
        itemRepository.saveAll(items);

        // Cases erstellen
        List<Case> cases = createCases(items);
        caseRepository.saveAll(cases);

        System.out.println("Datenbank erfolgreich initialisiert!");
    }

    private List<Item> createItems() {
        return Arrays.asList(
                new Item("AK-47 | Redline", Rarity.SELTEN, new BigDecimal("45.50"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpot7HxfDhjxszJemkV09-5lpKKqPrxN7LEmyUJ6Ccmizuir47zpPmkrh"),

                new Item("AWP | Dragon Lore", Rarity.LEGENDÄR, new BigDecimal("3250.00"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpot621FAR17PLfYQJD_9W7m5SKhfDLPr7Vn35cpp"),

                new Item("M4A4 | Howl", Rarity.LEGENDÄR, new BigDecimal("1850.00"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpou-6kejhz2v_Nfz5H_uO1gb-Gw_alIITZkGRD4c"),

                new Item("Karambit | Fade", Rarity.LEGENDÄR, new BigDecimal("950.00"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpovbSsLQJf2PLacDBA5ciJlZG0kfbwNoTdl3lU"),

                new Item("Glock-18 | Water Elemental", Rarity.EPISCH, new BigDecimal("12.75"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgposbaqKAxf0Ob3djFN79eJmIGZnPLLD7"),

                new Item("P250 | Asiimov", Rarity.EPISCH, new BigDecimal("25.80"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpopujwezhh3szcdD4T09-kjZOFkuXLP7"),

                new Item("USP-S | Kill Confirmed", Rarity.SELTEN, new BigDecimal("85.60"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpoo6m1FBRp3_bGcjhQ09-jq4yCkP_gfe"),

                new Item("MAC-10 | Neon Rider", Rarity.GEWÖHNLICH, new BigDecimal("3.25"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpou7umeldf2-r3fi5L7c6ykb-GluL1IL"),

                new Item("Five-SeveN | Case Hardened", Rarity.GEWÖHNLICH, new BigDecimal("4.80"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgposLOzLhRlxfbGTjxD_tOJmImMn-O6Nb"),

                new Item("Tec-9 | Isaac", Rarity.GEWÖHNLICH, new BigDecimal("2.15"),
                        "https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXH5ApeO4YmlhxYQknCRvCo04DEVlxkKgpoor-mcjhjxszcdD4T08-3moS0mvLwOq7c")
        );
    }

    private List<Case> createCases(List<Item> items) {
        Case chromaCase = new Case();
        chromaCase.setName("Chroma Case");
        chromaCase.setImageUrl("https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXA5ApeO4YmlhxYQknCRvCo04DEVlxkKgpot7HxfDhjxszJemkV090_hIWZlfL7PYTZkWdE");
        chromaCase.setPossibleItems(items);

        Case spectrumCase = new Case();
        spectrumCase.setName("Spectrum Case");
        spectrumCase.setImageUrl("https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXA5ApeO4YmlhxYQknCRvCo04DEVlxkKgpo2-ufFAR17PLJTitD_tiJgYyCk");
        spectrumCase.setPossibleItems(items);

        Case hydraCase = new Case();
        hydraCase.setName("Operation Hydra Case");
        hydraCase.setImageUrl("https://steamcommunity-a.akamaihd.net/economy/image/-9a81dlWLwJ2UUGcVs_nsVtzdOEdtWwKGZZLQHTxDZ7I56KU0Zwwo4NUX4oFJZEHLbXA5ApeO4YmlhxYQknCRvCo04DEVlxkKgpo2-ufFAR17PLJTitD_t");
        hydraCase.setPossibleItems(items);

        return Arrays.asList(chromaCase, spectrumCase, hydraCase);
    }
}