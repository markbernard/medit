/**
 * 
 */
package io.github.markbernard.medit.action;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;

import io.github.markbernard.medit.MEdit;

/**
 * 
 * @author Mark Bernard
 */
public class ToolsAction extends AbstractAction {
    private static final long serialVersionUID = -6486289432076220656L;

    /**
     * 
     */
    public ToolsAction() {
        putValue(Action.MNEMONIC_KEY, KeyEvent.VK_T);
        putValue(Action.NAME, "Tools");
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        /** Just used for creating the menu */
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class BeginRecordMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8870493689371025123L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit
         */
        public BeginRecordMacroAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(Action.MNEMONIC_KEY, KeyEvent.VK_B);
            putValue(Action.NAME, "Begin Record Macro");
            putValue(Action.SHORT_DESCRIPTION, "Start recording a new macro.");
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::beginRecordMacro, "Begin Record Macro").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class EndRecordMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8870493689371025123L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit
         */
        public EndRecordMacroAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(Action.MNEMONIC_KEY, KeyEvent.VK_E);
            putValue(Action.NAME, "End Record Macro");
            putValue(Action.SHORT_DESCRIPTION, "Start recording a new macro.");
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::endRecordMacro, "End Record Macro").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class PlaybackMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8870493689371025123L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit
         */
        public PlaybackMacroAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(Action.MNEMONIC_KEY, KeyEvent.VK_P);
            putValue(Action.NAME, "Playback Macro");
            putValue(Action.SHORT_DESCRIPTION, "Play current macro.");
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::playbackCurrentMacro, "Playback Macro").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class SaveMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8870493689371025123L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit
         */
        public SaveMacroAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(Action.MNEMONIC_KEY, KeyEvent.VK_S);
            putValue(Action.NAME, "Save Macro");
            putValue(Action.SHORT_DESCRIPTION, "Save macro for future use.");
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::saveCurrentMacro, "Save Macro").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class ListMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8870493689371025123L;

        /**
         * 
         */
        public ListMacroAction() {
            putValue(Action.MNEMONIC_KEY, KeyEvent.VK_L);
            putValue(Action.NAME, "Available Macros");
            putValue(Action.SHORT_DESCRIPTION, "List avilable macros.");
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            /* just a menu. no action needed */
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class RunSavedMacroAction extends AbstractAction {
        private static final long serialVersionUID = -8560848798824824961L;

        private final String macroName;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the selected document menu item.
         * 
         * @param item
         * @param macroName
         * @param mEdit
         */
        public RunSavedMacroAction(int item, String macroName, MEdit mEdit) {
            this.macroName = macroName;
            this.mEdit = mEdit;
            if (item != -1) {
                putValue(Action.MNEMONIC_KEY, KeyEvent.VK_1 + item);
                putValue(Action.NAME, (item + 1) + ". " + macroName);
            } else {
                putValue(Action.NAME, macroName);
            }
            putValue(Action.SHORT_DESCRIPTION, "Run " + macroName + ".xml");
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(() -> {
                mEdit.runMacro(macroName);
            }, "Open " + macroName).start();
        }
    }
}
