/**
 * The MIT License (MIT)
 * Copyright (c) 2026 Mark Bernard
 * 
 * Permission is hereby granted, free of charge, to any person obtaining a copy of 
 * this software and associated documentation files (the "Software"), to deal in the 
 * Software without restriction, including without limitation the rights to use, copy, 
 * modify, merge, publish, distribute, sublicense, and/or sell copies of the Software, 
 * and to permit persons to whom the Software is furnished to do so, subject to the following conditions:
 * 
 * The above copyright notice and this permission notice shall be included in all copies or 
 * substantial portions of the Software.
 * 
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, 
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR 
 * PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE 
 * FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR 
 * OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package io.github.markbernard.medit;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * @author Mark Bernard
 */
public class TabComponent extends JPanel implements MouseListener {
    private static final long serialVersionUID = 2208710958031050223L;
    private final transient MEdit mEdit;
    private JLabel labelName;
    private SimpleIcon simpleIcon;
    private final ApplicationPreferences applicationPreferences;

    /**
     * @param mEdit 
     * @param componentName 
     */
    public TabComponent(MEdit mEdit, String componentName) {
        this.mEdit = mEdit;
        setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        setOpaque(false);
        setLayout(new BorderLayout(10, 0));
        applicationPreferences = ApplicationPreferences.getInstance();
        simpleIcon = new SimpleIcon(new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab.png").loadIcon(), 
                new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab-hover.png").loadIcon(), 
                new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab-pressed.png").loadIcon());
        add(simpleIcon, BorderLayout.WEST);
        simpleIcon.addMouseListener(this);
        labelName = new JLabel(componentName);
        add(labelName);
    }
    
    /**
     * If a theme switch occurs while MEdit is running this needs to be called again.
     */
    public void updateAfterTheme() {
        simpleIcon.setIcon(new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab.png").loadIcon());
        simpleIcon.setHoverIcon(new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab-hover.png").loadIcon());
        simpleIcon.setPressedIcon(new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/close-tab-pressed.png").loadIcon());
        simpleIcon.repaint();
    }

    @Override
    public void setName(String name) {
        labelName.setText(name);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        mEdit.closeTab(this);
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        if (e.getComponent().equals(simpleIcon)) {
            simpleIcon.setHover(true);
            simpleIcon.repaint();
        }
    }

    @Override
    public void mouseExited(MouseEvent e) {
        if (e.getComponent().equals(simpleIcon)) {
            simpleIcon.setHover(false);
            simpleIcon.repaint();
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getComponent().equals(simpleIcon)) {
            simpleIcon.setPressed(true);
            simpleIcon.repaint();
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getComponent().equals(simpleIcon)) {
            simpleIcon.setPressed(false);
            simpleIcon.repaint();
        }
    }

    class SimpleIcon extends JComponent {
        private static final long serialVersionUID = 4289034267693173133L;

        private transient Icon icon;
        private transient Icon hoverIcon;
        private transient Icon pressedIcon;
        
        private boolean hover;
        private boolean pressed;
        
        public SimpleIcon(Icon icon, Icon hoverIcon, Icon pressedIcon) {
            this.icon = icon;
            this.hoverIcon = hoverIcon;
            this.pressedIcon = pressedIcon;
            setToolTipText("Click to close");
        }
        
        @Override
        public void paintComponent(Graphics g) {
            if (pressed) {
                pressedIcon.paintIcon(this, g, 0, 0);
            } else if (hover) {
                hoverIcon.paintIcon(this, g, 0, 0);
            } else {
                icon.paintIcon(this, g, 0, 0);
            }
        }
        
        @Override
        public Dimension getPreferredSize() {
            return new Dimension(icon.getIconWidth(), icon.getIconHeight());
        }

        /**
         * @param hover the hover to set
         */
        public void setHover(boolean hover) {
            this.hover = hover;
        }

        /**
         * @param pressed the pressed to set
         */
        public void setPressed(boolean pressed) {
            this.pressed = pressed;
        }

        /**
         * @param icon the icon to set
         */
        public void setIcon(Icon icon) {
            this.icon = icon;
        }

        /**
         * @param hoverIcon the hoverIcon to set
         */
        public void setHoverIcon(Icon hoverIcon) {
            this.hoverIcon = hoverIcon;
        }

        /**
         * @param pressedIcon the pressedIcon to set
         */
        public void setPressedIcon(Icon pressedIcon) {
            this.pressedIcon = pressedIcon;
        }
    }
}
