package com.xingxucn.standalone.gui;

import com.xingxucn.standalone.core.Feature;
import com.xingxucn.standalone.core.FeatureManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class StandaloneGUI extends JFrame {
    private static StandaloneGUI instance;
    
    private List<Boolean> switchStates = new ArrayList<>();
    private List<JPanel> switchTracks = new ArrayList<>();
    private List<Timer> animationTimers = new ArrayList<>();
    private List<Double> animationProgresses = new ArrayList<>();
    private List<JButton> navButtons = new ArrayList<>();

    private static final double SCALE = 1.2;
    private JPanel cardsPanel;
    private int currentNavIndex = 0;
    private String[] categories = {"战斗", "玩家", "功能"};

    public static StandaloneGUI getInstance() {
        if (instance == null) {
            instance = new StandaloneGUI();
        }
        return instance;
    }

    private StandaloneGUI() {
        setTitle("星序 - 独立版");
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        int width = (int) (1100 * SCALE);
        int height = (int) (750 * SCALE);
        setSize(width, height);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setResizable(false);
        setBackground(new Color(0, 0, 0, 0));

        initFeatures();

        JPanel mainPanel = createMainContainer();
        add(mainPanel);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    setVisible(false);
                }
            }
        });
        setFocusable(true);
        
        FeatureManager.getInstance().addListener(() -> refreshFeatures());
    }

    private void initFeatures() {
        List<Feature> features = FeatureManager.getInstance().getFeatures();
        for (int i = 0; i < features.size(); i++) {
            switchStates.add(false);
            animationProgresses.add(1.0);
        }
    }

    private JPanel createMainContainer() {
        int radius = (int) (70 * SCALE);
        JPanel container = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setColor(Color.BLACK);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        container.setOpaque(false);
        int padding = (int) (30 * SCALE);
        container.setBorder(new EmptyBorder(padding, padding, padding, padding));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setBorder(null);
        splitPane.setOpaque(false);
        splitPane.setDividerSize(0);
        splitPane.setResizeWeight(0.32);

        splitPane.setLeftComponent(createLeftPanel());
        splitPane.setRightComponent(createRightPanel());

        container.add(splitPane, BorderLayout.CENTER);
        return container;
    }

    private JPanel createLeftPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setColor(new Color(25, 25, 25));
                int radius = (int) (50 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int padding = (int) (35 * SCALE);
        panel.setBorder(new EmptyBorder(padding, padding, padding, padding));

        JLabel titleLabel = new JLabel("星序");
        titleLabel.setForeground(Color.WHITE);
        int fontSize = (int) (110 * SCALE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        titleLabel.setBorder(new EmptyBorder(0, 0, (int) (50 * SCALE), 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        for (String name : categories) {
            JButton btn = createNavButton(name);
            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut((int) (25 * SCALE)));
        }

        panel.add(navPanel, BorderLayout.CENTER);
        return panel;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
            private boolean isPressed = false;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                if (isPressed) {
                    g2d.setColor(new Color(70, 70, 70));
                } else {
                    g2d.setColor(new Color(45, 45, 45));
                }
                
                int radius = (int) (30 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        int fontSize = (int) (55 * SCALE);
        btn.setFont(new Font("SansSerif", Font.PLAIN, fontSize));
        int height = (int) (110 * SCALE);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        btn.setMinimumSize(new Dimension(0, height));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> {
            for (int i = 0; i < navButtons.size(); i++) {
                navButtons.get(i).setForeground(Color.WHITE);
            }
            btn.setForeground(new Color(76, 255, 76));
            currentNavIndex = navButtons.indexOf(btn);
            refreshFeatures();
        });

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                try {
                    btn.getClass().getDeclaredField("isPressed").setBoolean(btn, true);
                    btn.repaint();
                } catch (Exception ex) {}
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                try {
                    btn.getClass().getDeclaredField("isPressed").setBoolean(btn, false);
                    btn.repaint();
                } catch (Exception ex) {}
            }
        });

        navButtons.add(btn);
        return btn;
    }

    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                int radius = (int) (50 * SCALE);
                g2d.setColor(new Color(20, 20, 20));
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke((int) (4 * SCALE)));
                int lineX = (int) (15 * SCALE);
                g2d.drawLine(lineX, (int) (40 * SCALE), lineX, getHeight() - (int) (40 * SCALE));
                
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int padding = (int) (40 * SCALE);
        panel.setBorder(new EmptyBorder(padding, (int) (50 * SCALE), padding, padding));

        cardsPanel = new JPanel();
        cardsPanel.setOpaque(false);
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));

        refreshFeatures();

        JScrollPane scrollPane = new JScrollPane(cardsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {
            {
                setOpaque(false);
                getViewport().setOpaque(false);
                setBorder(null);
                getVerticalScrollBar().setUnitIncrement((int) (40 * SCALE));
                getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
            }
        };

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    public void refreshFeatures() {
        cardsPanel.removeAll();
        switchTracks.clear();
        animationTimers.clear();

        String category = categories[currentNavIndex];
        List<Feature> features = FeatureManager.getInstance().getFeaturesByCategory(category);
        
        for (int i = 0; i < features.size(); i++) {
            Feature feature = features.get(i);
            if (i < switchStates.size()) {
                switchStates.set(i, feature.isEnabled());
            }
            cardsPanel.add(createCard(i, feature));
            cardsPanel.add(Box.createVerticalStrut((int) (30 * SCALE)));
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(int index, Feature feature) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setColor(new Color(35, 35, 35));
                int radius = (int) (50 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        int height = (int) (200 * SCALE);
        card.setPreferredSize(new Dimension(0, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        int padding = (int) (40 * SCALE);
        card.setBorder(new EmptyBorder(padding, (int) (45 * SCALE), padding, (int) (45 * SCALE)));

        JLabel nameLabel = new JLabel(feature.getName());
        nameLabel.setForeground(Color.WHITE);
        int fontSize = (int) (50 * SCALE);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, fontSize));

        JPanel switchContainer = createSwitch(index, feature);
        int switchWidth = (int) (240 * SCALE);
        int switchHeight = (int) (120 * SCALE);
        switchContainer.setPreferredSize(new Dimension(switchWidth, switchHeight));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(switchContainer);

        card.add(nameLabel, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }

    private JPanel createSwitch(final int index, final Feature feature) {
        JPanel panel = new JPanel() {
            private boolean isPressed = false;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                boolean currentState = feature.isEnabled();
                double progress = 1.0;
                if (index < animationProgresses.size()) {
                    progress = animationProgresses.get(index);
                }

                if (currentState) {
                    g2d.setColor(new Color(76, 255, 76));
                } else {
                    g2d.setColor(new Color(80, 80, 80));
                }

                int width = (int) (240 * SCALE);
                int height = (int) (120 * SCALE);
                int radius = (int) (60 * SCALE);
                g2d.fillRoundRect(0, 0, width, height, radius, radius);

                int targetX = currentState ? (int) (122 * SCALE) : (int) (10 * SCALE);
                int startX = currentState ? (int) (10 * SCALE) : (int) (122 * SCALE);
                int btnX = (int) (startX + (targetX - startX) * progress);
                int btnY = (int) (10 * SCALE);
                int btnWidth = (int) (108 * SCALE);
                int btnHeight = (int) (100 * SCALE);
                int btnRadius = (int) (50 * SCALE);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(btnX, btnY, btnWidth, btnHeight, btnRadius, btnRadius);

                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int width = (int) (240 * SCALE);
        int height = (int) (120 * SCALE);
        panel.setPreferredSize(new Dimension(width, height));
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchTracks.add(panel);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                try {
                    panel.getClass().getDeclaredField("isPressed").setBoolean(panel, true);
                    panel.repaint();
                } catch (Exception ex) {}
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                try {
                    panel.getClass().getDeclaredField("isPressed").setBoolean(panel, false);
                    panel.repaint();
                } catch (Exception ex) {}
                toggleFeature(feature, index);
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                toggleFeature(feature, index);
            }
        });

        return panel;
    }

    private void toggleFeature(Feature feature, int index) {
        FeatureManager.getInstance().toggleFeature(feature.getId());
        
        if (index < animationProgresses.size()) {
            animationProgresses.set(index, 0.0);
        }

        if (animationTimers.size() > index && animationTimers.get(index) != null && animationTimers.get(index).isRunning()) {
            animationTimers.get(index).stop();
        }

        final int idx = index;
        Timer timer = new Timer(5, e -> {
            double progress = 0.0;
            if (idx < animationProgresses.size()) {
                progress = animationProgresses.get(idx);
            }
            progress += 0.08;
            if (progress >= 1.0) {
                progress = 1.0;
                if (animationTimers.size() > idx) {
                    animationTimers.get(idx).stop();
                }
                showNotification(feature.isEnabled());
            }
            if (idx < animationProgresses.size()) {
                animationProgresses.set(idx, progress);
            }
            if (idx < switchTracks.size()) {
                switchTracks.get(idx).repaint();
            }
        });

        if (animationTimers.size() <= index) {
            animationTimers.add(timer);
        } else {
            animationTimers.set(index, timer);
        }
        timer.start();
    }

    private void showNotification(boolean isOn) {
        JDialog dialog = new JDialog(this, "", false);
        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        final int targetY = (int) (70 * SCALE);

        final int dialogWidth = (int) (450 * SCALE);
        final int dialogHeight = (int) (120 * SCALE);
        final int startY = -dialogHeight;

        dialog.setSize(dialogWidth, dialogHeight);
        final int x = (screenSize.width - dialogWidth) / 2;
        dialog.setLocation(x, startY);

        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setColor(Color.BLACK);
                int radius = (int) (40 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int padding = (int) (25 * SCALE);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(padding, padding, padding, padding));

        JPanel contentPanel = new JPanel(new BorderLayout((int) (30 * SCALE), 0));
        contentPanel.setOpaque(false);

        JLabel iconLabel = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                int size = (int) (60 * SCALE);
                if (isOn) {
                    g2d.setColor(new Color(76, 255, 76));
                } else {
                    g2d.setColor(new Color(255, 100, 0));
                }
                int radius = (int) (15 * SCALE);
                g2d.fillRoundRect(0, 0, size, size, radius, radius);

                g2d.setColor(Color.WHITE);
                int strokeWidth = (int) (7 * SCALE);
                g2d.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

                if (isOn) {
                    int x1 = (int) (12 * SCALE);
                    int y1 = (int) (30 * SCALE);
                    int x2 = (int) (25 * SCALE);
                    int y2 = (int) (42 * SCALE);
                    int x3 = (int) (48 * SCALE);
                    int y3 = (int) (18 * SCALE);
                    g2d.drawLine(x1, y1, x2, y2);
                    g2d.drawLine(x2, y2, x3, y3);
                } else {
                    int x1 = (int) (15 * SCALE);
                    int y1 = (int) (15 * SCALE);
                    int x2 = (int) (45 * SCALE);
                    int y2 = (int) (45 * SCALE);
                    g2d.drawLine(x1, y1, x2, y2);
                    g2d.drawLine(x2, y1, x1, y2);
                }

                g2d.dispose();
            }
        };
        int iconSize = (int) (60 * SCALE);
        iconLabel.setPreferredSize(new Dimension(iconSize, iconSize));

        JLabel textLabel = new JLabel(isOn ? "功能已开" : "功能已关");
        textLabel.setForeground(Color.WHITE);
        int fontSize = (int) (40 * SCALE);
        textLabel.setFont(new Font("SansSerif", Font.PLAIN, fontSize));

        contentPanel.add(iconLabel, BorderLayout.WEST);
        contentPanel.add(textLabel, BorderLayout.CENTER);

        panel.add(contentPanel, BorderLayout.CENTER);

        dialog.add(panel);
        dialog.setVisible(true);

        final double[] currentY = {startY};

        Timer slideInTimer = new Timer(8, e -> {
            currentY[0] += 15 * SCALE;
            if (currentY[0] >= targetY) {
                currentY[0] = targetY;
                ((Timer) e.getSource()).stop();

                Timer stayTimer = new Timer(1200, e1 -> {
                    ((Timer) e1.getSource()).stop();

                    Timer slideOutTimer = new Timer(8, e2 -> {
                        currentY[0] -= 15 * SCALE;
                        if (currentY[0] <= startY) {
                            currentY[0] = startY;
                            ((Timer) e2.getSource()).stop();
                            dialog.dispose();
                        }
                        dialog.setLocation(x, (int) currentY[0]);
                    });
                    slideOutTimer.start();
                });
                stayTimer.setRepeats(false);
                stayTimer.start();
            }
            dialog.setLocation(x, (int) currentY[0]);
        });
        slideInTimer.start();
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            setVisible(true);
            refreshFeatures();
        });
    }

    public void stop() {
        SwingUtilities.invokeLater(() -> {
            setVisible(false);
            dispose();
        });
    }
}
