package com.xingxucn.client.gui;

import com.xingxucn.client.modules.GameModule;
import com.xingxucn.client.modules.ModuleManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class ModernSwingApp extends JFrame {

    private List<Boolean> switchStates = new ArrayList<>();
    private List<JPanel> switchTracks = new ArrayList<>();
    private List<Timer> animationTimers = new ArrayList<>();
    private List<Double> animationProgresses = new ArrayList<>();
    private List<JButton> navButtons = new ArrayList<>();

    private static final int MAX_DIALOGS = 3;
    private boolean[] dialogSlots = new boolean[MAX_DIALOGS];
    private List<JDialog> activeDialogs = new ArrayList<>();

    private static final double SCALE = 1.2;
    private JPanel cardsPanel;
    private int currentNavIndex = 0;

    private static ModernSwingApp instance;

    public static ModernSwingApp getInstance() {
        if (instance == null) {
            instance = new ModernSwingApp();
        }
        return instance;
    }

    private ModernSwingApp() {
        setDefaultCloseOperation(JFrame.HIDE_ON_CLOSE);
        int width = (int) (1100 * SCALE);
        int height = (int) (750 * SCALE);
        setSize(width, height);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setResizable(false);
        setBackground(new Color(0, 0, 0, 0));

        disableAllDragging(this);

        List<GameModule> modules = ModuleManager.getModules();
        for (int i = 0; i < modules.size(); i++) {
            switchStates.add(false);
            animationProgresses.add(1.0);
        }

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
    }

    private void disableAllDragging(Window window) {
        window.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
            }
        });

        if (window instanceof JFrame) {
            ((JFrame) window).addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                }
            });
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
        splitPane.setResizeWeight(0.35);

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
            }
        };
        panel.setOpaque(false);
        int padding = (int) (40 * SCALE);
        panel.setBorder(new EmptyBorder(padding, padding, padding, padding));

        JLabel titleLabel = new JLabel("星序");
        titleLabel.setForeground(Color.WHITE);
        int fontSize = (int) (120 * SCALE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        titleLabel.setBorder(new EmptyBorder(0, 0, (int) (60 * SCALE), 0));
        panel.add(titleLabel, BorderLayout.NORTH);

        JPanel navPanel = new JPanel();
        navPanel.setOpaque(false);
        navPanel.setLayout(new BoxLayout(navPanel, BoxLayout.Y_AXIS));

        String[] navNames = {"战斗", "玩家"};
        for (String name : navNames) {
            JButton btn = createNavButton(name);
            navPanel.add(btn);
            navPanel.add(Box.createVerticalStrut((int) (30 * SCALE)));
        }

        panel.add(navPanel, BorderLayout.CENTER);
        return panel;
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text) {
            private boolean isSelected = false;

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                if (isSelected) {
                    g2d.setColor(new Color(50, 50, 50));
                } else {
                    g2d.setColor(new Color(35, 35, 35));
                }
                
                int radius = (int) (15 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        btn.setOpaque(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setForeground(Color.WHITE);
        int fontSize = (int) (80 * SCALE);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        int height = (int) (130 * SCALE);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        btn.setMinimumSize(new Dimension(0, height));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addActionListener(e -> {
            for (JButton navBtn : navButtons) {
                try {
                    navBtn.getClass().getDeclaredField("isSelected").setBoolean(navBtn, false);
                } catch (Exception ex) {}
            }
            try {
                btn.getClass().getDeclaredField("isSelected").setBoolean(btn, true);
            } catch (Exception ex) {}
            repaint();
            currentNavIndex = navButtons.indexOf(btn);
            refreshModules();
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
                
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke((int) (5 * SCALE)));
                int lineX = (int) (5 * SCALE);
                g2d.drawLine(lineX, (int) (50 * SCALE), lineX, getHeight() - (int) (50 * SCALE));
                
                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int padding = (int) (30 * SCALE);
        panel.setBorder(new EmptyBorder(padding, (int) (50 * SCALE), padding, padding));

        cardsPanel = new JPanel();
        cardsPanel.setOpaque(false);
        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));

        refreshModules();

        JScrollPane scrollPane = new JScrollPane(cardsPanel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER) {
            {
                setOpaque(false);
                getViewport().setOpaque(false);
                setBorder(null);
                getVerticalScrollBar().setUnitIncrement((int) (50 * SCALE));
                getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
            }
        };

        panel.addMouseWheelListener(e -> {
            JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
            int scrollAmount = e.getWheelRotation() * (int) (50 * SCALE);
            verticalScrollBar.setValue(verticalScrollBar.getValue() + scrollAmount);
        });

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    public void refreshModules() {
        cardsPanel.removeAll();
        switchTracks.clear();
        animationTimers.clear();

        List<GameModule> modules = ModuleManager.getModules();
        for (int i = 0; i < modules.size(); i++) {
            if (i < switchStates.size()) {
                switchStates.set(i, modules.get(i).isEnabled());
            }
            cardsPanel.add(createCard(i, modules.get(i)));
            cardsPanel.add(Box.createVerticalStrut((int) (35 * SCALE)));
        }
        cardsPanel.revalidate();
        cardsPanel.repaint();
    }

    private JPanel createCard(int index, GameModule module) {
        JPanel card = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setColor(new Color(40, 40, 40));
                int radius = (int) (60 * SCALE);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
                g2d.dispose();
            }
        };
        card.setOpaque(false);
        int height = (int) (220 * SCALE);
        card.setPreferredSize(new Dimension(0, height));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        int padding = (int) (50 * SCALE);
        card.setBorder(new EmptyBorder(padding, (int) (50 * SCALE), padding, (int) (50 * SCALE)));

        JLabel nameLabel = new JLabel(module.getName());
        nameLabel.setForeground(Color.WHITE);
        int fontSize = (int) (60 * SCALE);
        nameLabel.setFont(new Font("SansSerif", Font.PLAIN, fontSize));

        JPanel switchContainer = createSwitch(index, module);
        int switchWidth = (int) (260 * SCALE);
        int switchHeight = (int) (140 * SCALE);
        switchContainer.setPreferredSize(new Dimension(switchWidth, switchHeight));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(switchContainer);

        card.add(nameLabel, BorderLayout.WEST);
        card.add(rightPanel, BorderLayout.EAST);
        return card;
    }

    private JPanel createSwitch(final int index, final GameModule module) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                boolean currentState = false;
                double progress = 1.0;
                if (index < switchStates.size()) {
                    currentState = switchStates.get(index);
                }
                if (index < animationProgresses.size()) {
                    progress = animationProgresses.get(index);
                }

                if (currentState) {
                    g2d.setColor(new Color(100, 255, 100));
                } else {
                    g2d.setColor(new Color(70, 70, 70));
                }

                int width = (int) (260 * SCALE);
                int height = (int) (140 * SCALE);
                int radius = (int) (70 * SCALE);
                g2d.fillRoundRect(0, 0, width, height, radius, radius);

                int targetX = currentState ? (int) (128 * SCALE) : (int) (12 * SCALE);
                int startX = currentState ? (int) (12 * SCALE) : (int) (128 * SCALE);
                int btnX = (int) (startX + (targetX - startX) * progress);
                int btnY = (int) (12 * SCALE);
                int btnWidth = (int) (116 * SCALE);
                int btnHeight = (int) (116 * SCALE);
                int btnRadius = (int) (58 * SCALE);

                g2d.setColor(Color.WHITE);
                g2d.fillRoundRect(btnX, btnY, btnWidth, btnHeight, btnRadius, btnRadius);

                g2d.dispose();
            }
        };
        panel.setOpaque(false);
        int width = (int) (260 * SCALE);
        int height = (int) (140 * SCALE);
        panel.setPreferredSize(new Dimension(width, height));
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        switchTracks.add(panel);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                toggleSwitch(index, module);
            }
        });

        return panel;
    }

    private void toggleSwitch(int index, GameModule module) {
        module.toggle();
        if (index < switchStates.size()) {
            switchStates.set(index, module.isEnabled());
        }
        if (index < animationProgresses.size()) {
            animationProgresses.set(index, 0.0);
        }

        if (animationTimers.size() > index && animationTimers.get(index) != null && animationTimers.get(index).isRunning()) {
            animationTimers.get(index).stop();
        }

        final int idx = index;
        Timer timer = new Timer(5, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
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
                    boolean state = false;
                    if (idx < switchStates.size()) {
                        state = switchStates.get(idx);
                    }
                    showNotification(state);
                }
                if (idx < animationProgresses.size()) {
                    animationProgresses.set(idx, progress);
                }
                if (idx < switchTracks.size()) {
                    switchTracks.get(idx).repaint();
                }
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

        disableAllDragging(dialog);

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

        Timer slideInTimer = new Timer(8, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                currentY[0] += 15 * SCALE;
                if (currentY[0] >= targetY) {
                    currentY[0] = targetY;
                    ((Timer) e.getSource()).stop();

                    Timer stayTimer = new Timer(1200, new ActionListener() {
                        @Override
                        public void actionPerformed(ActionEvent e) {
                            ((Timer) e.getSource()).stop();

                            Timer slideOutTimer = new Timer(8, new ActionListener() {
                                @Override
                                public void actionPerformed(ActionEvent e) {
                                    currentY[0] -= 15 * SCALE;
                                    if (currentY[0] <= startY) {
                                        currentY[0] = startY;
                                        ((Timer) e.getSource()).stop();
                                        dialog.dispose();
                                    }
                                    dialog.setLocation(x, (int) currentY[0]);
                                }
                            });
                            slideOutTimer.start();
                        }
                    });
                    stayTimer.start();
                }
                dialog.setLocation(x, (int) currentY[0]);
            }
        });
        slideInTimer.start();
    }

    public void start() {
        SwingUtilities.invokeLater(() -> {
            refreshModules();
            setVisible(true);
        });
    }

    public void stop() {
        SwingUtilities.invokeLater(() -> {
            setVisible(false);
            dispose();
        });
    }
}
