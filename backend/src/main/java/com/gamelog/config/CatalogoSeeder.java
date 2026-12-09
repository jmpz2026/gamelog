package com.gamelog.config;

import com.gamelog.model.JuegoCatalogo;
import com.gamelog.repository.CatalogoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * Carga el catálogo predefinido (spec 002, HU-09 CA4) si la tabla está vacía.
 * Las portadas se enlazan desde la CDN de Steam; no se copian al repositorio.
 */
@Component
public class CatalogoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CatalogoSeeder.class);
    private static final String PORTADA = "https://cdn.cloudflare.steamstatic.com/steam/apps/%d/library_600x900.jpg";

    // titulo | plataformas | genero | año | appid de Steam
    private static final String CATALOGO = """
            Hollow Knight|PC / Switch / PS4|Metroidvania|2017|367520
            Hollow Knight: Silksong|PC / Switch / PS5|Metroidvania|2025|1030300
            Ori and the Will of the Wisps|PC / Xbox / Switch|Metroidvania|2020|1057090
            Celeste|PC / Switch / PS4|Plataformas|2018|504230
            Cuphead|PC / Xbox / Switch / PS4|Plataformas|2017|268910
            Hades|PC / Switch / PS5|Roguelike|2020|1145360
            Dead Cells|PC / Switch / PS4|Roguelike|2018|588650
            Vampire Survivors|PC / Xbox / Switch|Roguelike|2022|1794680
            Slay the Spire|PC / Switch / PS4|Roguelike|2019|646570
            Stardew Valley|PC / Switch / PS4|Simulación|2016|413150
            Elden Ring|PC / PS5 / Xbox|RPG|2022|1245620
            The Witcher 3: Wild Hunt|PC / PS5 / Xbox / Switch|RPG|2015|292030
            Cyberpunk 2077|PC / PS5 / Xbox|RPG|2020|1091500
            Baldur's Gate 3|PC / PS5 / Xbox|RPG|2023|1086940
            Disco Elysium|PC / PS5 / Switch|RPG|2019|632470
            Undertale|PC / Switch / PS4|RPG|2015|391540
            Persona 5 Royal|PC / PS5 / Switch|RPG|2022|1687950
            Red Dead Redemption 2|PC / PS4 / Xbox|Acción|2018|1174180
            Sekiro: Shadows Die Twice|PC / PS4 / Xbox|Acción|2019|814380
            God of War|PC / PS4|Acción|2018|1593500
            Monster Hunter: World|PC / PS4 / Xbox|Acción|2018|582010
            DOOM Eternal|PC / PS5 / Xbox|Shooter|2020|782330
            Half-Life 2|PC|Shooter|2004|220
            Portal 2|PC / PS3 / Xbox 360|Puzzle|2011|620
            Inside|PC / Switch / PS4|Puzzle|2016|304430
            Outer Wilds|PC / PS5 / Switch|Aventura|2019|753640
            It Takes Two|PC / PS5 / Switch|Aventura|2021|1426210
            Terraria|PC / Switch / PS4|Sandbox|2011|105600
            Subnautica|PC / PS5 / Switch|Supervivencia|2018|264710
            Resident Evil 4|PC / PS5 / Xbox|Terror|2023|2050650
            Civilization VI|PC / Switch / PS4|Estrategia|2016|289070
            Rocket League|PC / PS5 / Switch|Deportes|2015|252950
            """;

    private final CatalogoRepository catalogo;

    public CatalogoSeeder(CatalogoRepository catalogo) {
        this.catalogo = catalogo;
    }

    @Override
    public void run(String... args) {
        if (catalogo.count() > 0) return;
        List<JuegoCatalogo> juegos = juegosPredefinidos();
        catalogo.saveAll(juegos);
        log.info("Catálogo cargado: {} juegos", juegos.size());
    }

    public static List<JuegoCatalogo> juegosPredefinidos() {
        return Arrays.stream(CATALOGO.strip().split("\n"))
                .map(linea -> linea.split("\\|"))
                .map(c -> new JuegoCatalogo(c[0], c[1], c[2], Integer.parseInt(c[3]),
                        PORTADA.formatted(Long.parseLong(c[4]))))
                .toList();
    }
}
