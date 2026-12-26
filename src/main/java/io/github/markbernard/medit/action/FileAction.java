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
package io.github.markbernard.medit.action;

import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.KeyStroke;

import io.github.markbernard.medit.ApplicationPreferences;
import io.github.markbernard.medit.IconGenerator;
import io.github.markbernard.medit.MEdit;

/**
 * Takes care of all actions for the File menu. Menu actions will be internal classes of this class.
 * 
 * @author Mark Bernard
 */
public class FileAction extends AbstractAction {
    private static final long serialVersionUID = -7881302815437732429L;

    /**
     * Set up values appropriate to the File menu.
     */
    public FileAction() {
        putValue(MNEMONIC_KEY, KeyEvent.VK_F);
        putValue(NAME, "File");
    }
    
    @Override
    public void actionPerformed(ActionEvent arg0) {
        /** provides menu controls but needs no action */
    }

    /**
     * Actions for the File > New menu item.
     * 
     * @author Mark Bernard
     */
    public static class NewAction extends AbstractAction {
        private static final long serialVersionUID = 8935736532927739892L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the New menu item.
         * 
         * @param mEdit Access to the application to perform actions. 
         */
        public NewAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_N);
            putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK));
            putValue(NAME, "New");
            putValue(SHORT_DESCRIPTION, "Create a new blank document.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/new-file.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/new-file.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::newDocument, "New Document").start();
        }
    }

    /**
     * Actions for the File > Open menu item.
     * 
     * @author Mark Bernard
     */
    public static class OpenAction extends AbstractAction {
        private static final long serialVersionUID = 3954227951651230619L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Open menu item.
         * 
         * @param mEdit Access to the application to perform actions. 
         */
        public OpenAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_O);
            putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_O, InputEvent.CTRL_DOWN_MASK));
            putValue(NAME, "Open...");
            putValue(SHORT_DESCRIPTION, "Load a document from disk.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/open-file.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/open-file.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::load, "Open").start();
        }
    }

    /**
     * Actions for the File > Save menu item.
     * 
     * @author Mark Bernard
     */
    public static class SaveAction extends AbstractAction {
        private static final long serialVersionUID = 980383255637754695L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Save menu item.
         * 
         * @param mEdit 
         */
        public SaveAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_S);
            putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK));
            putValue(NAME, "Save");
            putValue(SHORT_DESCRIPTION, "Save a document to disk.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/save-file.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/save-file.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::save, "Save").start();
        }
    }

    /**
     * Actions for the File > Save As menu item.
     * 
     * @author Mark Bernard
     */
    public static class SaveAsAction extends AbstractAction {
        private static final long serialVersionUID = 8295016518814119408L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Save As menu item.
         * 
         * @param mEdit 
         */
        public SaveAsAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_A);
            putValue(DISPLAYED_MNEMONIC_INDEX_KEY, 5);
            putValue(NAME, "Save As...");
            putValue(SHORT_DESCRIPTION, "Save the document with a new name.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/save-file-as.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/save-file-as.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::saveAs, "Save As").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class SaveAllAction extends AbstractAction {
        private static final long serialVersionUID = 7350532082130834589L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Save All menu item.
         * 
         * @param mEdit 
         */
        public SaveAllAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_V);
            putValue(NAME, "Save All");
            putValue(SHORT_DESCRIPTION, "Save all unsaved documents.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/save-all-files.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/save-all-files.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::saveAll, "Save All").start();
        }
    }

    /**
     * Actions for the File > Save As menu item.
     * 
     * @author Mark Bernard
     */
    public static class ReloadAction extends AbstractAction {
        private static final long serialVersionUID = 8295016518814119408L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Save As menu item.
         * 
         * @param mEdit 
         */
        public ReloadAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_L);
            putValue(NAME, "Reload");
            putValue(SHORT_DESCRIPTION, "Reload document from disk.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/reload-file.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/reload-file.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::reload, "Reload").start();
        }
    }

    /**
     * Actions for the File > Page Setup menu item.
     * 
     * @author Mark Bernard
     */
    public static class PageSetupAction extends AbstractAction {
        private static final long serialVersionUID = -6577539419280079060L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Page Setup menu item.
         * 
         * @param mEdit 
         */
        public PageSetupAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_U);
            putValue(NAME, "Page Setup...");
            putValue(SHORT_DESCRIPTION, "Edit printer page settings.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/page-setup.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/page-setup.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::pageSetup, "Page Setup").start();
        }
    }

    /**
     * Actions for the File > Print menu item.
     * 
     * @author Mark Bernard
     */
    public static class PrintAction extends AbstractAction {
        private static final long serialVersionUID = -6449830362022451492L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Print menu item.
         * 
         * @param mEdit 
         */
        public PrintAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_P);
            putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_P, InputEvent.CTRL_DOWN_MASK));
            putValue(NAME, "Print...");
            putValue(SHORT_DESCRIPTION, "Open the print dialog.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/print.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/print.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::doPrint, "Print").start();
        }
    }

    /**
     * Actions for the File > Exit menu item.
     * 
     * @author Mark Bernard
     */
    public static class ExitAction extends AbstractAction {
        private static final long serialVersionUID = -3795345737189627905L;
        private final transient MEdit mEdit;

        /**
         * Set up values appropriate to the Exit menu item.
         * 
         * @param mEdit Access to the application to perform actions. 
         */
        public ExitAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_X);
            putValue(NAME, "Exit");
            putValue(SHORT_DESCRIPTION, "Exit JNotepad.");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/exit.png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/exit.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::exit, "Exit").start();
        }
    }
    
    /**
     * Actions for the File > Recent Documents sub menu.
     * 
     * @author Mark Bernard
     */
    public static class FileRecentDocumentsAction extends AbstractAction {
        private static final long serialVersionUID = -8538598403541393623L;

        /**
         * Set up values appropriate to the Recent Documents sub menu.
         */
        public FileRecentDocumentsAction() {
            putValue(MNEMONIC_KEY, KeyEvent.VK_R);
            putValue(NAME, "Recent Documents");
        }
        @Override
        public void actionPerformed(ActionEvent arg0) {
            /** provides menu controls but needs no action */
        }
        
        /**
         * Actions for the File > Recent Documents > selected document menu item.
         * 
         * @author Mark Bernard
         */
        public static class FileRecentDocumentsOpenDocumentAction extends AbstractAction {
            private static final long serialVersionUID = -8560848798824824961L;

            private final String filePath;
            private final transient MEdit mEdit;

            /**
             * Set up values appropriate to the selected document menu item.
             * 
             * @param item
             * @param filePath
             * @param mEdit
             */
            public FileRecentDocumentsOpenDocumentAction(int item, String filePath, MEdit mEdit) {
                this.filePath = filePath;
                this.mEdit = mEdit;
                if (item != -1) {
                    putValue(MNEMONIC_KEY, KeyEvent.VK_1 + item);
                    putValue(NAME, (item + 1) + ". " + filePath);
                } else {
                    putValue(NAME, filePath);
                }
                putValue(SHORT_DESCRIPTION, "Open document at " + filePath + ".");
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                new Thread(() -> {
                    mEdit.openRecentDocument(filePath);
                }, "Open " + filePath).start();
            }
        }
    }
}
