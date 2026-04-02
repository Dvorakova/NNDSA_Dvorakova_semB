import java.util.ArrayList;
import java.util.List;

public class ParkovaciDum {

    private List<ParkovaciPodlazi> podlaziList;

    /**
     * Konstruktor parkovacího domu
     */
    public ParkovaciDum(int pocetPodlazi, int kapacitaPodlazi) {
        this.podlaziList = new ArrayList<>();

        // Vytvoříme jednotlivá podlaží (číslujeme od 0 pro přízemí)
        for (int i = 0; i < pocetPodlazi; i++) {
            podlaziList.add(new ParkovaciPodlazi(i, kapacitaPodlazi));
        }
    }


    private ParkovaciPodlazi getPodlazi(int cisloPodlazi) {
        if (cisloPodlazi < 0 || cisloPodlazi >= podlaziList.size()) {
            throw new IllegalArgumentException("Podlaží číslo " + cisloPodlazi + " neexistuje.");
        }
        return podlaziList.get(cisloPodlazi);
    }


    public void obsadMisto(int cisloPodlazi, int cisloMista, String spz) {
        getPodlazi(cisloPodlazi).obsadMisto(cisloMista, spz);
    }

    public void uvolniMisto(int cisloPodlazi, int cisloMista) {
        getPodlazi(cisloPodlazi).uvolniMisto(cisloMista);
    }

    public boolean jeMistoObsazene(int cisloPodlazi, int cisloMista) {
        return getPodlazi(cisloPodlazi).jeMistoObsazene(cisloMista);
    }

    public List<Integer> ziskejVypisObsazenychMist(int cisloPodlazi) {
        return getPodlazi(cisloPodlazi).ziskejVypisObsazenychMist();
    }

    public int najdiNejblizsiVolneMisto(int cisloPodlazi, int pozadovaneCislo) {
        return getPodlazi(cisloPodlazi).najdiNejblizsiVolneMisto(pozadovaneCislo);
    }

    public int getPocetPodlazi() {
        return podlaziList.size();
    }

    public String ziskejSpzMista(int cisloPodlazi, int cisloMista) {
        return getPodlazi(cisloPodlazi).ziskejSpzMista(cisloMista);
    }

    public int getMaxKapacita() {
        if (podlaziList.isEmpty()) return 12;
        return podlaziList.get(0).getKapacita();
    }
}