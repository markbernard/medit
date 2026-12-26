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
import java.awt.event.KeyEvent;
import java.nio.charset.Charset;

import javax.swing.AbstractAction;

import io.github.markbernard.medit.ApplicationPreferences;
import io.github.markbernard.medit.IconGenerator;
import io.github.markbernard.medit.MEdit;
import io.github.markbernard.medit.LanguageInfo;
import io.github.markbernard.medit.Translations;

/**
 * 
 */
public class DocumentAction extends AbstractAction {
    private static final long serialVersionUID = 6466036707974043765L;

    /**
     * Set up values appropriate to the Undo menu item.
     */
    public DocumentAction() {
        putValue(MNEMONIC_KEY, KeyEvent.VK_D);
        putValue(NAME, Translations.getString("DialogAction.constuctor.document"));
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        /** provides menu controls but needs no action */
    }

    /**
     * @author Mark Bernard
     */
    public static class WordWrapAction extends AbstractAction {
        private static final long serialVersionUID = -7155740870533895459L;
        private static WordWrapAction instance;
        
        private final transient MEdit mEdit;
        private final transient ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();

        /**
         * @param mEdit
         * @return Single instance
         */
        public static WordWrapAction getInstance(MEdit mEdit) {
            if (instance == null) {
                instance = new WordWrapAction(mEdit);
            }
            
            return instance;
        }
        
        /**
         * Set up values for the Word Wrap menu
         * 
         * @param mEdit 
         */
        private WordWrapAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_W);
            putValue(NAME, Translations.getString("DialogAction.WordWrapAction.wordwrap"));
            putValue(SHORT_DESCRIPTION, Translations.getString("DialogAction.WordWrapAction.constuctor.wordwrap.description"));
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/word-wrap-" + (applicationPreferences.isWordWrap() ? "on" : "off") + ".png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/word-wrap-" + (applicationPreferences.isWordWrap() ? "on" : "off") + ".png").loadIcon());
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(() -> {
                applicationPreferences.setWordWrap(!applicationPreferences.isWordWrap());
                putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/word-wrap-" + (applicationPreferences.isWordWrap() ? "on" : "off") + ".png").loadIcon());
                putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/word-wrap-" + (applicationPreferences.isWordWrap() ? "on" : "off") + ".png").loadIcon());
                mEdit.wordWrap();
            }, "Word Wrap").start();
        }
        
    }

    /**
     * 
     */
    public static class LanguageAction extends AbstractAction {
        private static final long serialVersionUID = 7931332636444460703L;
        
        /**
         * @param mEdit
         */
        public LanguageAction() {
            putValue(MNEMONIC_KEY, KeyEvent.VK_L);
            putValue(NAME, Translations.getString("DialogAction.LanguageAction.constuctor.language"));
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            /** provides menu controls but needs no action */
        }
        
        
        /**
         * 
         */
        public static class LanguageChoiceAction extends AbstractAction {
            private static final long serialVersionUID = -6070781993396455988L;

            private final transient MEdit mEdit;
            private final transient LanguageInfo languageInfo;

            /**
             * @param mEdit
             * @param languageInfo
             */
            public LanguageChoiceAction(MEdit mEdit, LanguageInfo languageInfo) {
                this.mEdit = mEdit;
                this.languageInfo = languageInfo;
                putValue(NAME, languageInfo.getName());
            }
            
            @Override
            public void actionPerformed(ActionEvent e) {
                new Thread(() -> {
                    mEdit.setLanguage(languageInfo);
                }, "Change Language").start();
            }
        
        }
    }
    
    /**
     * 
     */
    public static class EncodingAction extends AbstractAction {
        private static final long serialVersionUID = 5811551375928838430L;
        
        /**
         * 
         */
        public EncodingAction() {
            putValue(MNEMONIC_KEY, KeyEvent.VK_E);
            putValue(NAME, Translations.getString("DialogAction.EncodingAction.constuctor.encoding"));
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            /** provides menu controls but needs no action */
        }
        
        /**
         * 
         */
        public static class CharsetAction extends AbstractAction {
            private static final long serialVersionUID = 8848351864190448190L;

            private final transient MEdit mEdit;
            private final transient Charset charset;

            /**
             * @param mEdit
             * @param charset
             */
            public CharsetAction(MEdit mEdit, Charset charset) {
                this.mEdit = mEdit;
                this.charset = charset;
                putValue(NAME, charset.displayName());
            }

            @Override
            public void actionPerformed(ActionEvent e) {
                new Thread(() -> {
                    mEdit.setCharset(charset);
                }, Translations.getString("DialogAction.EncodingAction.CharsetAction.actionPerformed.changeset", charset.displayName())).start();
            }
        }
    }
}
