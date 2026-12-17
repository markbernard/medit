/**
 * 
 */
package io.github.markbernard.medit.dialog;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import io.github.markbernard.medit.ApplicationPreferences;

/**
 * 
 * @author Mark Bernard
 */
public class OrphanDialog extends BasicDialog {
    private static final long serialVersionUID = 2663826205800015772L;
    
    private final ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    private List<String> selectedOrphans;
    private final JList<String> list;

    /**
     * @param frame
     * @param foundOrphans 
     */
    public OrphanDialog(JFrame frame, List<String> foundOrphans) {
        super(frame, "Orphans Found", true);
        selectedOrphans = new ArrayList<>();
        setLocation(applicationPreferences.getOrphanDialogX(), applicationPreferences.getOrphanDialogY());
        setLayout(new BorderLayout());
        JPanel labelContainerPanel = new JPanel(new GridLayout(0, 1));
        add(labelContainerPanel, BorderLayout.NORTH);
        labelContainerPanel.setBorder(BorderFactory.createEmptyBorder(2, 40, 2, 40));
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelContainerPanel.add(labelPanel);
        JLabel label = new JLabel("MEdit did not shutdown properly last time.");
        labelPanel.add(label);
        labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelContainerPanel.add(labelPanel);
        label = new JLabel("Below are a list of files that were not saved.");
        labelPanel.add(label);
        labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        labelContainerPanel.add(labelPanel);
        label = new JLabel("Select the files you would like to recover.");
        labelPanel.add(label);
        
        list = new JList<>(foundOrphans.toArray(new String[foundOrphans.size()]));
        JScrollPane pane = new JScrollPane(list);
        add(pane, BorderLayout.CENTER);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 2));
        add(buttonPanel, BorderLayout.SOUTH);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        JButton loadOrphansButton = new JButton("Load Selected");
        buttonPanel.add(loadOrphansButton);
        loadOrphansButton.addActionListener((ActionEvent e) -> setUpOprhans() );
        JButton selectAllButton = new JButton("Select All");
        buttonPanel.add(selectAllButton);
        selectAllButton.addActionListener((ActionEvent e) -> {
            int size = list.getModel().getSize();
            list.setSelectionInterval(0, size);
        });
        JButton selectNoneButton = new JButton("Select None");
        buttonPanel.add(selectNoneButton);
        selectNoneButton.addActionListener((ActionEvent e) -> list.clearSelection() );
        JButton cancelButton = new JButton("Cancel");
        buttonPanel.add(cancelButton);
        cancelButton.addActionListener((ActionEvent e) -> {
            selectedOrphans.clear();
            exit();
        });
        
        setResizable(false);
        pack();
    }
    
    /**
     * @return the selectedOrphans
     */
    public List<String> getSelectedOrphans() {
        return new ArrayList<>(selectedOrphans);
    }
    
    private void setUpOprhans() {
        selectedOrphans = list.getSelectedValuesList();
        exit();
    }

    private void exit() {
        applicationPreferences.setOrphanDialogX(getX());
        applicationPreferences.setOrphanDialogY(getY());
        setVisible(false);
    }
    
    @Override
    protected void userExit() {
        selectedOrphans.clear();
        exit();
    }

}
