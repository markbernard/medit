/**
 * 
 */
package io.github.markbernard.medit.action;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;

import io.github.markbernard.medit.ApplicationPreferences;
import io.github.markbernard.medit.IconGenerator;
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
        putValue(MNEMONIC_KEY, KeyEvent.VK_T);
        putValue(NAME, "Tools");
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
            putValue(MNEMONIC_KEY, KeyEvent.VK_B);
            putValue(NAME, "Begin Record Macro");
            putValue(SHORT_DESCRIPTION, "Start recording a new macro.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/begin-recording-macro.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/begin-recording-macro.png").loadIcon());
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
            putValue(MNEMONIC_KEY, KeyEvent.VK_E);
            putValue(NAME, "End Record Macro");
            putValue(SHORT_DESCRIPTION, "Start recording a new macro.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/stop-recording-macro.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/stop-recording-macro.png").loadIcon());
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
            putValue(MNEMONIC_KEY, KeyEvent.VK_P);
            putValue(NAME, "Playback Macro");
            putValue(SHORT_DESCRIPTION, "Play current macro.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/play-macro.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/play-macro.png").loadIcon());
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
            putValue(MNEMONIC_KEY, KeyEvent.VK_S);
            putValue(NAME, "Save Macro");
            putValue(SHORT_DESCRIPTION, "Save macro for future use.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/save-macro.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/save-macro.png").loadIcon());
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
            putValue(MNEMONIC_KEY, KeyEvent.VK_L);
            putValue(NAME, "Available Macros");
            putValue(SHORT_DESCRIPTION, "List avilable macros.");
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
                putValue(MNEMONIC_KEY, KeyEvent.VK_1 + item);
                putValue(NAME, (item + 1) + ". " + macroName);
            } else {
                putValue(NAME, macroName);
            }
            putValue(SHORT_DESCRIPTION, "Run " + macroName + ".xml");
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(() -> {
                mEdit.runMacro(macroName);
            }, "Open " + macroName).start();
        }
    }
}
