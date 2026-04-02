import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class DataLoader {

    /**
     * Přečte soubor, zjistí maximální hodnoty, vytvoří nový parkovací dům a naplní ho daty
     */
    public static ParkovaciDum nactiData(String cestaKSouboru, Consumer<String> logger) throws IOException {
        List<String[]> platneZaznamy = new ArrayList<>();

        // Výchozí hodnoty (min. 4 patra = indexy 0 až 3, min. 15 míst)
        int maxPodlazi = 3;
        int maxMisto = 15;

        // 1. FÁZE: Přečtení souboru a zjištění potřebných rozměrů
        try (BufferedReader br = new BufferedReader(new FileReader(cestaKSouboru))) {
            String radek;
            int cisloRadku = 0;

            while ((radek = br.readLine()) != null) {
                cisloRadku++;
                radek = radek.trim();

                if (radek.startsWith("//") || radek.isBlank()) continue; // Přeskakování komentářů a prázdných řádků

                String[] casti = radek.split(";");
                if (casti.length != 3) {
                    logger.accept("Řádek " + cisloRadku + " přeskočen: Špatný formát.");
                    continue;
                }

                try {
                    int podlazi = Integer.parseInt(casti[0].trim());
                    int misto = Integer.parseInt(casti[1].trim());

                    // Aktualizace maximálních hodnot
                    if (podlazi > maxPodlazi) maxPodlazi = podlazi;
                    if (misto > maxMisto) maxMisto = misto;

                    platneZaznamy.add(casti);
                } catch (NumberFormatException e) {
                    logger.accept("Řádek " + cisloRadku + " přeskočen: Podlaží a místo musí být čísla.");
                }
            }
        }

        // 2. FÁZE: Vytvoření nového domu na míru
        // maxPodlazi + 1, protože když je nejvyšší podlaží 4 (0, 1, 2, 3, 4), tak je to celkem 5 pater
        ParkovaciDum novyDum = new ParkovaciDum(maxPodlazi + 1, maxMisto);
        int uspesneNacteno = 0;

        // 3. FÁZE: Naplnění daty
        for (String[] zaznam : platneZaznamy) {
            try {
                int podlazi = Integer.parseInt(zaznam[0].trim());
                int misto = Integer.parseInt(zaznam[1].trim());
                String spz = zaznam[2].trim();

                novyDum.obsadMisto(podlazi, misto, spz);
                uspesneNacteno++;
            } catch (IllegalArgumentException e) {
                // Pokud by v souboru byly např. dvě stejná místa, Treap vyhodí chybu
                logger.accept("Záznam přeskočen (" + zaznam[2] + "): " + e.getMessage());
            }
        }

        logger.accept("ÚSPĚCH: Byl vytvořen nový dům a načteno " + uspesneNacteno + " míst.");
        return novyDum; // Vrátíme ten zbrusu nový naplněný dům!
    }
}