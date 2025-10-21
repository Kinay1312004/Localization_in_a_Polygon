import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

public class Interfata extends JFrame {
    private JPanel mainPanel;
    private JPanel pointsPanel;
    private JPanel inputPanel;
    private JButton addPointButton;
    private JButton calculateButton;
    private JButton clearButton;
    private JTextField mxField;
    private JTextField myField;
    private JLabel resultLabel;
    private Drawing drawingPanel;

    private List<PointInput> pointInputs;
    private int pointCounter = 1;

    public Interfata() {
        setTitle("Localizare Punct în Poligon");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 700);
        setLocationRelativeTo(null);

        initializeComponents();
        setupLayout();
        setupEventListeners();
    }

    private void initializeComponents() {
        // Main panel with gradient background
        mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                        0, 0, new Color(139, 0, 0),
                        getWidth(), getHeight(), Color.BLACK
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout(15, 15));

        // Points container
        pointsPanel = new JPanel();
        pointsPanel.setLayout(new BoxLayout(pointsPanel, BoxLayout.Y_AXIS));
        pointsPanel.setBackground(new Color(255, 255, 255, 220));
        pointsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(139, 0, 0), 2),
                "Punctele Poligonului",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(139, 0, 0)
        ));

        // Input panel for M point
        inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(new Color(255, 255, 255, 220));
        inputPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(139, 0, 0), 2),
                "Punctul M",
                TitledBorder.CENTER,
                TitledBorder.TOP,
                new Font("Arial", Font.BOLD, 14),
                new Color(139, 0, 0)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // M point coordinates
        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Coordonata X:"), gbc);

        gbc.gridx = 1; gbc.gridy = 0;
        mxField = new JTextField(10);
        inputPanel.add(mxField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Coordonata Y:"), gbc);

        gbc.gridx = 1; gbc.gridy = 1;
        myField = new JTextField(10);
        inputPanel.add(myField, gbc);

        // Buttons
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        addPointButton = createStyledButton("Adaugă Punct");
        inputPanel.add(addPointButton, gbc);

        gbc.gridy = 3;
        calculateButton = createStyledButton("Calculează");
        inputPanel.add(calculateButton, gbc);

        gbc.gridy = 4;
        clearButton = createStyledButton("Șterge Tot");
        inputPanel.add(clearButton, gbc);

        // Swing Drawing panel
        drawingPanel = new Drawing();

        // Result label
        resultLabel = new JLabel("Introduceți punctele poligonului și punctul M", JLabel.CENTER);
        resultLabel.setFont(new Font("Arial", Font.BOLD, 16));
        resultLabel.setForeground(Color.WHITE);
        resultLabel.setOpaque(true);
        resultLabel.setBackground(new Color(0, 0, 0, 180));
        resultLabel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        pointInputs = new ArrayList<>();
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(new Color(139, 0, 0));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 0, 0), 2),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(178, 34, 34));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(139, 0, 0));
            }
        });

        return button;
    }

    private void setupLayout() {
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Left panel for points
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("POLIGON", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        leftPanel.add(titleLabel, BorderLayout.NORTH);

        JScrollPane pointsScrollPane = new JScrollPane(pointsPanel);
        pointsScrollPane.setPreferredSize(new Dimension(300, 500));
        pointsScrollPane.setOpaque(false);
        pointsScrollPane.getViewport().setOpaque(false);
        pointsScrollPane.setBorder(BorderFactory.createEmptyBorder());
        leftPanel.add(pointsScrollPane, BorderLayout.CENTER);

        // Center panel for inputs
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setOpaque(false);
        centerPanel.setPreferredSize(new Dimension(250, 0));

        JPanel inputContainer = new JPanel(new BorderLayout());
        inputContainer.setOpaque(false);
        inputContainer.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        inputContainer.add(inputPanel, BorderLayout.NORTH);
        centerPanel.add(inputContainer, BorderLayout.NORTH);

        // Right panel for drawing
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);

        JLabel drawingTitle = new JLabel("Vizualizare", JLabel.CENTER);
        drawingTitle.setFont(new Font("Arial", Font.BOLD, 18));
        drawingTitle.setForeground(Color.WHITE);
        drawingTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        rightPanel.add(drawingTitle, BorderLayout.NORTH);

        JPanel drawingContainer = new JPanel(new BorderLayout());
        drawingContainer.setOpaque(false);
        drawingContainer.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        drawingContainer.add(drawingPanel, BorderLayout.CENTER);
        rightPanel.add(drawingContainer, BorderLayout.CENTER);

        // Create main split panes
        JSplitPane leftSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, centerPanel);
        leftSplitPane.setDividerLocation(350);
        leftSplitPane.setOpaque(false);
        leftSplitPane.setBorder(BorderFactory.createEmptyBorder());

        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftSplitPane, rightPanel);
        mainSplitPane.setDividerLocation(650);
        mainSplitPane.setOpaque(false);
        mainSplitPane.setBorder(BorderFactory.createEmptyBorder());

        // Add components to main panel
        mainPanel.add(mainSplitPane, BorderLayout.CENTER);
        mainPanel.add(resultLabel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void setupEventListeners() {
        addPointButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addPointInput();
            }
        });

        calculateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                calculateResult();
            }
        });

        clearButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                clearAll();
            }
        });

        // Add first point automatically
        addPointInput();
    }

    private void addPointInput() {
        PointInput pointInput = new PointInput(pointCounter++);
        pointInputs.add(pointInput);
        pointsPanel.add(pointInput.getPanel());
        pointsPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        pointsPanel.revalidate();
        pointsPanel.repaint();

        JScrollPane scrollPane = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, pointsPanel);
        if (scrollPane != null) {
            JScrollBar vertical = scrollPane.getVerticalScrollBar();
            vertical.setValue(vertical.getMaximum());
        }
    }

    private void calculateResult() {
        try {
            if (mxField.getText().trim().isEmpty() || myField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Introduceți coordonatele punctului M!", "Eroare", JOptionPane.ERROR_MESSAGE);
                return;
            }

            double mx = Double.parseDouble(mxField.getText().trim());
            double my = Double.parseDouble(myField.getText().trim());
            Punct M = new Punct(mx, my);

            List<Punct> polygonPoints = new ArrayList<>();
            for (PointInput input : pointInputs) {
                if (input.hasValidData()) {
                    polygonPoints.add(input.getPoint());
                }
            }

            if (polygonPoints.size() < 3) {
                JOptionPane.showMessageDialog(this, "Poligonul trebuie să aibă cel puțin 3 puncte!", "Eroare", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Punct[] pointsArray = polygonPoints.toArray(new Punct[0]);
            Localizare localizare = new Localizare(pointsArray, M);
            String result = localizare.localizare();

            resultLabel.setText("Rezultat: " + result);
            resultLabel.setForeground(Color.WHITE);

            // Update Swing drawing
            drawingPanel.updateDrawing(polygonPoints, M, result);

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Coordonatele trebuie să fie numere valide!", "Eroare", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "A apărut o eroare: " + ex.getMessage(), "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearAll() {
        pointInputs.clear();
        pointsPanel.removeAll();
        pointCounter = 1;
        mxField.setText("");
        myField.setText("");
        resultLabel.setText("Introduceți punctele poligonului și punctul M");
        drawingPanel.clearDrawing();
        addPointInput();
        pointsPanel.revalidate();
        pointsPanel.repaint();
    }

    private class PointInput {
        private JPanel panel;
        private JTextField xField;
        private JTextField yField;
        private JButton removeButton;
        private int number;

        public PointInput(int number) {
            this.number = number;
            createPanel();
        }

        private void createPanel() {
            panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
            panel.setBackground(new Color(255, 255, 255, 200));
            panel.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(139, 0, 0, 150), 1),
                    BorderFactory.createEmptyBorder(8, 8, 8, 8)
            ));
            panel.setMaximumSize(new Dimension(500, 60));

            JLabel label = new JLabel("Punct " + number + ":");
            label.setFont(new Font("Arial", Font.BOLD, 12));
            label.setPreferredSize(new Dimension(70, 25));
            panel.add(label);

            panel.add(new JLabel("X:"));
            xField = new JTextField(8);
            xField.setFont(new Font("Arial", Font.PLAIN, 12));
            panel.add(xField);

            panel.add(new JLabel("Y:"));
            yField = new JTextField(8);
            yField.setFont(new Font("Arial", Font.PLAIN, 12));
            panel.add(yField);

            removeButton = new JButton("Șterge");
            removeButton.setFont(new Font("Arial", Font.BOLD, 10));
            removeButton.setBackground(new Color(220, 0, 0));
            removeButton.setForeground(Color.WHITE);
            removeButton.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            removeButton.setFocusPainted(false);

            removeButton.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    pointInputs.remove(PointInput.this);
                    pointsPanel.remove(panel);
                    Component[] components = pointsPanel.getComponents();
                    for (int i = 0; i < components.length; i++) {
                        if (components[i] == panel) {
                            if (i + 1 < components.length && components[i + 1] instanceof Box.Filler) {
                                pointsPanel.remove(components[i + 1]);
                            }
                            break;
                        }
                    }
                    pointsPanel.revalidate();
                    pointsPanel.repaint();
                }
            });

            panel.add(removeButton);
        }

        public JPanel getPanel() { return panel; }

        public boolean hasValidData() {
            return !xField.getText().trim().isEmpty() && !yField.getText().trim().isEmpty();
        }

        public Punct getPoint() {
            double x = Double.parseDouble(xField.getText().trim());
            double y = Double.parseDouble(yField.getText().trim());
            return new Punct(x, y);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Interfata().setVisible(true);
            }
        });
    }
}