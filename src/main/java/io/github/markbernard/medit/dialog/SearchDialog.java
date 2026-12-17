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
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JRootPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import io.github.markbernard.medit.action.DialogAction;
import io.github.markbernard.medit.action.EditAction;
import io.github.markbernard.medit.ApplicationPreferences;
import io.github.markbernard.medit.MEdit;

/**
 * @author Mark Bernard
 */
public class SearchDialog extends BasicDialog implements DocumentListener {
    private static final long serialVersionUID = 7765170324238442423L;

    private final ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    private final MEdit mEdit;
    private final JTextField findField;
    private JTextField replaceField;
    private final JCheckBox useRegex;
    private final JCheckBox matchCase;
    private final JCheckBox wholeWord;
    private JRadioButton upRadio;
    private JRadioButton downRadio;
    private final JButton findNextButton;
    private JButton replaceButton;
    private JButton replaceAllButton;
    private final boolean replace;

    /**
     * Set up GUI
     * 
     * @param frame 
     * @param mEdit 
     * @param replace set to true to show replace dialog, false to only show find
     */
    public SearchDialog(JFrame frame, MEdit mEdit, boolean replace) {
        super(frame, (replace ? "Replace" : "Find"), false);
        this.mEdit = mEdit;
        this.replace = replace;
        setLocation(applicationPreferences.getSearchDialogX(), applicationPreferences.getSearchDialogY());
        setLayout(new BorderLayout());
        JPanel mainPanel = new JPanel(new BorderLayout());
        add(mainPanel, BorderLayout.CENTER);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(11, 5, 11, 5));

        JPanel inputPanel = new JPanel(new BorderLayout());
        mainPanel.add(inputPanel, BorderLayout.CENTER);
        JPanel textInputPanel = new JPanel(new BorderLayout(10, 0));
        inputPanel.add(textInputPanel, BorderLayout.NORTH);
        JPanel findLabelPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        textInputPanel.add(findLabelPanel, BorderLayout.WEST);
        JPanel findInputPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        textInputPanel.add(findInputPanel, BorderLayout.CENTER);
        JLabel findLabel = new JLabel("Find what:");
        findLabelPanel.add(findLabel, BorderLayout.WEST);
        findField = new JTextField(21);
        addEscapeToActionMap(findField);
        findInputPanel.add(findField, BorderLayout.CENTER);
        String findText = mEdit.getSelectedText();
        findField.setText(findText);
        findLabel.setLabelFor(findField);
        findLabel.setDisplayedMnemonic(KeyEvent.VK_N);
        if (replace) {
            JLabel replaceLabel = new JLabel("Replace with:");
            findLabelPanel.add(replaceLabel, BorderLayout.WEST);
            replaceField = new JTextField(21);
            addEscapeToActionMap(replaceField);
            findInputPanel.add(replaceField, BorderLayout.CENTER);
            replaceLabel.setLabelFor(replaceField);
            replaceLabel.setDisplayedMnemonic(KeyEvent.VK_P);
        }

        JPanel westPanel = new JPanel(new BorderLayout());
        inputPanel.add(westPanel, BorderLayout.WEST);
        if (!replace) {
            JPanel radioButtonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            westPanel.add(radioButtonPanel, BorderLayout.NORTH);
            upRadio = new JRadioButton("Up");
            addEscapeToActionMap(upRadio);
            radioButtonPanel.add(upRadio);
            upRadio.setMnemonic(KeyEvent.VK_U);
            upRadio.setSelected(!applicationPreferences.isFindDirectionDown());
            upRadio.addActionListener((ActionEvent e) -> applicationPreferences.setFindDirectionDown(!upRadio.isSelected()));
            downRadio = new JRadioButton("Down");
            addEscapeToActionMap(downRadio);
            radioButtonPanel.add(downRadio);
            downRadio.setMnemonic(KeyEvent.VK_D);
            downRadio.setSelected(applicationPreferences.isFindDirectionDown());
            downRadio.addActionListener((ActionEvent e) -> applicationPreferences.setFindDirectionDown(downRadio.isSelected()));
            radioButtonPanel.setBorder(BorderFactory.createTitledBorder("Direction"));
            ButtonGroup buttonGroup = new ButtonGroup();
            buttonGroup.add(upRadio);
            buttonGroup.add(downRadio);
        }
        
        JPanel checkBoxPanel = new JPanel(new GridLayout(0, 1));
        westPanel.add(checkBoxPanel, BorderLayout.SOUTH);
        useRegex = new JCheckBox(new DialogAction.UseRegexAction());
        checkBoxPanel.add(useRegex);
        addEscapeToActionMap(useRegex);
        useRegex.setSelected(applicationPreferences.isUseRegex());
        useRegex.addActionListener((ActionEvent e) -> applicationPreferences.setUseRegex(useRegex.isSelected()));
        
        matchCase = new JCheckBox(new DialogAction.MatchCaseAction());
        addEscapeToActionMap(matchCase);
        checkBoxPanel.add(matchCase);
        matchCase.setSelected(applicationPreferences.isMatchCase());
        matchCase.addActionListener((ActionEvent e) -> applicationPreferences.setMatchCase(matchCase.isSelected()));
        
        wholeWord = new JCheckBox(new DialogAction.WholeWordAction());
        addEscapeToActionMap(wholeWord);
        checkBoxPanel.add(wholeWord);
        wholeWord.setSelected(applicationPreferences.isMatchCase());
        wholeWord.addActionListener((ActionEvent e) -> applicationPreferences.setWholeWord(wholeWord.isSelected()));
        
        JPanel eastPanel = new JPanel(new BorderLayout());
        mainPanel.add(eastPanel, BorderLayout.EAST);
        eastPanel.setBorder(BorderFactory.createEmptyBorder(0, 15, 5, 5));
        JPanel buttonPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        eastPanel.add(buttonPanel, BorderLayout.NORTH);
        findNextButton = new JButton(new EditAction.FindNextAction(mEdit, this));
        addEscapeToActionMap(findNextButton);
        buttonPanel.add(findNextButton);
        findNextButton.setEnabled(!findText.isEmpty());
        findNextButton.setIcon(null);
        JRootPane rootPane = getRootPane();
        rootPane.setDefaultButton(findNextButton);
        if (replace) {
            replaceButton = new JButton(new DialogAction.ReplaceAction(mEdit, this));
            addEscapeToActionMap(replaceButton);
            buttonPanel.add(replaceButton);
            replaceButton.setEnabled(!findText.isEmpty());
            replaceAllButton = new JButton(new DialogAction.ReplaceAllAction(mEdit, this));
            addEscapeToActionMap(replaceAllButton);
            buttonPanel.add(replaceAllButton);
            replaceAllButton.setEnabled(!findText.isEmpty());
        }
        JButton cancel = new JButton("Cancel");
        addEscapeToActionMap(cancel);
        buttonPanel.add(cancel);
        cancel.addActionListener((ActionEvent e) -> exit() );
        
        setResizable(false);
        pack();
        findField.requestFocusInWindow();
        findField.getDocument().addDocumentListener(this);
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        checkIfText();
    }
    
    @Override
    public void insertUpdate(DocumentEvent e) {
        checkIfText();
    }
    
    @Override
    public void changedUpdate(DocumentEvent e) {
        checkIfText();
    }
    
    private void checkIfText() {
        if (findField.getText().isEmpty()) {
            findNextButton.setEnabled(false);
            if (replaceButton != null) {
                replaceButton.setEnabled(false);
            }
            if (replaceAllButton != null) {
                replaceAllButton.setEnabled(false);
            }
        } else {
            findNextButton.setEnabled(true);
            if (replaceButton != null) {
                replaceButton.setEnabled(true);
            }
            if (replaceAllButton != null) {
                replaceAllButton.setEnabled(true);
            }
        }
    }
    
    /**
     * @return the findTerm
     */
    public String getFindTerm() {
        return findField.getText();
    }
    
    /**
     * @return the replaceTerm
     */
    public String getReplaceTerm() {
        return replaceField.getText();
    }
    
    /**
     * @return the findDownDirection
     */
    public boolean isFindDirectionDown() {
        if (replace) {
            return true;
        } else {
            return downRadio.isSelected();
        }
    }
    
    /**
     * @return the matchCase
     */
    public boolean isUseRegex() {
        return useRegex.isSelected();
    }
    
    /**
     * @return the matchCase
     */
    public boolean isMatchCase() {
        return matchCase.isSelected();
    }

    /**
     * @return the wholeWord
     */
    public boolean isWholeWord() {
        return wholeWord.isSelected();
    }

    private void exit() {
        setVisible(false);
        mEdit.removeSearchMarks();
        dispose();
    }
    
    @Override
    protected void userExit() {
        exit();
    }
}
