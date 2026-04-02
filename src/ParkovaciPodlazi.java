import java.util.ArrayList;
import java.util.List;

public class ParkovaciPodlazi {

    private int cisloPodlazi;
    private int kapacita;
    // Treap pro evidenci obsazených míst. Klíč K = Integer (číslo místa), Hodnota V = String (SPZ/info)
    private Treap<Integer, String> obsazenaMista;

    public ParkovaciPodlazi(int cisloPodlazi, int kapacita) {
        this.cisloPodlazi = cisloPodlazi;
        this.kapacita = kapacita;
        this.obsazenaMista = new Treap<>();
    }

    public int getCisloPodlazi() {
        return cisloPodlazi;
    }

    public int getKapacita() {
        return kapacita;
    }

    /**
     * 1. Obsazení konkrétního parkovacího místa ve zvoleném podlaží.
     */
    public void obsadMisto(int cisloMista, String spz) {
        zkontrolujPlatnostMista(cisloMista);
        // Treap sám vyhodí výjimku, pokud už je místo obsazené
        obsazenaMista.insert(cisloMista, spz);
    }

    /**
     * 2. Uvolnění dříve obsazeného místa.
     */
    public void uvolniMisto(int cisloMista) {
        zkontrolujPlatnostMista(cisloMista);
        obsazenaMista.delete(cisloMista);
    }

    /**
     * 3. Ověření, zda je konkrétní místo obsazené.
     */
    public boolean jeMistoObsazene(int cisloMista) {
        zkontrolujPlatnostMista(cisloMista);
        return obsazenaMista.find(cisloMista) != null;
    }

    /**
     * 4. Výpis všech obsazených míst ve vzestupném pořadí podle čísla místa.
     */
    public List<Integer> ziskejVypisObsazenychMist() {
        return obsazenaMista.inOrderKeys();
    }

    /**
     * 5. Nalezení nejbližšího volného místa k požadovanému číslu.
     */
    public int najdiNejblizsiVolneMisto(int pozadovaneCislo) {
        zkontrolujPlatnostMista(pozadovaneCislo);

        // Pokud požadované stání není obsazené, vracíme ho přímo
        if (!jeMistoObsazene(pozadovaneCislo)) {
            return pozadovaneCislo;
        }

        // Je-li obsazené, hledáme souvislý blok obsazených míst 
        // pomocí operací předchůdce a následníka nad Treapem.
        int levyKandidat = pozadovaneCislo;
        int pravyKandidat = pozadovaneCislo;

        // Rozšiřujeme blok doleva pomocí předchůdce
        Integer predchudce = obsazenaMista.getPredecessor(levyKandidat);
        while (predchudce != null && predchudce == levyKandidat - 1 && levyKandidat > 1) {
            levyKandidat = predchudce;
            predchudce = obsazenaMista.getPredecessor(levyKandidat);
        }
        levyKandidat--; // První volné místo vlevo od bloku

        // Rozšiřujeme blok doprava pomocí následníka
        Integer naslednik = obsazenaMista.getSuccessor(pravyKandidat);
        while (naslednik != null && naslednik == pravyKandidat + 1 && pravyKandidat < kapacita) {
            pravyKandidat = naslednik;
            naslednik = obsazenaMista.getSuccessor(pravyKandidat);
        }
        pravyKandidat++; // První volné místo vpravo od bloku

        // Nyní porovnáme vzdálenost kandidátů a ohlídáme okraje podlaží
        boolean levyValidni = levyKandidat >= 1 && !jeMistoObsazene(levyKandidat);
        boolean pravyValidni = pravyKandidat <= kapacita && !jeMistoObsazene(pravyKandidat);

        if (levyValidni && pravyValidni) {
            int vzdalenostLevo = Math.abs(pozadovaneCislo - levyKandidat);
            int vzdalenostPravo = Math.abs(pozadovaneCislo - pravyKandidat);
            return (vzdalenostLevo <= vzdalenostPravo) ? levyKandidat : pravyKandidat;
        } else if (levyValidni) {
            return levyKandidat;
        } else if (pravyValidni) {
            return pravyKandidat;
        } else {
            throw new IllegalStateException("Podlaží je zcela plné, žádné volné místo neexistuje.");
        }
    }

    // Pomocná metoda pro validaci
    private void zkontrolujPlatnostMista(int cisloMista) {
        if (cisloMista < 1 || cisloMista > kapacita) {
            throw new IllegalArgumentException("Číslo místa " + cisloMista + " je mimo kapacitu podlaží (1 - " + kapacita + ").");
        }
    }

    public String ziskejSpzMista(int cisloMista) {
        zkontrolujPlatnostMista(cisloMista);
        return obsazenaMista.find(cisloMista);
    }
}