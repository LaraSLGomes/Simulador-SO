import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

/*
 * Simulador de Substituicao de Paginas
 * Disciplina: Sistemas Operacionais
 *
 * Algoritmos implementados:
 *   1 - FIFO    (First In First Out)
 *   2 - LRU     (Least Recently Used)
 *   3 - Relogio (Clock / Segunda Chance)
 *   4 - Otimo   (Oracle / Belady)
 *
 * Justificativa da escolha:
 *   FIFO   -> algoritmo base, mais simples de entender e implementar.
 *   LRU    -> melhoria pratica do FIFO; usa historico de acessos recentes.
 *   Relogio-> aproximacao eficiente do LRU com menor overhead.
 *   Otimo  -> limite teorico inferior; serve como referencia de comparacao.
 *   Juntos cobrem do extremo mais simples ao ideal teorico, permitindo
 *   uma comparacao didatica completa.
 */
public class Simulador {

    public static void main(String[] args) {
        int[] seq    = {1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5};
        int   frames = 3;

        System.out.println("=== Simulador de Substituicao de Paginas ===");
        System.out.println("Sequencia : " + Arrays.toString(seq));
        System.out.println("Frames    : " + frames);
        System.out.println();
        System.out.println("Metodo 1 (FIFO)    - " + fifo(seq, frames)    + " faltas de pagina");
        System.out.println("Metodo 2 (LRU)     - " + lru(seq, frames)     + " faltas de pagina");
        System.out.println("Metodo 3 (Relogio) - " + relogio(seq, frames) + " faltas de pagina");
        System.out.println("Metodo 4 (Otimo)   - " + otimo(seq, frames)   + " faltas de pagina");

        SwingUtilities.invokeLater(() -> new Janela().setVisible(true));
    }

    static int fifo(int[] seq, int frames) {
        Queue<Integer> fila    = new LinkedList<>();
        Set<Integer>   memoria = new HashSet<>();
        int faltas = 0;

        for (int p : seq) {
            if (!memoria.contains(p)) {
                faltas++;
                if (fila.size() == frames)
                    memoria.remove(fila.poll());
                fila.add(p);
                memoria.add(p);
            }
        }
        return faltas;
    }

    static int lru(int[] seq, int frames) {
        LinkedHashSet<Integer> memoria = new LinkedHashSet<>();
        int faltas = 0;

        for (int p : seq) {
            if (memoria.contains(p)) {
                memoria.remove(p);
            } else {
                faltas++;
                if (memoria.size() == frames)
                    memoria.remove(memoria.iterator().next());
            }
            memoria.add(p);
        }
        return faltas;
    }

    static int relogio(int[] seq, int frames) {
        int[] mem = new int[frames];
        int[] bit = new int[frames];   
        Arrays.fill(mem, -1);
        int ptr    = 0;
        int faltas = 0;

        for (int p : seq) {
            boolean achou = false;
            for (int i = 0; i < frames; i++) {
                if (mem[i] == p) {
                    bit[i] = 1;   
                    achou  = true;
                    break;
                }
            }

            if (!achou) {
                faltas++;

                int maxVoltas = frames * 2; 
                int voltas    = 0;

                while (voltas < maxVoltas) {
                    if (mem[ptr] == -1) {
                        break;
                    }
                    if (bit[ptr] == 0) {
                        break;
                    }
                    bit[ptr] = 0;
                    ptr = (ptr + 1) % frames;
                    voltas++;
                }

                mem[ptr] = p;
                bit[ptr] = 1;
                ptr = (ptr + 1) % frames;
            }
        }
        return faltas;
    }

    static int otimo(int[] seq, int frames) {
        ArrayList<Integer> memoria = new ArrayList<>();
        int faltas = 0;

        for (int i = 0; i < seq.length; i++) {
            if (!memoria.contains(seq[i])) {
                faltas++;
                if (memoria.size() == frames) {
                    int vitima = 0, longe = -1;
                    for (int j = 0; j < memoria.size(); j++) {
                        int prox = Integer.MAX_VALUE;
                        for (int k = i + 1; k < seq.length; k++) {
                            if (seq[k] == memoria.get(j)) { prox = k; break; }
                        }
                        if (prox > longe) { longe = prox; vitima = j; }
                    }
                    memoria.remove(vitima);
                }
                memoria.add(seq[i]);
            }
        }
        return faltas;
    }
}

class Janela extends JFrame {

    private static final Color AZUL    = new Color(52, 73, 235);
    private static final Color VERDE   = new Color(39, 174, 96);
    private static final Color LARANJA = new Color(230, 126, 34);
    private static final Color ROXO    = new Color(142, 68, 173);
    private static final Color FUNDO   = new Color(245, 246, 250);

    // nomes com acento (usados tanto no console quanto na interface)
    private static final String[] NOMES = {"FIFO", "LRU", "Rel\u00F3gio", "\u00D3timo"};
    // nomes sem acento para o console (ASCII puro)
    private static final String[] NOMES_CONSOLE = {"FIFO", "LRU", "Relogio", "Otimo"};
    private static final Color[]  CORES = {AZUL, VERDE, LARANJA, ROXO};

    private JTextField campoSeq;
    private JSpinner   campoFrames;
    private JLabel[]   lblFaltas = new JLabel[4];
    private Grafico    grafico;

    Janela() {
        setTitle("Simulador de Substitui\u00E7\u00E3o de P\u00E1ginas");
        setSize(920, 680);
        setMinimumSize(new Dimension(800, 560));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        construir();
        setLocationRelativeTo(null);
    }

    void construir() {
        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(FUNDO);
        raiz.add(cabecalho(), BorderLayout.NORTH);
        raiz.add(conteudo(),  BorderLayout.CENTER);
        setContentPane(raiz);
    }

    JPanel cabecalho() {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setBackground(AZUL);
        p.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel t1 = new JLabel("Simulador de Substitui\u00E7\u00E3o de P\u00E1ginas");
        t1.setFont(new Font("Arial", Font.BOLD, 20));
        t1.setForeground(Color.WHITE);

        JLabel t2 = new JLabel("FIFO  \u00B7  LRU  \u00B7  Rel\u00F3gio  \u00B7  \u00D3timo");
        t2.setFont(new Font("Arial", Font.PLAIN, 13));
        t2.setForeground(new Color(190, 210, 255));

        p.add(t1);
        p.add(t2);
        return p;
    }

    JPanel conteudo() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(FUNDO);
        p.setBorder(new EmptyBorder(20, 22, 20, 22));

        p.add(painelEntrada(), BorderLayout.NORTH);

        JPanel meio = new JPanel(new BorderLayout(0, 16));
        meio.setOpaque(false);
        meio.add(painelResultados(), BorderLayout.NORTH);
        meio.add(painelGrafico(),    BorderLayout.CENTER);

        p.add(meio, BorderLayout.CENTER);
        return p;
    }

    JPanel painelEntrada() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new CompoundBorder(
            new LineBorder(new Color(218, 222, 235), 1, true),
            new EmptyBorder(2, 6, 2, 6)
        ));

        p.add(label("Sequ\u00EAncia de P\u00E1ginas:"));

        campoSeq = new JTextField("1 2 3 4 1 2 5 1 2 3 4 5", 28);
        campoSeq.setFont(new Font("Arial", Font.PLAIN, 13));
        campoSeq.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 207, 225), 1, true),
            new EmptyBorder(5, 8, 5, 8)
        ));
        p.add(campoSeq);

        p.add(Box.createHorizontalStrut(6));
        p.add(label("N\u00BA de Frames:"));

        campoFrames = new JSpinner(new SpinnerNumberModel(3, 1, 20, 1));
        campoFrames.setFont(new Font("Arial", Font.PLAIN, 13));
        campoFrames.setPreferredSize(new Dimension(62, 32));
        p.add(campoFrames);

        p.add(Box.createHorizontalStrut(10));
        p.add(botaoSimular());
        return p;
    }

    JButton botaoSimular() {
        JButton btn = new JButton("  Simular  ");
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(AZUL);
        btn.setForeground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 20, 8, 20));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(AZUL.darker()); }
            public void mouseExited (MouseEvent e) { btn.setBackground(AZUL); }
        });
        btn.addActionListener(e -> simular());
        return btn;
    }

    JPanel painelResultados() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);

        JLabel tit = label("Resultados por Algoritmo");
        tit.setFont(new Font("Arial", Font.BOLD, 14));
        p.add(tit, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 0));
        cards.setOpaque(false);
        cards.setPreferredSize(new Dimension(0, 150));

        for (int i = 0; i < 4; i++) {
            lblFaltas[i] = new JLabel("-");
            cards.add(card(i));
        }
        p.add(cards, BorderLayout.CENTER);
        return p;
    }

    JPanel card(int idx) {
        Color cor = CORES[idx];

        JPanel faixa = new JPanel();
        faixa.setBackground(cor);
        faixa.setPreferredSize(new Dimension(0, 6));

        JLabel nome = new JLabel(NOMES[idx]);
        nome.setFont(new Font("Arial", Font.BOLD, 15));
        nome.setForeground(cor);

        lblFaltas[idx].setFont(new Font("Arial", Font.BOLD, 42));
        lblFaltas[idx].setForeground(new Color(30, 38, 60));
        lblFaltas[idx].setHorizontalAlignment(SwingConstants.CENTER);

        JLabel unidade = new JLabel("faltas de p\u00E1gina");
        unidade.setFont(new Font("Arial", Font.PLAIN, 11));
        unidade.setForeground(new Color(120, 130, 155));
        unidade.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel valores = new JPanel(new GridLayout(2, 1, 0, 4));
        valores.setOpaque(false);
        valores.add(lblFaltas[idx]);
        valores.add(unidade);

        JPanel inner = new JPanel(new BorderLayout(0, 10));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(10, 12, 12, 12));
        inner.add(nome, BorderLayout.NORTH);
        inner.add(valores, BorderLayout.CENTER);

        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(new Color(218, 222, 235), 1, true));
        c.add(faixa, BorderLayout.NORTH);
        c.add(inner, BorderLayout.CENTER);
        return c;
    }

    JPanel painelGrafico() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);

        JLabel tit = label("Comparativo de Faltas de P\u00E1gina");
        tit.setFont(new Font("Arial", Font.BOLD, 14));
        p.add(tit, BorderLayout.NORTH);

        grafico = new Grafico(NOMES, CORES);
        grafico.setBorder(new LineBorder(new Color(218, 222, 235)));
        p.add(grafico, BorderLayout.CENTER);
        return p;
    }

    void simular() {
        String texto = campoSeq.getText().trim();
        if (texto.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Digite a sequ\u00EAncia de p\u00E1ginas.");
            return;
        }

        int[] paginas;
        try {
            String[] partes = texto.split("[\\s,;]+");
            paginas = new int[partes.length];
            for (int i = 0; i < partes.length; i++)
                paginas[i] = Integer.parseInt(partes[i].trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sequ\u00EAncia inv\u00E1lida! Use s\u00F3 n\u00FAmeros.");
            return;
        }

        int frames = (int) campoFrames.getValue();

        int[] res = {
            Simulador.fifo(paginas, frames),
            Simulador.lru(paginas, frames),
            Simulador.relogio(paginas, frames),
            Simulador.otimo(paginas, frames)
        };

        for (int i = 0; i < 4; i++)
            lblFaltas[i].setText(String.valueOf(res[i]));

        grafico.atualizar(res);

        System.out.println("\nResultado (frames=" + frames + "):");
        for (int i = 0; i < 4; i++)
            System.out.println("  Metodo " + (i + 1) + " (" + NOMES_CONSOLE[i] + ") - " + res[i] + " faltas de pagina");
    }

    JLabel label(String txt) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Arial", Font.BOLD, 13));
        return l;
    }
}

class Grafico extends JPanel {

    private final String[] nomes;
    private final Color[]  cores;
    private int[] dados;

    Grafico(String[] nomes, Color[] cores) {
        this.nomes = nomes;
        this.cores = cores;
        setBackground(Color.WHITE);
    }

    void atualizar(int[] dados) {
        this.dados = dados;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();

        if (dados == null) {
            g2.setColor(new Color(160, 170, 190));
            g2.setFont(new Font("Arial", Font.ITALIC, 13));
            String msg = "Execute a simula\u00E7\u00E3o para ver o gr\u00E1fico";
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(msg, (w - fm.stringWidth(msg)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int pL = 55, pR = 20, pT = 22, pB = 50;
        int cW = w - pL - pR, cH = h - pT - pB;

        int max = 1;
        for (int d : dados) if (d > max) max = d;

        for (int i = 0; i <= 5; i++) {
            int y = pT + cH - i * cH / 5;
            g2.setColor(new Color(230, 235, 245));
            g2.drawLine(pL, y, pL + cW, y);
            g2.setColor(new Color(100, 115, 140));
            g2.setFont(new Font("Arial", Font.PLAIN, 10));
            String s  = String.valueOf((int) Math.round((double) i * max / 5));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, pL - fm.stringWidth(s) - 5, y + 4);
        }

        g2.setColor(new Color(180, 190, 210));
        g2.drawLine(pL, pT,      pL,      pT + cH);
        g2.drawLine(pL, pT + cH, pL + cW, pT + cH);

        int gW = cW / dados.length;
        int bW = (int) (gW * 0.55);

        for (int i = 0; i < dados.length; i++) {
            int bH = dados[i] == 0 ? 0 : Math.max(4, (int) ((double) dados[i] / max * cH));
            int x  = pL + i * gW + (gW - bW) / 2;
            int y  = pT + cH - bH;

            g2.setPaint(new GradientPaint(x, y, cores[i].brighter(), x, y + bH, cores[i].darker()));
            g2.fill(new RoundRectangle2D.Float(x, y, bW, bH, 8, 8));

            FontMetrics fm = g2.getFontMetrics(new Font("Arial", Font.BOLD, 12));
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.setColor(new Color(30, 40, 60));
            String val = String.valueOf(dados[i]);
            g2.drawString(val, x + (bW - fm.stringWidth(val)) / 2, y - 5);

            g2.setColor(new Color(60, 70, 100));
            g2.drawString(nomes[i], x + (bW - fm.stringWidth(nomes[i])) / 2, pT + cH + 18);
        }

        g2.dispose();
    }
}