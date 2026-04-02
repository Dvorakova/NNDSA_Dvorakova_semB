import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class HlavniOkno extends JFrame {

    private JComboBox<String> cbPodlazi;
    private JSpinner spinMisto;
    private JTextField txtSpz;
    private JButton btnObsadit;
    private JButton btnUvolnit;
    private JButton btnVypsat;
    private JButton btnNejblizsi;
    private JButton btnNacistData;
    private JTextArea txtVystup;
    private JPanel pnlVizualizace;

    private ParkovaciDum parkovaciDum;
    private final int KAPACITA_PODLAZI = 15;
    private final int POCET_PODLAZI = 4;

    public HlavniOkno() {
        setTitle("Evidence parkovacího domu (Treap)");
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        parkovaciDum = new ParkovaciDum(POCET_PODLAZI, KAPACITA_PODLAZI);

        vytvorKomponenty();
        pripojListenery();

        log("Systém spuštěn.");
        obnovVizualizaci(); // Vykreslí prázdná místa po spuštění
    }

    private void vytvorKomponenty() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // --- HORNÍ ČÁST: OVLÁDACÍ PRVKY ---
        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 5, 5));

        inputPanel.add(new JLabel("Vyberte podlaží:"));
        String[] podlaziNázvy = {"Podlaží 0 (Přízemí)", "Podlaží 1", "Podlaží 2", "Podlaží 3"};
        cbPodlazi = new JComboBox<>(podlaziNázvy);
        inputPanel.add(cbPodlazi);

        inputPanel.add(new JLabel("Číslo místa (1 - " + KAPACITA_PODLAZI + "):"));
        // JSpinner s limity: výchozí 1, minimum 1, maximum kapacita, krok 1
        spinMisto = new JSpinner(new SpinnerNumberModel(1, 1, KAPACITA_PODLAZI, 1));
        inputPanel.add(spinMisto);

        inputPanel.add(new JLabel("SPZ / Info o vozidle:"));
        txtSpz = new JTextField();
        inputPanel.add(txtSpz);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        btnObsadit = new JButton("Obsadit místo");
        btnUvolnit = new JButton("Uvolnit místo");
        btnVypsat = new JButton("Vypsat podlaží");
        btnNejblizsi = new JButton("Nejbližší volné");
        btnNacistData = new JButton("Načíst data");

        buttonPanel.add(btnObsadit);
        buttonPanel.add(btnUvolnit);
        buttonPanel.add(btnVypsat);
        buttonPanel.add(btnNejblizsi);
        buttonPanel.add(btnNacistData);

        JPanel topBlock = new JPanel(new BorderLayout());
        topBlock.add(inputPanel, BorderLayout.NORTH);
        topBlock.add(buttonPanel, BorderLayout.SOUTH);

        // --- STŘEDNÍ ČÁST: VIZUALIZACE MÍST ---
        pnlVizualizace = new JPanel(new GridLayout(3, 5, 10, 10)); // Mřížka 3x5 pro 15 míst
        pnlVizualizace.setBorder(BorderFactory.createTitledBorder("Mapa aktuálního podlaží"));
        pnlVizualizace.setPreferredSize(new Dimension(800, 300));

        // --- SPODNÍ ČÁST: LOGOVÁNÍ ---
        txtVystup = new JTextArea();
        txtVystup.setEditable(false);
        txtVystup.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scrollPane = new JScrollPane(txtVystup);
        scrollPane.setPreferredSize(new Dimension(800, 150));

        mainPanel.add(topBlock, BorderLayout.NORTH);
        mainPanel.add(pnlVizualizace, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void obnovVizualizaci() {
        pnlVizualizace.removeAll();

        int vybranePodlazi = cbPodlazi.getSelectedIndex();

        for (int i = 1; i <= KAPACITA_PODLAZI; i++) {
            JPanel spotPanel = new JPanel(new BorderLayout());
            spotPanel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));

            JLabel lblCislo = new JLabel("Místo " + i, SwingConstants.CENTER);
            lblCislo.setFont(new Font("Arial", Font.BOLD, 14));
            JLabel lblInfo = new JLabel("", SwingConstants.CENTER);

            // Zjistíme z Treapu, jestli je místo obsazené
            if (parkovaciDum.jeMistoObsazene(vybranePodlazi, i)) {
                spotPanel.setBackground(new Color(255, 102, 102)); // Červená barva
                String spz = parkovaciDum.ziskejSpzMista(vybranePodlazi, i);
                lblInfo.setText("<html><center>OBSAZENO<br>" + spz + "</center></html>");
            } else {
                spotPanel.setBackground(new Color(153, 255, 153)); // Zelená barva
                lblInfo.setText("VOLNÉ");
            }

            spotPanel.add(lblCislo, BorderLayout.NORTH);
            spotPanel.add(lblInfo, BorderLayout.CENTER);
            pnlVizualizace.add(spotPanel);
        }

        // Přinutí okno, aby nově přidané prvky reálně vykreslilo
        pnlVizualizace.revalidate();
        pnlVizualizace.repaint();
    }

    private void pripojListenery() {
        // Když uživatel vybere jiné patro v ComboBoxu, hned překreslíme vizualizaci
        cbPodlazi.addActionListener(e -> obnovVizualizaci());

        btnObsadit.addActionListener(e -> {
            try {
                int podlazi = cbPodlazi.getSelectedIndex();
                int misto = (Integer) spinMisto.getValue();
                String spz = txtSpz.getText().trim();

                if (spz.isEmpty()) throw new IllegalArgumentException("SPZ nesmí být prázdná.");

                parkovaciDum.obsadMisto(podlazi, misto, spz);
                log("ÚSPĚCH: Místo " + misto + " na podlaží " + podlazi + " bylo obsazeno.");
                obnovVizualizaci(); // Aktualizace barev!
            } catch (Exception ex) {
                log("CHYBA: " + ex.getMessage());
            }
        });

        btnUvolnit.addActionListener(e -> {
            try {
                int podlazi = cbPodlazi.getSelectedIndex();
                int misto = (Integer) spinMisto.getValue();

                // 1. Zjistíme, zda je místo vůbec obsazené
                if (!parkovaciDum.jeMistoObsazene(podlazi, misto)) {
                    // Pokud je volné, vypíšeme jen informační hlášku
                    log("INFO: Místo " + misto + " na podlaží " + podlazi + " je již volné (nelze ho uvolnit znovu).");
                    return;
                }

                // 2. uvolnění místa
                parkovaciDum.uvolniMisto(podlazi, misto);
                log("ÚSPĚCH: Místo " + misto + " na podlaží " + podlazi + " bylo uvolněno.");
                obnovVizualizaci(); // Aktualizace barev

            } catch (Exception ex) {
                log("CHYBA: " + ex.getMessage());
            }
        });

        btnVypsat.addActionListener(e -> {
            int podlazi = cbPodlazi.getSelectedIndex();
            List<Integer> obsazena = parkovaciDum.ziskejVypisObsazenychMist(podlazi);
            if (obsazena.isEmpty()) {
                log("INFO: Podlaží " + podlazi + " je zcela prázdné.");
            } else {
                log("OBSAZENÁ MÍSTA (Podlaží " + podlazi + "): " + obsazena.toString());
            }
        });

        btnNejblizsi.addActionListener(e -> {
            try {
                int podlazi = cbPodlazi.getSelectedIndex();
                int misto = (Integer) spinMisto.getValue();

                int nejblizsi = parkovaciDum.najdiNejblizsiVolneMisto(podlazi, misto);
                log("INFO: Nejbližší volné místo k číslu " + misto + " na podlaží " + podlazi + " je místo číslo " + nejblizsi + ".");
            } catch (Exception ex) {
                log("CHYBA: " + ex.getMessage());
            }
        });

        btnNacistData.addActionListener(e -> {
            String desktopPath = System.getProperty("user.home") + "/Desktop";
            JFileChooser fileChooser = new JFileChooser(desktopPath);
            fileChooser.setDialogTitle("Vyberte soubor s daty (Původní dům se smaže!)");

            javax.swing.filechooser.FileNameExtensionFilter filter =
                    new javax.swing.filechooser.FileNameExtensionFilter("Textové soubory (*.txt, *.csv)", "txt", "csv");
            fileChooser.setFileFilter(filter);

            if (fileChooser.showOpenDialog(HlavniOkno.this) == JFileChooser.APPROVE_OPTION) {
                try {
                    parkovaciDum = DataLoader.nactiData(fileChooser.getSelectedFile().getAbsolutePath(), this::log);

                    aktualizujOvladaciPrvkyGui();
                } catch (Exception ex) {
                    log("CHYBA: " + ex.getMessage());
                }
            }
        });
    }

    private void aktualizujOvladaciPrvkyGui() {
        int pocetPodlazi = parkovaciDum.getPocetPodlazi();
        int maxKapacita = parkovaciDum.getMaxKapacita();

        // Doplnění chybějících pater do ComboBoxu
        while (cbPodlazi.getItemCount() < pocetPodlazi) {
            int i = cbPodlazi.getItemCount();
            cbPodlazi.addItem("Podlaží " + i + (i == 0 ? " (Přízemí)" : ""));
        }

        // Zvýšení limitu pro šipečky (Spinner)
        SpinnerNumberModel model = (SpinnerNumberModel) spinMisto.getModel();
        model.setMaximum(maxKapacita);

        obnovVizualizaci();
    }

    private void log(String zprava) {
        txtVystup.append(zprava + "\n");
        txtVystup.setCaretPosition(txtVystup.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new HlavniOkno().setVisible(true));
    }
}