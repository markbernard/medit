/**
 * 
 */
package io.github.markbernard.medit.dialog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.AdjustmentEvent;
import java.awt.event.AdjustmentListener;
import java.awt.event.KeyEvent;
import java.util.Arrays;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;
import javax.swing.text.html.HTMLDocument;

import com.github.difflib.text.DiffRow;
import com.github.difflib.text.DiffRowGenerator;

import io.github.markbernard.medit.ApplicationPreferences;

import static io.github.markbernard.medit.ApplicationPreferences.NEW_LINE_CHAR;

/**
 * 
 * @author Mark Bernard
 */
public class DifferenceDialog extends BasicDialog {
    private static final long serialVersionUID = 5570846079613231304L;
    private final ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    
    private boolean keepOriginal;
    private JSplitPane splitPane;
    private AdjustmentListener originalListener;
    private AdjustmentListener backupListener;

    /**
     * @param parent 
     * @param original 
     * @param backup 
     */
    public DifferenceDialog(JFrame parent, String original, String backup) {
        super(parent, "View Differences", true);
        keepOriginal = true;
        
        setBounds(applicationPreferences.getDifferenceDialogX(), applicationPreferences.getDifferenceDialogY(), applicationPreferences.getDifferenceDialogWidth(), applicationPreferences.getDifferenceDialogHeight());
        setLayout(new BorderLayout());
        
        splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        add(splitPane, BorderLayout.CENTER);
        splitPane.setDividerLocation(applicationPreferences.getDifferenceDialogDividerLocation());
        String bodyRule = "body {font-family: Consolas,Courier New,monospaced;font-size:16pt}";
        JEditorPane originalPane = new JEditorPane();
        originalPane.setContentType("text/html");
        ((HTMLDocument) originalPane.getDocument()).getStyleSheet().addRule(bodyRule);
        JScrollPane originalScroll = new JScrollPane(originalPane);
        splitPane.add(originalScroll, JSplitPane.LEFT);
        JEditorPane backupPane = new JEditorPane();
        backupPane.setContentType("text/html");
        ((HTMLDocument) backupPane.getDocument()).getStyleSheet().addRule(bodyRule);
        JScrollPane backupScroll = new JScrollPane(backupPane);
        splitPane.add(backupScroll, JSplitPane.RIGHT);
        final JScrollBar originalBar = originalScroll.getVerticalScrollBar();
        final JScrollBar backupBar = backupScroll.getVerticalScrollBar();
        originalListener = new AdjustmentListener() {
            @Override
            public void adjustmentValueChanged(AdjustmentEvent e) {
                backupBar.removeAdjustmentListener(backupListener);
                backupBar.setValue(originalBar.getValue());
                backupBar.addAdjustmentListener(backupListener);
            }
        };
        backupListener = new AdjustmentListener() {
            @Override
            public void adjustmentValueChanged(AdjustmentEvent e) {
                originalBar.removeAdjustmentListener(originalListener);
                originalBar.setValue(backupBar.getValue());
                originalBar.addAdjustmentListener(originalListener);
            }
        };
        originalBar.addAdjustmentListener(originalListener);
        backupBar.addAdjustmentListener(backupListener);
        
        JPanel bottomPanel = new JPanel(new GridLayout(0, 1));
        add(bottomPanel, BorderLayout.SOUTH);
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.add(radioPanel);
        radioPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10), 
                BorderFactory.createEtchedBorder() ) );
        ButtonGroup group = new ButtonGroup();
        JRadioButton originalRadio = new JRadioButton("Original");
        radioPanel.add(originalRadio);
        group.add(originalRadio);
        originalRadio.setMnemonic(KeyEvent.VK_R);
        originalRadio.setSelected(true);
        JRadioButton backupRadio = new JRadioButton("Backup");
        radioPanel.add(backupRadio);
        group.add(backupRadio);
        backupRadio.setMnemonic(KeyEvent.VK_B);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(buttonPanel);
        buttonPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(5, 10, 5, 10), 
                BorderFactory.createEtchedBorder() ) );
        JButton okButton = new JButton("OK");
        buttonPanel.add(okButton);
        okButton.setMnemonic(KeyEvent.VK_O);
        okButton.addActionListener((ActionEvent e) -> {
            keepOriginal = originalRadio.isSelected();
            exit();
        } );
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(cancelButton);
        cancelButton.addActionListener((ActionEvent e) -> {
            keepOriginal = true;
            exit();
        } );
        cancelButton.setMnemonic(KeyEvent.VK_C);
        processDifferences(original, backup, originalPane, backupPane);
        SwingUtilities.invokeLater(() -> {
            originalScroll.getVerticalScrollBar().setValue(0);
            backupScroll.getVerticalScrollBar().setValue(0);
        });
    }
    
    private void processDifferences(String original, String backup, JEditorPane originalPane, JEditorPane backupPane) {
        DiffRowGenerator generator = DiffRowGenerator.create().showInlineDiffs(true).inlineDiffByWord(true).lineNormalizer(line -> line)
                .oldTag(f -> f ? "<del style=\"background-color: #DFE043\">" : "</del>").newTag(f -> f ? "<strong style=\"background-color: #DFE043\">" : "</strong>").build();
        
        List<DiffRow> rows = generator.generateDiffRows(Arrays.asList(original.replace("<", "&lt;").replace(">", "&gt;").split("\n|\r\n")), 
                Arrays.asList(backup.replace("<", "&lt;").replace(">", "&gt;").split("\n|\r\n")));
        
        StringBuilder originalDiffs = new StringBuilder();
        StringBuilder backupDiffs = new StringBuilder();
        originalDiffs.append("<pre>");
        backupDiffs.append("<pre>");
        for (DiffRow row : rows) {
            originalDiffs.append(row.getOldLine() + NEW_LINE_CHAR);
            backupDiffs.append(row.getNewLine() + NEW_LINE_CHAR);
        }
        originalDiffs.append("</pre>");
        backupDiffs.append("</pre>");
        originalPane.setText(originalDiffs.toString());
        backupPane.setText(backupDiffs.toString());
    }
    
    /**
     * @return the keepOriginal
     */
    public boolean isKeepOriginal() {
        return keepOriginal;
    }

    private void exit() {
        applicationPreferences.setDifferenceDialogX(getX());
        applicationPreferences.setDifferenceDialogY(getY());
        applicationPreferences.setDifferenceDialogWidth(getWidth());
        applicationPreferences.setDifferenceDialogHeight(getHeight());
        applicationPreferences.setDifferenceDialogDividerLocation(splitPane.getDividerLocation());
        setVisible(false);
    }
    
    @Override
    protected void userExit() {
        exit();
    }
}
