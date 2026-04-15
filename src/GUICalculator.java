import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

/**
 * GUICalculator – main JFrame class.
 *
 * Layout:
 *   Row 0  – %   CE   C   ⌫
 *   Row 1  – 1/x  x²  ²√x  ÷
 *   Row 2  – 7   8   9   ×
 *   Row 3  – 4   5   6   −
 *   Row 4  – 1   2   3   +
 *   Row 5  – +/−  0   .   =
 */
public class GUICalculator extends JFrame {

    // ── Engine ────────────────────────────────────────────────────────────────
    private final CalculatorEngine engine = new CalculatorEngine();

    // ── State ─────────────────────────────────────────────────────────────────
    private double  operand1        = 0;
    private String  pendingOperator = "";
    private boolean newEntry        = true;   // next digit starts a fresh number
    private boolean justEvaluated   = false;  // "=" was the last action

    // ── Display ───────────────────────────────────────────────────────────────
    private final JLabel lblDisplay;

    // ── Colours (match dark screenshot) ──────────────────────────────────────
    private static final Color BG_WINDOW   = new Color(0x1F, 0x1F, 0x1F);
    private static final Color BG_DISPLAY  = new Color(0x1F, 0x1F, 0x1F);
    private static final Color BG_FUNC     = new Color(0x33, 0x33, 0x33);
    private static final Color BG_NUMBER   = new Color(0x3C, 0x3C, 0x3C);
    private static final Color BG_OPERATOR = new Color(0x33, 0x33, 0x33);
    private static final Color BG_EQUALS   = new Color(0x8B, 0xD4, 0xD1); // teal
    private static final Color FG_NORMAL   = Color.WHITE;
    private static final Color FG_EQUALS   = new Color(0x1F, 0x1F, 0x1F);
    private static final Color HOVER_TINT  = new Color(255, 255, 255, 25);

    // ── Fonts ─────────────────────────────────────────────────────────────────
    private static final Font FONT_DISPLAY = new Font("Segoe UI", Font.PLAIN, 40);
    private static final Font FONT_BTN     = new Font("Segoe UI", Font.PLAIN, 16);

    // ─────────────────────────────────────────────────────────────────────────
    public GUICalculator() {
        super("Calculator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(BG_WINDOW);

        // ── Display label ─────────────────────────────────────────────────────
        lblDisplay = new JLabel("0", SwingConstants.RIGHT);
        lblDisplay.setFont(FONT_DISPLAY);
        lblDisplay.setForeground(FG_NORMAL);
        lblDisplay.setBackground(BG_DISPLAY);
        lblDisplay.setOpaque(true);
        lblDisplay.setBorder(new EmptyBorder(10, 10, 10, 10));

        // ── Button grid ───────────────────────────────────────────────────────
        JPanel pnlButtons = new JPanel(new GridLayout(6, 4, 1, 1));
        pnlButtons.setBackground(BG_WINDOW);

        // Rows 0-5 (6 rows × 4 cols = 24 buttons)
        String[][] grid = {
                {"%",    "CE",   "C",    "\u232B"},     // ⌫
                {"1/x",  "x\u00B2", "\u00B2\u221Ax", "\u00F7"},  // 1/x  x²  ²√x  ÷
                {"7",    "8",    "9",    "\u00D7"},     // ×
                {"4",    "5",    "6",    "\u2212"},     // −
                {"1",    "2",    "3",    "+"},
                {"+/\u2212", "0", ".",  "="},
        };

        for (String[] row : grid) {
            for (String lbl : row) {
                Color bg = BG_FUNC;
                Color fg = FG_NORMAL;
                Font  f  = FONT_BTN;

                if (lbl.matches("[0-9]") || lbl.equals(".")) {
                    bg = BG_NUMBER;
                } else if (lbl.equals("=")) {
                    bg = BG_EQUALS;
                    fg = FG_EQUALS;
                } else if (lbl.equals("+") || lbl.equals("\u2212") ||
                        lbl.equals("\u00D7") || lbl.equals("\u00F7")) {
                    bg = BG_OPERATOR;
                }

                pnlButtons.add(makeButton(lbl, bg, fg, f));
            }
        }

        // ── Assemble ──────────────────────────────────────────────────────────
        JPanel pnlMain = new JPanel(new BorderLayout(0, 0));
        pnlMain.setBackground(BG_WINDOW);
        pnlMain.add(lblDisplay,  BorderLayout.NORTH);
        pnlMain.add(pnlButtons,  BorderLayout.CENTER);

        setContentPane(pnlMain);
        setSize(320, 450);
        setLocationRelativeTo(null);
    }

    // ── Button factory ────────────────────────────────────────────────────────
    private JButton makeButton(String label, Color bg, Color fg, Font font) {
        JButton btn = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                if (getModel().isRollover()) {
                    g2.setColor(HOVER_TINT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 6, 6);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };

        if (label.equals("\u232B")) {
            btn.setText("");                          // remove the Unicode char
            btn.setIcon(new BackspaceIcon(22, 16));   // show icon instead
            btn.setHorizontalAlignment(SwingConstants.CENTER);
            btn.setVerticalAlignment(SwingConstants.CENTER);
        }

        btn.setFont(font);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);   // we paint ourselves
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> handleButton(label));
        return btn;
    }

    // ── Central button handler ────────────────────────────────────────────────
    private void handleButton(String cmd) {
        switch (cmd) {
            // ── Digits ───────────────────────────────────────────────────────
            case "0": case "1": case "2": case "3": case "4":
            case "5": case "6": case "7": case "8": case "9":
                appendDigit(cmd);
                break;

            case ".":
                appendDecimal();
                break;

            // ── Clear ─────────────────────────────────────────────────────────
            case "C":
                clearAll();
                break;

            case "CE":
                clearEntry();
                break;

            case "\u232B":          // ⌫  backspace
                backspace();
                break;

            // ── Binary operators ──────────────────────────────────────────────
            case "+":
            case "\u2212":          // −
            case "\u00D7":          // ×
            case "\u00F7":          // ÷
                setBinaryOperator(cmd);
                break;

            // ── Equals ────────────────────────────────────────────────────────
            case "=":
                evaluate();
                break;

            // ── Unary operators ───────────────────────────────────────────────
            case "%":
                applyUnary("percent");
                break;

            case "1/x":
                applyUnary("reciprocal");
                break;

            case "x\u00B2":         // x²
                applyUnary("square");
                break;

            case "\u00B2\u221Ax":   // ²√x
                applyUnary("sqrt");
                break;

            case "+/\u2212":        // +/−
                applyUnary("negate");
                break;
        }
    }

    // ── Input helpers ─────────────────────────────────────────────────────────

    private void appendDigit(String digit) {
        if (newEntry || justEvaluated) {
            setDisplay(digit.equals("0") ? "0" : digit);
            newEntry = false;
            justEvaluated = false;
        } else {
            String cur = lblDisplay.getText();
            if (cur.equals("0")) {
                setDisplay(digit);
            } else {
                // Limit display length
                if (cur.replace("-", "").replace(".", "").length() < 15) {
                    setDisplay(cur + digit);
                }
            }
        }
    }

    private void appendDecimal() {
        if (newEntry || justEvaluated) {
            setDisplay("0.");
            newEntry = false;
            justEvaluated = false;
        } else {
            String cur = lblDisplay.getText();
            if (!cur.contains(".")) {
                setDisplay(cur + ".");
            }
        }
    }

    private void clearAll() {
        operand1 = 0;
        pendingOperator = "";
        newEntry = true;
        justEvaluated = false;
        setDisplay("0");
    }

    private void clearEntry() {
        setDisplay("0");
        newEntry = true;
    }

    private void backspace() {
        if (newEntry) return;
        String cur = lblDisplay.getText();
        if (cur.length() <= 1 || (cur.startsWith("-") && cur.length() <= 2)) {
            setDisplay("0");
            newEntry = true;
        } else {
            setDisplay(cur.substring(0, cur.length() - 1));
        }
    }

    private void setBinaryOperator(String op) {
        if (!pendingOperator.isEmpty() && !newEntry) {
            // Chain: evaluate pending before storing new operator
            evaluatePending();
        } else {
            operand1 = currentValue();
        }
        pendingOperator = op;
        newEntry = true;
        justEvaluated = false;
    }

    private void evaluate() {
        if (pendingOperator.isEmpty()) return;
        evaluatePending();
        pendingOperator = "";
        justEvaluated = true;
        newEntry = true;
    }

    private void evaluatePending() {
        double b = currentValue();
        try {
            double result = switch (pendingOperator) {
                case "+"        -> engine.add(operand1, b);
                case "\u2212"   -> engine.subtract(operand1, b);
                case "\u00D7"   -> engine.multiply(operand1, b);
                case "\u00F7"   -> engine.divide(operand1, b);
                default         -> b;
            };
            operand1 = result;
            setDisplay(engine.formatResult(result));
        } catch (ArithmeticException ex) {
            setDisplay(ex.getMessage());
            operand1 = 0;
            pendingOperator = "";
            newEntry = true;
        }
    }

    private void applyUnary(String op) {
        double val = currentValue();
        try {
            double result = switch (op) {
                case "percent"    -> engine.percent(val);
                case "reciprocal" -> engine.reciprocal(val);
                case "square"     -> engine.square(val);
                case "sqrt"       -> engine.squareRoot(val);
                case "negate"     -> engine.negate(val);
                default           -> val;
            };
            setDisplay(engine.formatResult(result));
            // Update operand1 so chained operations work correctly
            if (newEntry || justEvaluated) {
                operand1 = result;
            }
            newEntry = true;
        } catch (ArithmeticException ex) {
            setDisplay(ex.getMessage());
            newEntry = true;
        }
    }

    // ── Utility ───────────────────────────────────────────────────────────────

    private double currentValue() {
        try {
            return Double.parseDouble(lblDisplay.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void setDisplay(String text) {
        // Shrink font if text is too long
        int len = text.length();
        if (len > 14) {
            lblDisplay.setFont(FONT_DISPLAY.deriveFont(22f));
        } else if (len > 9) {
            lblDisplay.setFont(FONT_DISPLAY.deriveFont(30f));
        } else {
            lblDisplay.setFont(FONT_DISPLAY);
        }
        lblDisplay.setText(text);
    }

    // ── Entry point ───────────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {}
            new GUICalculator().setVisible(true);
        });
    }
}