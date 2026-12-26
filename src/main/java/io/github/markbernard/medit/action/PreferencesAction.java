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
public class PreferencesAction extends AbstractAction {
    private static final long serialVersionUID = 6512237486679030523L;
    
    /**
     * 
     */
    public PreferencesAction() {
        putValue(MNEMONIC_KEY, KeyEvent.VK_P);
        putValue(NAME, "Preferences");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        /** provides menu controls but needs no action */
    }

    /**
     * @author Mark Bernard
     */
    public static class DarkLightAction extends AbstractAction {
        private static final long serialVersionUID = -1191557802387264492L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit 
         * 
         */
        public DarkLightAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_W);
            update();
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::toggleDarkMode, "Toggle Dark Mode").start();
        }
        
        /**
         * 
         */
        public void update() {
            putValue(NAME, (ApplicationPreferences.getInstance().isDarkMode() ? "Switch To Light Mode" : "Switch To Dark Mode"));
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/" + (ApplicationPreferences.getInstance().isDarkMode() ? "light-mode" : "dark-mode") + ".png").loadIcon());
            putValue(LARGE_ICON_KEY, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/24x24/" + (ApplicationPreferences.getInstance().isDarkMode() ? "light-mode" : "dark-mode") + ".png").loadIcon());
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class ConfigurationAction extends AbstractAction {
        private static final long serialVersionUID = -5711964150996442266L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit 
         * 
         */
        public ConfigurationAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_C);
            putValue(NAME, "Configuration");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/configuration.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::editConfiguration, "Show Configuration Dialog").start();
        }
    }

    /**
     * 
     * @author Mark Bernard
     */
    public static class StylesAction extends AbstractAction {
        private static final long serialVersionUID = -5711964150996442266L;
        private final transient MEdit mEdit;

        /**
         * @param mEdit 
         * 
         */
        public StylesAction(MEdit mEdit) {
            this.mEdit = mEdit;
            putValue(MNEMONIC_KEY, KeyEvent.VK_S);
            putValue(NAME, "Styles");
            putValue(SMALL_ICON, new IconGenerator("/icons/" + (ApplicationPreferences.getInstance().isDarkMode() ? "dark" : "light") + "/16x16/styles.png").loadIcon());
        }
        
        @Override
        public void actionPerformed(ActionEvent e) {
            new Thread(mEdit::editStyles, "Show Theme Dialog").start();
        }
    }
}
