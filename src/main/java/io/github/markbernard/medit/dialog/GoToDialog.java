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
package io.github.markbernard.medit.dialog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import io.github.markbernard.medit.ApplicationPreferences;

/**
 * @author Mark Bernard
 */
public class GoToDialog extends BasicDialog {
    private static final long serialVersionUID = -6782369683523682953L;
    
    private final ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    private final JTextField lineNumberText;
    private boolean performGoto = false;

    /**
     * Set up GUI
     * 
     * @param frame 
     */
    public GoToDialog(JFrame frame) {
        super(frame, "Go To Line", true);
        setLocation(applicationPreferences.getGoToDialogX(), applicationPreferences.getGoToDialogY());
        setLayout(new BorderLayout());
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(6, 5, 6, 5));
        
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        mainPanel.add(labelPanel, BorderLayout.NORTH);
        JLabel lineNumberLabel = new JLabel("Line number:");
        labelPanel.add(lineNumberLabel);
        
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        lineNumberText = new JTextField("1", 28);
        addEscapeToActionMap(lineNumberText);
        inputPanel.add(lineNumberText);
        lineNumberLabel.setLabelFor(lineNumberText);
        lineNumberLabel.setDisplayedMnemonic(KeyEvent.VK_L);
        lineNumberText.setSelectionStart(0);
        lineNumberText.setSelectionEnd(1);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        JPanel buttonPanel = new JPanel(new GridLayout(1, 0, 5, 5));
        bottomPanel.add(buttonPanel, BorderLayout.EAST);
        JButton goToButton = new JButton("Go To");
        addEscapeToActionMap(goToButton);
        buttonPanel.add(goToButton);
        getRootPane().setDefaultButton(goToButton);
        goToButton.setMnemonic(KeyEvent.VK_G);
        JButton cancelButton = new JButton("Cancel");
        addEscapeToActionMap(cancelButton);
        buttonPanel.add(cancelButton);
        
        goToButton.addActionListener((ActionEvent e) -> {
            performGoto = true;
            exit();
        });
        
        cancelButton.addActionListener((ActionEvent e) -> {
            performGoto = false;
            exit();
        });
    }
    
    /**
     * @return true if the user clicked Go To, false if the user clicked cancel;
     */
    public boolean showDialog() {
        setResizable(false);
        pack();
        setVisible(true);
        dispose();
        
        return performGoto;
    }
    
    /**
     * @return The line number the user selected.
     */
    public int getLineNumber() {
        return Integer.valueOf(lineNumberText.getText().isEmpty() ? 
                "1" : 
                    lineNumberText.getText());
    }

    private void exit() {
        applicationPreferences.setGoToDialogX(getX());
        applicationPreferences.setGoToDialogY(getY());
        setVisible(false);
    }

    @Override
    protected void userExit() {
        performGoto = false;
        exit();
    }
}
