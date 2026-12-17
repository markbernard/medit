/**
 * 
 */
package io.github.markbernard.medit.dialog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import io.github.markbernard.medit.ApplicationPreferences;

/**
 * 
 * @author Mark Bernard
 */
public class SaveMacroDialog extends BasicDialog {
    private static final long serialVersionUID = -8546465947896605459L;
    
    private final ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    private JTextField textField;
    private boolean save;

    /**
     * @param frame
     */
    public SaveMacroDialog(JFrame frame) {
        super(frame, "Save Macro", true);
        
        setLocation(applicationPreferences.getSaveMacroDialogX(), applicationPreferences.getSaveMacroDialogY());
        save = false;
        setLayout(new BorderLayout());
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10), 
                BorderFactory.createCompoundBorder(
                        BorderFactory.createEtchedBorder(),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10) 
                        )));
        JPanel topPanel = new JPanel(new BorderLayout());
        mainPanel.add(topPanel, BorderLayout.NORTH);
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        topPanel.add(labelPanel, BorderLayout.NORTH);
        labelPanel.add(new JLabel("You must give the macro a name to save it."));
        textField = new JTextField();
        topPanel.add(textField, BorderLayout.CENTER);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 5));
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        JButton saveButton = new JButton("Save");
        buttonPanel.add(saveButton);
        saveButton.setEnabled(false);
        saveButton.addActionListener((ActionEvent e) -> {
            save = true;
            exit();
        });
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(cancelButton);
        cancelButton.addActionListener((ActionEvent e) -> {
            save = false;
            exit();
        });
        textField.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                /* only using pressed */
            }
            @Override
            public void keyReleased(KeyEvent e) {
                /* only using pressed */
            }
            @Override
            public void keyPressed(KeyEvent e) {
                saveButton.setEnabled(textField.getText().length() > 0);
            }
        });
        
        setResizable(false);
        pack();
    }
    
    private void exit() {
        applicationPreferences.setSaveMacroDialogX(getX());
        applicationPreferences.setSaveMacroDialogY(getY());
        setVisible(false);
    }
    
    /**
     * @return the textField
     */
    public String getName() {
        return textField.getText();
    }

    /**
     * @return the save
     */
    public boolean isSave() {
        return save;
    }

    @Override
    protected void userExit() {
        exit();
    }
}
