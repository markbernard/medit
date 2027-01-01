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
package io.github.markbernard.medit;

import java.awt.AWTKeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.KeyboardFocusManager;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.print.attribute.HashPrintRequestAttributeSet;
import javax.print.attribute.PrintRequestAttributeSet;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.InputMap;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EtchedBorder;
import javax.swing.event.ChangeEvent;

import org.apache.jorphan.gui.MenuScroller;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rtextarea.Macro;
import org.fife.ui.rtextarea.RTextArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.markbernard.medit.action.DocumentAction;
import io.github.markbernard.medit.action.EditAction;
import io.github.markbernard.medit.action.FileAction;
import io.github.markbernard.medit.action.HelpAction;
import io.github.markbernard.medit.action.PreferencesAction;
import io.github.markbernard.medit.action.ToolsAction;
import io.github.markbernard.medit.dialog.AboutDialog;
import io.github.markbernard.medit.dialog.ConfigurationDialog;
import io.github.markbernard.medit.dialog.OrphanDialog;
import io.github.markbernard.medit.dialog.SaveMacroDialog;
import io.github.markbernard.medit.dialog.SearchDialog;
import io.github.markbernard.medit.dialog.ThemeDialog;
import io.github.markbernard.modern.ModernLookAndFeel;

import static io.github.markbernard.medit.ApplicationPreferences.TEMP_FOLDER;

/**
 * 
 */
public class MEdit extends JPanel implements WindowListener, KeyListener {
    private static final long serialVersionUID = 6486752660588948736L;
    private static final String APPLICATION_TITLE = "MEdit";
    private static final Logger LOGGER = LoggerFactory.getLogger(MEdit.class);
    private static final int SERVER_PORT = 54321;

    private boolean insertPressed = false;
    private JFrame parent;
    private JPanel mainStatusBarPanel;
    private TextDocument currentDocument;
    private JMenu fileRecentDocuments;
    private JMenuItem editUndoMenuItem;
    private JMenuItem editRedoMenuItem;
    private JMenuItem beginRecordMacro;
    private JMenuItem endRecordMacro;
    private JMenuItem playbackMacro;
    private JMenuItem saveMacro;
    private JMenu listMacros;
    private JMenuItem fileSaveAllMenuItem;
    private JMenuItem darkLightMenuItem;
    private JPanel editorPanel;
    private JTabbedPane tabbedPane;
    private JLabel positionLabel;
    private JLabel capsLockLabel;
    private JLabel insertLabel;
    private JLabel readOnlyLabel;
    private JLabel encodingLabel;
    private JLabel languageLabel;
    private JLabel macroRecordLabel;
    private JLabel filePathLabel;
    private JCheckBoxMenuItem formatWordWrap;
    private JToolBar toolbar;
    private String findTerm;
    private String replaceTerm;
    private boolean findDownDirection;
    private boolean useRegex;
    private boolean matchCase;
    private boolean wholeWord;
    private boolean insertMode = true;
    private int newDocumentCounter;
    private transient PrintRequestAttributeSet printRequestAttributeSet;
    private boolean closeTabKeyPressed;
    private boolean addingTab;
    private ServerSocket serverSocket;
    
    private transient ApplicationPreferences applicationPreferences;
    
    /**
     * @param parent 
     * @param args 
     */
    public MEdit(JFrame parent) {
        this.parent = parent;
    }
    
    private void initGui(String... args) {
        closeTabKeyPressed = false;
        addingTab = false;
        setLayout(new BorderLayout());
        parent.add(this, BorderLayout.CENTER);
        parent.addWindowListener(this);
        parent.setIconImage(new IconGenerator("/icons/medit.png").loadImage());
        applicationPreferences = ApplicationPreferences.getInstance();
        applicationPreferences.loadPrefs(parent);
        editorPanel = new JPanel(new BorderLayout());
        add(editorPanel, BorderLayout.CENTER);
        newDocumentCounter = 1;
        createTabbedPane();
        createMenus();
        toolbar = new JToolBar();
        editorPanel.add(toolbar, BorderLayout.NORTH);
        createToolBar();
        createStatusBar();
        setupCtrlTab(tabbedPane);
        setVisible(true);
        handleDocumentStartup(args);
    }

    private void createTabbedPane() {
        tabbedPane = new JTabbedPane(SwingConstants.TOP);
        tabbedPane.setOpaque(false);
        tabbedPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int tabIndex = tabbedPane.indexAtLocation(e.getX(), e.getY());
                if (tabIndex != -1 && e.getClickCount() == 2) {
                    tabbedPane.removeTabAt(tabIndex);
                }
            }
        });
        tabbedPane.addChangeListener((ChangeEvent e) -> {
            if (!addingTab) {
                showSelectedDocument();
            }
        });
        editorPanel.add(tabbedPane, BorderLayout.CENTER);
    }
    
    private void createToolBar() {
        toolbar.setFloatable(false);
        toolbar.add(new FileAction.NewAction(this));
        toolbar.add(new FileAction.OpenAction(this));
        toolbar.add(new FileAction.SaveAction(this));
        toolbar.add(new FileAction.SaveAllAction(this));
        toolbar.add(new FileAction.ReloadAction(this));

        toolbar.addSeparator();
        toolbar.add(new FileAction.ExitAction(this));
        
        toolbar.addSeparator();
        toolbar.add(new EditAction.CutAction(this));
        toolbar.add(new EditAction.CopyAction(this));
        toolbar.add(new EditAction.PasteAction(this));

        toolbar.addSeparator();
        toolbar.add(DocumentAction.WordWrapAction.getInstance(this));

        toolbar.addSeparator();
        toolbar.add(new EditAction.FindAction(this));
        toolbar.add(new EditAction.ReplaceAction(this));

        toolbar.addSeparator();
        toolbar.add(new HelpAction.ViewHelpAction(this));
    }

    private void createMenus() {
        JMenuBar menuBar = new JMenuBar();
        parent.setJMenuBar(menuBar);
        
        JMenu fileMenu = new JMenu(new FileAction());
        menuBar.add(fileMenu);
        JMenuItem fileNewMenuItem = new JMenuItem(new FileAction.NewAction(this));
        fileMenu.add(fileNewMenuItem);
        JMenuItem fileOpenMenuItem = new JMenuItem(new FileAction.OpenAction(this));
        fileMenu.add(fileOpenMenuItem);
        JMenuItem fileSaveMenuItem = new JMenuItem(new FileAction.SaveAction(this));
        fileMenu.add(fileSaveMenuItem);
        JMenuItem fileSaveAsMenuItem = new JMenuItem(new FileAction.SaveAsAction(this));
        fileMenu.add(fileSaveAsMenuItem);
        fileSaveAllMenuItem = new JMenuItem(new FileAction.SaveAllAction(this));
        fileMenu.add(fileSaveAllMenuItem);
        JMenuItem fileReloadMenuItem = new JMenuItem(new FileAction.ReloadAction(this));
        fileMenu.add(fileReloadMenuItem);
        fileMenu.addSeparator();
        JMenuItem filePageSetupMenuItem = new JMenuItem(new FileAction.PageSetupAction(this));
        fileMenu.add(filePageSetupMenuItem);
        JMenuItem filePrintMenuItem = new JMenuItem(new FileAction.PrintAction(this));
        fileMenu.add(filePrintMenuItem);
        fileMenu.addSeparator();
        JMenuItem fileExitMenuItem = new JMenuItem(new FileAction.ExitAction(this));
        fileMenu.add(fileExitMenuItem);
        fileRecentDocuments = new JMenu(new FileAction.FileRecentDocumentsAction());
        fileMenu.add(fileRecentDocuments);
        updateRecentDocuments();

        JMenu editMenu = new JMenu(new EditAction());
        menuBar.add(editMenu);
        editUndoMenuItem = new JMenuItem(new EditAction.UndoAction(this));
        editMenu.add(editUndoMenuItem);
        editRedoMenuItem= new JMenuItem(new EditAction.RedoAction(this));
        editMenu.add(editRedoMenuItem);
        editMenu.addSeparator();
        JMenuItem editCutMenuItem = new JMenuItem(new EditAction.CutAction(this));
        editMenu.add(editCutMenuItem);
        JMenuItem editCopyMenuItem = new JMenuItem(new EditAction.CopyAction(this));
        editMenu.add(editCopyMenuItem);
        JMenuItem editPasteMenuItem = new JMenuItem(new EditAction.PasteAction(this));
        editMenu.add(editPasteMenuItem);
        editMenu.addSeparator();
        JMenuItem editFindMenuItem = new JMenuItem(new EditAction.FindAction(this));
        editMenu.add(editFindMenuItem);
        JMenuItem editFindNextMenuItem = new JMenuItem(new EditAction.FindNextInAreaAction(this));
        editMenu.add(editFindNextMenuItem);
        JMenuItem editReplaceMenuItem = new JMenuItem(new EditAction.ReplaceAction(this));
        editMenu.add(editReplaceMenuItem);
        editMenu.addSeparator();
        JMenuItem editGoToMenuItem = new JMenuItem(new EditAction.GoToAction(this));
        editMenu.add(editGoToMenuItem);
        JMenuItem editSelectAllMenuItem = new JMenuItem(new EditAction.SelectAllAction(this));
        editMenu.add(editSelectAllMenuItem);
        editMenu.addSeparator();
        JMenuItem uppercaseMenuItem = new JMenuItem(new EditAction.UppercaseAction(this));
        editMenu.add(uppercaseMenuItem);
        JMenuItem lowercaseMenuItem = new JMenuItem(new EditAction.LowercaseAction(this));
        editMenu.add(lowercaseMenuItem);
        JMenuItem toggleCommentMenuItem = new JMenuItem(new EditAction.ToggleCommentAction());
        editMenu.add(toggleCommentMenuItem);
        
        JMenu documentMenu = new JMenu(new DocumentAction());
        menuBar.add(documentMenu);
        formatWordWrap = new JCheckBoxMenuItem(DocumentAction.WordWrapAction.getInstance(this));
        documentMenu.add(formatWordWrap);
        documentMenu.addSeparator();
        JMenu documentLanguageMenu = new JMenu(new DocumentAction.LanguageAction());
        documentMenu.add(documentLanguageMenu);
        new MenuScroller(documentLanguageMenu, 30);
        List<LanguageInfo> languageList = new ArrayList<>(DocumentFormatType.getAvailableLanguageInfo());
        languageList.sort((o1, o2) -> o1.getName().compareTo(o2.getName()));
        for (LanguageInfo languageInfo : languageList) {
            JMenuItem documentLanguageChoiceMenuItem = new JMenuItem(new DocumentAction.LanguageAction.LanguageChoiceAction(this, languageInfo));
            documentLanguageMenu.add(documentLanguageChoiceMenuItem);
        }
        JMenu encodingMenu = new JMenu(new DocumentAction.EncodingAction());
        documentMenu.add(encodingMenu);
        for (Charset charset : EncodingType.getSupportedEncodings()) {
            JMenuItem charsetMenuItem = new JMenuItem(new DocumentAction.EncodingAction.CharsetAction(this, charset));
            encodingMenu.add(charsetMenuItem);
        }

        JMenu preferencesMenu = new JMenu(new PreferencesAction());
        menuBar.add(preferencesMenu);
        darkLightMenuItem = new JMenuItem(new PreferencesAction.DarkLightAction(this));
        preferencesMenu.add(darkLightMenuItem);
        JMenuItem configurationMenuItem = new JMenuItem(new PreferencesAction.ConfigurationAction(this));
        preferencesMenu.add(configurationMenuItem);
        JMenuItem styleMenuItem = new JMenuItem(new PreferencesAction.StylesAction(this));
        preferencesMenu.add(styleMenuItem);

        JMenu toolsMenu = new JMenu(new ToolsAction());
        menuBar.add(toolsMenu);
        beginRecordMacro = new JMenuItem(new ToolsAction.BeginRecordMacroAction(this));
        toolsMenu.add(beginRecordMacro);
        endRecordMacro = new JMenuItem(new ToolsAction.EndRecordMacroAction(this));
        toolsMenu.add(endRecordMacro);
        endRecordMacro.setEnabled(false);
        playbackMacro = new JMenuItem(new ToolsAction.PlaybackMacroAction(this));
        toolsMenu.add(playbackMacro);
        playbackMacro.setEnabled(false);
        saveMacro = new JMenuItem(new ToolsAction.SaveMacroAction(this));
        toolsMenu.add(saveMacro);
        saveMacro.setEnabled(false);
        toolsMenu.addSeparator();
        addAvailableMacros(toolsMenu);

        JMenu helpMenu = new JMenu(new HelpAction());
        menuBar.add(helpMenu);
        JMenuItem helpAboutMenuItem = new JMenuItem(new HelpAction.AboutAction(this));
        helpMenu.add(helpAboutMenuItem);
    }
    
    private void addAvailableMacros(JMenu toolsMenu) {
        listMacros = new JMenu(new ToolsAction.ListMacroAction());
        toolsMenu.add(listMacros);
        updateMacroList();
    }
    
    private void updateMacroList() {
        listMacros.removeAll();
        File[] macroFileList = applicationPreferences.macroPath.listFiles((File pathname) -> {
            return pathname.getName().endsWith(".xml");
        });
        if (macroFileList.length > 0) {
            int item = 0;
            for (File macroFile : macroFileList) {
                 String name = macroFile.getName();
                 int index = name.indexOf(".xml");
                 if (index > -1) {
                     name = name.substring(0, index);
                 }
                 listMacros.add(new JMenuItem(new ToolsAction.RunSavedMacroAction(item, name, this)));
                 if (item > 7) {
                     item = -1;
                 } else if (item != -1) {
                     item++;
                 }
            }
        } else {
            JMenuItem emptyItem = new JMenuItem("(" + Translations.getString("JEdit.updateRecentDocuments.empty") + ")");
            listMacros.add(emptyItem);
            emptyItem.setEnabled(false);
        }
    }
    
    private void setupCtrlTab(JTabbedPane tabbedPane) {
        KeyStroke ctrlTab = KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK);
        KeyStroke ctrlShiftTab = KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK);

        // 1. Remove Ctrl+Tab and Ctrl+Shift+Tab from focus traversal keys
        Set<AWTKeyStroke> forwardKeys = new HashSet<>(tabbedPane.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS));
        forwardKeys.remove(ctrlTab);
        tabbedPane.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, forwardKeys);

        Set<AWTKeyStroke> backwardKeys = new HashSet<>(tabbedPane.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS));
        backwardKeys.remove(ctrlShiftTab);
        tabbedPane.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, backwardKeys);

        // 2. Bind the keystrokes to the JTabbedPane's WHEN_ANCESTOR_OF_FOCUSED_COMPONENT InputMap
        InputMap inputMap = tabbedPane.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        inputMap.put(ctrlTab, "navigateNextTab");
        inputMap.put(ctrlShiftTab, "navigatePreviousTab");

        // 3. Define the actions to cycle through tabs
        tabbedPane.getActionMap().put("navigateNextTab", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                int count = tabbedPane.getTabCount();
                if (count > 0) {
                    int next = (tabbedPane.getSelectedIndex() + 1) % count;
                    tabbedPane.setSelectedIndex(next);
                }
            }
        });

        tabbedPane.getActionMap().put("navigatePreviousTab", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                int count = tabbedPane.getTabCount();
                if (count > 0) {
                    int prev = (tabbedPane.getSelectedIndex() - 1 + count) % count;
                    tabbedPane.setSelectedIndex(prev);
                }
            }
        });
    }

    private void handleDocumentStartup(String... args) {
        new Thread(() -> {
            List<TextDocument> loadedDocuments = checkForOrphans();
            if (!loadedDocuments.isEmpty()) {
                for (TextDocument doc : loadedDocuments) {
                    doc.setOrphanDirty();
                    int index = tabbedPane.indexOfComponent(doc);
                    if (index > -1) {
                        TabComponent tabComponent = (TabComponent) tabbedPane.getTabComponentAt(index);
                        tabComponent.setName(doc.getTitle());
                    }
                }
            } else {
                if (args.length == 0) {
                    newDocument();
                } else {
                    for (String arg : args) {
                        loadFile(new File(arg));
                    }
                }
            }
        }, "Document Check").start();
    }
    
    private List<TextDocument> checkForOrphans() {
        List<TextDocument> loadedDocuments = new ArrayList<>();
        File tempFolder = new File(TEMP_FOLDER);
        File[] tempFiles = tempFolder.listFiles();
        if (tempFiles != null) {
            List<String> orphanFiles = new ArrayList<>();
            for (File tempFile : tempFiles) {
                if (tempFile.getAbsolutePath().endsWith(".new")) {
                    orphanFiles.add(tempFile.getAbsolutePath());
                }
            }
            if (!orphanFiles.isEmpty()) {
                handleOrphans(orphanFiles, loadedDocuments);
            }
        }
        
        return loadedDocuments;
    }

    private void handleOrphans(List<String> orphanFiles, List<TextDocument> loadedDocuments) {
        OrphanDialog dialog = new OrphanDialog(parent, orphanFiles);
        dialog.setVisible(true);
        List<String> selectedOrphans = dialog.getSelectedOrphans();
        for (String orphan : orphanFiles) {
            File orphanFile = new File(orphan);
            if (selectedOrphans.contains(orphan)) {
                newDocument();
                currentDocument.loadOrphanFile(orphanFile);
                loadedDocuments.add(currentDocument);
            }
            try {
                Files.delete(orphanFile.toPath());
            } catch (IOException e) {
                LOGGER.warn("Could not delete " + orphanFile.toString(), e);
            }
        }
    }
    
    private void updateRecentDocuments() {
        fileRecentDocuments.removeAll();
        List<String> recentDocuments = applicationPreferences.getRecentDocuments();
        if (!recentDocuments.isEmpty()) {
            int item = 0;
            for (String recentDocumentPath : recentDocuments) {
                fileRecentDocuments.add(new JMenuItem(new FileAction.FileRecentDocumentsAction.FileRecentDocumentsOpenDocumentAction(item, recentDocumentPath, this)));
                if (item > 7) {
                    item = -1;
                } else if (item != -1) {
                    item++;
                }
            }
            fileRecentDocuments.validate();
        } else {
            JMenuItem emptyItem = new JMenuItem("(" + Translations.getString("JEdit.updateRecentDocuments.empty") + ")");
            fileRecentDocuments.add(emptyItem);
            emptyItem.setEnabled(false);
        }
    }
    
    private void createStatusBar() {
        Font statusBarFont = new Font("Consolas", Font.PLAIN, 14);
        mainStatusBarPanel = new JPanel(new BorderLayout(0, 0));
        setStausBorder(mainStatusBarPanel);
        JPanel statusBarPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        mainStatusBarPanel.add(statusBarPanel, BorderLayout.WEST);
        JPanel positionPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(positionPanel);
        setStausBorder(positionPanel);
        positionLabel = new JLabel("");
        positionPanel.add(positionLabel, BorderLayout.WEST);
        positionLabel.setFont(statusBarFont);
        
        JPanel capsLockPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(capsLockPanel);
        setStausBorder(capsLockPanel);
        capsLockLabel = new JLabel("");
        capsLockPanel.add(capsLockLabel, BorderLayout.WEST);
        capsLockLabel.setFont(statusBarFont);
        
        JPanel insertPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(insertPanel);
        setStausBorder(insertPanel);
        insertLabel = new JLabel("");
        insertPanel.add(insertLabel, BorderLayout.WEST);
        insertLabel.setFont(statusBarFont);
        
        JPanel readOnlyPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(readOnlyPanel);
        setStausBorder(readOnlyPanel);
        readOnlyLabel = new JLabel("");
        readOnlyPanel.add(readOnlyLabel, BorderLayout.WEST);
        readOnlyLabel.setFont(statusBarFont);
        
        JPanel encodingPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(encodingPanel);
        setStausBorder(encodingPanel);
        encodingLabel = new JLabel("");
        encodingPanel.add(encodingLabel, BorderLayout.WEST);
        encodingLabel.setFont(statusBarFont);

        JPanel languagePanel = new JPanel(new BorderLayout());
        statusBarPanel.add(languagePanel);
        setStausBorder(languagePanel);
        languageLabel = new JLabel("");
        languagePanel.add(languageLabel, BorderLayout.WEST);
        languageLabel.setFont(statusBarFont);

        JPanel macroRecordPanel = new JPanel(new BorderLayout());
        statusBarPanel.add(macroRecordPanel);
        setStausBorder(macroRecordPanel);
        macroRecordLabel = new JLabel("");
        macroRecordPanel.add(macroRecordLabel, BorderLayout.WEST);
        macroRecordLabel.setFont(statusBarFont);

        JPanel filePathPanel = new JPanel(new BorderLayout());
        mainStatusBarPanel.add(filePathPanel, BorderLayout.CENTER);
        setStausBorder(filePathPanel);
        filePathLabel = new JLabel("");
        filePathPanel.add(filePathLabel, BorderLayout.WEST);
        filePathLabel.setFont(statusBarFont);

        editorPanel.add(mainStatusBarPanel, BorderLayout.SOUTH);
        
        mainStatusBarPanel.setVisible(applicationPreferences.isShowStatusBar());
    }

    private void setStausBorder(JPanel panel) {
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEtchedBorder(EtchedBorder.RAISED), 
                BorderFactory.createEmptyBorder(1, 3, 1, 3)));
    }

    /**
     * @param position
     */
    public void updateStatusBar(String position) {
        SwingUtilities.invokeLater(() -> {
            if (currentDocument != null) {
                editUndoMenuItem.setEnabled(currentDocument.canUndo());
                editRedoMenuItem.setEnabled(currentDocument.canRedo());
                insertMode = currentDocument.isInsertMode();
                if (position != null) {
                    updateCursorLocation(position);
                }
                updateCapsLock();
                updateInsertMode();
                updateReadOnly();
                updateEncoding();
                updateLanguage();
                updateMacroRecord();
                updateFilePath();
            }
        });
    }
    
    private void updateCursorLocation(String position) {
        positionLabel.setText(position);
        positionLabel.setToolTipText("Cursor is located at " + position);
    }
    
    private void updateCapsLock() {
        if (Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_CAPS_LOCK)) {
            capsLockLabel.setForeground(Color.BLACK);
            capsLockLabel.setText(Translations.getString("JEdit.updateCapsLock.capson"));
        } else {
            capsLockLabel.setForeground(Color.LIGHT_GRAY);
            capsLockLabel.setText(Translations.getString("JEdit.updateCapsLock.capsoff"));
        }
    }
    
    private void updateInsertMode() {
        currentDocument.setInsertMode(insertMode);
        if (insertMode) {
            insertLabel.setForeground(Color.LIGHT_GRAY);
            insertLabel.setText(Translations.getString("JEdit.updateInsertMode.ins"));
            insertLabel.setToolTipText("Using insert mode.");
        } else {
            insertLabel.setForeground(Color.BLACK);
            insertLabel.setText(Translations.getString("JEdit.updateInsertMode.ovr"));
            insertLabel.setToolTipText("Using overwrite mode.");
        }
    }

    private void updateReadOnly() {
        if (currentDocument.isReadOnly()) {
            readOnlyLabel.setForeground(Color.BLACK);
            readOnlyLabel.setText(Translations.getString("JEdit.updateReadOnly.readonly"));
            readOnlyLabel.setToolTipText("Document is read only. Edits cannot be saved.");
        } else {
            readOnlyLabel.setForeground(Color.LIGHT_GRAY);
            readOnlyLabel.setText(Translations.getString("JEdit.updateReadOnly.readwrite"));
            readOnlyLabel.setToolTipText("Document is read/write. Edits can be saved.");
        }
    }
    
    private void updateEncoding() {
        if (currentDocument != null && currentDocument.getCharset() != null) {
            encodingLabel.setText(currentDocument.getCharset().displayName());
            encodingLabel.setToolTipText("File encoding is " + currentDocument.getCharset().displayName());
        }
    }
    
    private void updateLanguage() {
        if (currentDocument != null && currentDocument.getLanguageInfo() != null) {
            languageLabel.setText(currentDocument.getLanguageInfo().getName());
            languageLabel.setToolTipText("Detected language of the document.");
        }
    }

    private void updateMacroRecord() {
        macroRecordLabel.setText(RTextArea.isRecordingMacro() ? "REC" : "OFF");
        if (RTextArea.isRecordingMacro()) {
            macroRecordLabel.setForeground(Color.RED);
            macroRecordLabel.setToolTipText("A macro is currently recording.");
        } else {
            macroRecordLabel.setForeground(Color.BLACK);
            macroRecordLabel.setToolTipText("The macro recorder is off.");
        }
    }

    private void updateFilePath() {
        if (currentDocument != null) {
            String path = currentDocument.getFilePath() + ApplicationPreferences.FILE_PATH_SEPARATOR;
            filePathLabel.setText(path + currentDocument.getFileName());
            filePathLabel.setToolTipText(path + currentDocument.getFileName());
        }
    }

    /**
     * @param findTerm the findTerm to set
     */
    public void setFindTerm(String findTerm) {
        this.findTerm = findTerm;
    }

    /**
     * @param replaceTerm the replaceTerm to set
     */
    public void setReplaceTerm(String replaceTerm) {
        this.replaceTerm = replaceTerm;
    }

    /**
     * @param useRegex the useRegex to set
     */
    public void setUseRegex(boolean useRegex) {
        this.useRegex = useRegex;
    }

    /**
     * @param matchCase the matchCase to set
     */
    public void setMatchCase(boolean matchCase) {
        this.matchCase = matchCase;
    }

    /**
     * @param wholeWord the wholeWord to set
     */
    public void setWholeWord(boolean wholeWord) {
        this.wholeWord = wholeWord;
    }

    /**
     * @return the insertMode
     */
    public boolean isInsertMode() {
        return insertMode;
    }

    /**
     * @param insertMode the insertMode to set
     */
    public void setInsertMode(boolean insertMode) {
        this.insertMode = insertMode;
    }

    /**
     * @param findDownDirection the findDownDirection to set
     */
    public void setFindDownDirection(boolean findDownDirection) {
        this.findDownDirection = findDownDirection;
    }

    /**
     * Undo the last text input
     */
    public void undo() {
        SwingUtilities.invokeLater(() -> currentDocument.undo() );
    }
    
    /**
     * Redo the last text input
     */
    public void redo() {
        SwingUtilities.invokeLater(() -> currentDocument.redo() );
    }
    
    /**
     * Cut the selected text and place it in the system clipboard
     */
    public void cut() {
        SwingUtilities.invokeLater(() -> currentDocument.cut() );
    }
    
    /**
     * Copy the selected text and place it in the system clipboard
     */
    public void copy() {
        SwingUtilities.invokeLater(() -> currentDocument.copy() );
    }
    
    /**
     * Take contents of the system clipboard, if it is text, and place it at the cursor.
     */
    public void paste() {
        Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        DataFlavor[] flavors = clipboard.getAvailableDataFlavors();
        for (DataFlavor flavor : flavors) {
            if (flavor.isFlavorTextType() && flavor.isMimeTypeSerializedObject()) {
                SwingUtilities.invokeLater(() -> currentDocument.performPaste(flavor, clipboard) );
            }
        }
    }
    
    /**
     * Display a dialog for the user to search the text for something
     */
    public void find() {
        MEdit self = this;
        SwingUtilities.invokeLater(() -> {
            SearchDialog dialog = new SearchDialog(parent, self, false);
            dialog.setVisible(true);
        });
    }
    
    /**
     * Remove search marks from current document
     */
    public void removeSearchMarks() {
        currentDocument.removeSearchMarks();
    }
    
    /**
     * Due to nesting issues this method does not use SwingUtilities.invokeLater.
     * Calling methods should wrap any calls to this method in SwingUtilities.invokeLater to make sure it runs on the EDT
     */
    public void findNext() {
        if (findTerm != null && !findTerm.isEmpty()) {
            currentDocument.findNext(findTerm, matchCase, useRegex, wholeWord, findDownDirection);
        } else {
            find();
        }
    }

    /**
     * 
     */
    public void replace() {
        MEdit self = this;
        SwingUtilities.invokeLater(() -> {
            SearchDialog dialog = new SearchDialog(parent, self, true);
            dialog.setVisible(true);
        });
    }
    
    /**
     * 
     */
    public void performReplace() {
        SwingUtilities.invokeLater(() -> currentDocument.performReplace(findTerm, replaceTerm, matchCase, useRegex, wholeWord) );
    }
    
    /**
     * 
     */
    public void replaceAll() {
        SwingUtilities.invokeLater(() -> currentDocument.replaceAll(findTerm, replaceTerm, matchCase, useRegex, wholeWord) );
    }
    
    /**
     * @return the selected text from the active tab
     */
    public String getSelectedText() {
        return currentDocument.getSelectedText();
    }
    
    /**
     * Place the cursor on the beginning of the line number select by the user.
     */
    public void goTo() {
        SwingUtilities.invokeLater(() -> currentDocument.goTo(parent) );
    }

    /**
     * Selects all text in the JTextArea.
     */
    public void selectAll() {
        SwingUtilities.invokeLater(() -> currentDocument.selectAll() );
    }

    /**
     * Create a new document while checking to see if the current document is saved.
     */
    public void newDocument() {
        TextDocument doc = new TextDocument(this, newDocumentCounter++);
        currentDocument = doc;
        addDocumentToTabs(doc);
    }
    
    private void addDocumentToTabs(TextDocument doc) {
        addingTab = true;
        try {
            tabbedPane.addTab(null, doc);
            TabComponent tabComponent = new TabComponent(this, doc.getTitle());
            tabbedPane.setTabComponentAt(tabbedPane.indexOfComponent(doc), tabComponent);
            tabbedPane.setSelectedComponent(doc);
        } finally {
            addingTab = false;
        }
        SwingUtilities.invokeLater(this::showSelectedDocument);
    }

    private void showSelectedDocument() {
        if (tabbedPane.getSelectedComponent() instanceof TextDocument doc) {  // Java 16+
            currentDocument = doc;
            setTitle();
            doc.shown();
        }
    }
    
    /**
     * @param filePath
     */
    public void openRecentDocument(String filePath) {
        loadFile(new File(filePath));
    }
    
    private boolean isDocumentOpen(String filePath) {
        boolean found = false;

        if (tabbedPane.getTabCount() > 0) {
            for (int i=0;i<tabbedPane.getTabCount();i++) {
                TextDocument doc = (TextDocument) tabbedPane.getComponentAt(i);
                if (filePath.equals(doc.getFullFilePath())) {
                    tabbedPane.setSelectedComponent(doc);
                    found = true;
                    break;
                }
            }
        }
        
        return found;
    }

    /**
     * Show a file dialog and load the selected file.
     */
    public void load() {
        String filePath = applicationPreferences.getCurrentFilePath();
        JFileChooser fileChooser = new JFileChooser(filePath);
        fileChooser.setMultiSelectionEnabled(true);
        if (fileChooser.showOpenDialog(editorPanel) == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            for (File selectedFile : selectedFiles) {
                loadFile(selectedFile);
            }
        }
    }
    
    private void loadFile(File selectedFile) {
        if (!isDocumentOpen(selectedFile.getAbsolutePath().replace("\\", "/"))) {
            boolean removeInitialNewDoc = false;
            if (tabbedPane.getTabCount() == 1 && Pattern.matches("new \\d+", currentDocument.getTitle()) && !currentDocument.isDirty()) {
                removeInitialNewDoc = true;
            }
            TextDocument doc = new TextDocument(this, selectedFile);
            addDocumentToTabs(doc);
            applicationPreferences.setCurrentFilePath(doc.getFilePath());
            applicationPreferences.addDocument(doc.getFullFilePath());
            updateRecentDocuments();
            if (removeInitialNewDoc) {
                tabbedPane.removeTabAt(0);
            }
        }
    }
    
    /**
     * Save an existing document. If there is no existing document then call saveAs.
     * If a call to saveAs is made and the user cancels during the file save dialog 
     * then false will be returned.
     * 
     * @return true if the save was not interrupted, false otherwise
     */
    public boolean save() {
        boolean saved = currentDocument.save();

        if (saved) {
            applicationPreferences.addDocument(currentDocument.getFullFilePath());
            updateRecentDocuments();
            setTitle();
        }
        
        return saved;
    }
    
    /**
     * Display a dialog to the user asking for a location and name of the file
     * to save. If the user cancels the dialog then return false.
     * 
     * @return false if the user cancels the file save dialog, true otherwise
     */
    public boolean saveAs() {
        boolean saved = currentDocument.saveAs();
        
        if (saved) {
            applicationPreferences.addDocument(currentDocument.getFullFilePath());
            updateRecentDocuments();
            setTitle();
        }
        
        return saved;
    }
    
    /**
     * 
     */
    public void saveAll() {
        TextDocument tempDocument = currentDocument;
        for (int i=0;i<tabbedPane.getTabCount();i++) {
            currentDocument = ((TextDocument) tabbedPane.getComponentAt(i));
            save();
        }
        currentDocument = tempDocument;
    }
    
    /**
     * 
     */
    public void reload() {
        currentDocument.reload();
    }

    /**
     * @param tabComponent
     */
    public void closeTab(TabComponent tabComponent) {
        int index = tabbedPane.indexOfTabComponent(tabComponent);
        if (index > -1) {
            TextDocument doc = (TextDocument) tabbedPane.getComponentAt(index);
            if (doc.requestClose(tabbedPane.getTabCount() == 1)) {
                tabbedPane.removeTabAt(index);
                if (tabbedPane.getTabCount() == 0) {
                    newDocument();
                }
            }
        }
    }
    
    /**
     * @return the parentFrame
     */
    public JFrame getParentFrame() {
        return parent;
    }

    /**
     * Update the main title with the currently selected tab.
     */
    public void setTitle() {
        final TextDocument document = currentDocument;
        
        SwingUtilities.invokeLater(() -> {
            if (!addingTab && document != null) {
                parent.setTitle(document.getTitle() + " - " + APPLICATION_TITLE);
                int index = tabbedPane.indexOfComponent(document);
                if (index > -1) {
                    TabComponent tabComponent = (TabComponent) tabbedPane.getTabComponentAt(index);
                    tabComponent.setName(document.getTitle());
                }
            }
        });
    }

    /**
     * Toggle word wrapping
     */
    public void wordWrap() {
        SwingUtilities.invokeLater(() -> { 
            formatWordWrap.setSelected(applicationPreferences.isWordWrap());
            formatWordWrap.repaint();
            for (int i=0;i<tabbedPane.getTabCount();i++) {
                ((TextDocument) tabbedPane.getComponentAt(i)).wordWrap();
            }
        } );
    }

    /**
     * @param languageInfo
     */
    public void setLanguage(LanguageInfo languageInfo) {
        currentDocument.setLanguageInfo(languageInfo);
    }
    
    /**
     * @param charset
     */
    public void setCharset(Charset charset) {
        currentDocument.setCharset(charset);
    }

    /**
     * 
     */
    public void uppercase() {
        currentDocument.uppercase();
    }
    
    /**
     * 
     */
    public void lowercase() {
        currentDocument.lowercase();
    }

    /**
     * 
     */
    public void about() {
        SwingUtilities.invokeLater(() -> {
            AboutDialog aboutDialog = new AboutDialog(parent);
            aboutDialog.setVisible(true);
        });
    }

    /**
     * Show the user the page setup dialog and store the users settings.
     */
    public void pageSetup() {
        if (printRequestAttributeSet == null) {
            printRequestAttributeSet = new HashPrintRequestAttributeSet();
        }
        PrinterJob.getPrinterJob().pageDialog(printRequestAttributeSet);
    }

    /**
     * Perform the printing request.
     */
    public void doPrint() {
        try {
            if (printRequestAttributeSet == null) {
                printRequestAttributeSet = new HashPrintRequestAttributeSet();
            }
            currentDocument.doPrint(printRequestAttributeSet);
        } catch (Exception e) {
            LOGGER.error("An error occurred trying to print {}/{}", currentDocument.getFilePath(), currentDocument.getFileName(), e);
        }
    }

    /**
     * 
     */
    public void help() {
        //TODO implement
    }

    /**
     * 
     */
    public void editStyles() {
        new ThemeDialog(parent).setVisible(true);
        for (int i=0;i<tabbedPane.getTabCount();i++) {
            ((TextDocument) tabbedPane.getComponentAt(i)).reloadTheme();
        }
    }
    
    /**
     * 
     */
    public void editConfiguration() {
        ConfigurationDialog configurationDialog = new ConfigurationDialog(parent);
        configurationDialog.setVisible(true);
        if (configurationDialog.isSaveTriggered()) {
            SwingUtilities.invokeLater(() -> {
                for (int i=0;i<tabbedPane.getTabCount();i++) {
                    ((TextDocument) tabbedPane.getComponentAt(i)).updateConfiguration();
                }
                mainStatusBarPanel.setVisible(applicationPreferences.isShowStatusBar());
            });
        }
    }
    
    /**
     * 
     */
    public void toggleDarkMode() {
        applicationPreferences.setDarkMode(!applicationPreferences.isDarkMode());
        ModernLookAndFeel.install(applicationPreferences.isDarkMode() ? ModernLookAndFeel.Theme.DARK : ModernLookAndFeel.Theme.LIGHT);
        ((PreferencesAction.DarkLightAction) darkLightMenuItem.getAction()).update();
        SwingUtilities.updateComponentTreeUI(parent);
        for (int i=0;i<tabbedPane.getTabCount();i++) {
            final int index = i;
            SwingUtilities.invokeLater(() -> {
                TabComponent tabComponent = (TabComponent) tabbedPane.getTabComponentAt(index);
                tabComponent.updateAfterTheme();
                TextDocument textDocument = (TextDocument) tabbedPane.getComponentAt(index);
                textDocument.updateAfterTheme();
            });
        }
        SwingUtilities.invokeLater(() -> {
            toolbar.removeAll();
            createToolBar();
            createMenus();
        });
    }

    /**
     * 
     */
    public void beginRecordMacro() {
        SwingUtilities.invokeLater(() -> {
            beginRecordMacro.setEnabled(false);
            endRecordMacro.setEnabled(true);
            playbackMacro.setEnabled(false);
            RTextArea.beginRecordingMacro();
            updateStatusBar(null);
        });
    }

    /**
     * 
     */
    public void endRecordMacro() {
        SwingUtilities.invokeLater(() -> {
            RTextArea.endRecordingMacro();
            beginRecordMacro.setEnabled(true);
            endRecordMacro.setEnabled(false);
            playbackMacro.setEnabled(true);
            saveMacro.setEnabled(true);
            updateStatusBar(null);
        });
    }
    
    /**
     * 
     */
    public void playbackCurrentMacro() {
        SwingUtilities.invokeLater(currentDocument::playbackLastMacro);
    }
    
    /**
     * 
     */
    public void saveCurrentMacro() {
        SaveMacroDialog dialog = new SaveMacroDialog(getParentFrame());
        dialog.setVisible(true);
        if (dialog.isSave()) {
            Macro macro = RTextArea.getCurrentMacro();
            macro.setName(dialog.getName());
            File macroFile = applicationPreferences.macroPath.toPath().resolve(macro.getName() + ".xml").toFile();
            try {
                macro.saveToFile(macroFile);
                updateMacroList();
            } catch (IOException e) {
                LOGGER.error("Could not save macro to " + macroFile.getAbsolutePath(), e);
            }
        }
    }
    
    /**
     * @param name
     */
    public void runMacro(String name) {
        try {
            Macro macro = new Macro(applicationPreferences.macroPath.toPath().resolve(name + ".xml").toFile());
            RSyntaxTextArea.loadMacro(macro);
            playbackCurrentMacro();
        } catch (IOException e) {
            LOGGER.error("Could not load macro: " + name, e);
        }
    }

    /**
     * Exit while saving prefrenecs and checking if save is required.
     */
    public void exit() {
        boolean doExit = true;
        for (int i=tabbedPane.getTabCount() - 1;i>=0;i--) {
            TextDocument doc = (TextDocument) tabbedPane.getComponentAt(i);
            if (!doc.requestClose(i == 0)) {
                doExit = false;
            }
        }
        
        if (doExit) {
            try { serverSocket.close(); } catch (IOException e) {}
            applicationPreferences.savePrefs(parent);
            System.exit(0);
        }
    }
    
    private void startServer() throws IOException {
        serverSocket = new ServerSocket(SERVER_PORT, 0, InetAddress.getLoopbackAddress());
        
        new Thread(() -> {
            Socket socket = null;
            Reader in = null;
            try {
                while (!serverSocket.isClosed()) {
                    socket = serverSocket.accept();
                    in = new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8);
                    char[] buffer = new char[65536];
                    int read = -1;
                    StringBuilder content = new StringBuilder();
                    while ((read = in.read(buffer)) > -1) {
                        content.append(buffer, 0, read);
                    }
                    in.close();
                    socket.close();
                    String fileList = content.toString();
                    int count = 0;
                    //Count is not needed. It is used to send a zero so the app can be focused.
                    Pattern p = Pattern.compile("^(\\{(\\d+)\\})");
                    Matcher m = p.matcher(fileList);
                    if (m.find()) {
                        String wholePart = m.group(1);
                        count = Integer.parseInt(m.group(2));
                        fileList = fileList.substring(wholePart.length());
                    }
                    if (count > 0) {
                        String[] files = fileList.split(",");
                        for (String arg : files) {
                            loadFile(new File(arg));
                        }
                    }
                    SwingUtilities.invokeLater(() -> {
                        if (!parent.isVisible()) {
                            parent.setVisible(true);
                        }
                        int state = parent.getExtendedState();
                        if ((state & Frame.ICONIFIED) != 0) {
                            parent.setExtendedState(state & ~Frame.ICONIFIED);
                        }
                        parent.setAlwaysOnTop(true);
                        parent.toFront();
                        parent.requestFocus();
                        parent.setAlwaysOnTop(false);                        
                    });
                }
            } catch (IOException e) {
                LOGGER.error("Server has failed.", e);
            } finally {
                if (in != null) { try { in.close(); } catch (IOException e) {} }
                if (socket != null) { try { socket.close(); } catch (IOException e) {} }
                try { serverSocket.close(); } catch (IOException e) {}
            }
        }, "Server").start();
    }
    
    private void sendFiles(String... args) {
        Writer out = null;
        try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), SERVER_PORT)) {
            int size = args.length;
            StringBuilder builder = new StringBuilder("{" + size + "}");
            boolean first = true;
            if (size > 0) {
                for (String arg : args) {
                    if (!first) {
                        builder.append(",");
                    } else {
                        first = false;
                    }
                    builder.append(arg.replace("\\", "/"));
                }
            }
            out = new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8);
            out.write(builder.toString());
            out.close();
        } catch (IOException e) {
            LOGGER.error("Could not connect to send selected files {}", args, e);
        } finally {
            try { out.close(); } catch (IOException e) {}
        }
    }
    
    @Override
    public void windowOpened(WindowEvent e) {
        if (currentDocument != null) {
            currentDocument.shown();
        }
    }

    @Override
    public void windowClosing(WindowEvent e) {
        exit();
    }

    @Override
    public void windowClosed(WindowEvent e) {
        /** not used */
    }

    @Override
    public void windowIconified(WindowEvent e)  {
        /** not used */
    }

    @Override
    public void windowDeiconified(WindowEvent e)  {
        /** not used */
    }

    @Override
    public void windowActivated(WindowEvent e)  {
        /** not used */
    }

    @Override
    public void windowDeactivated(WindowEvent e)  {
        /** not used */
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_CAPS_LOCK) {
            updateCapsLock();
        } else if (keyCode == KeyEvent.VK_INSERT && !insertPressed) {
            insertPressed = true;
            insertMode = !insertMode;
            updateInsertMode();
        } else if (keyCode == KeyEvent.VK_W && e.getModifiersEx() == InputEvent.CTRL_DOWN_MASK && !closeTabKeyPressed) {
            closeTabKeyPressed = true;
            boolean lastTab = tabbedPane.getTabCount() == 1;
            if (currentDocument.requestClose(lastTab)) {
                int index = tabbedPane.indexOfComponent(currentDocument);
                if (index > -1) {
                    tabbedPane.remove(index);
                    if (lastTab) {
                        newDocument();
                    }
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_INSERT) {
            insertPressed = false;
        } else if (keyCode == KeyEvent.VK_W && closeTabKeyPressed) {
            closeTabKeyPressed = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e)  {
        /** not used */
    }
    
    /**
     * @param args
     */
    public static void main(String... args) {
        String[] fontFiles = {
                "/fonts/Hack-Bold.ttf",
                "/fonts/Hack-BoldItalic.ttf",
                "/fonts/Hack-Italic.ttf",
                "/fonts/Hack-Regular.ttf"
        };

        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

        for (String path : fontFiles) {
            try {
                // Use Font.TRUETYPE_FONT for both .ttf and .otf files
                Font font = Font.createFont(Font.TRUETYPE_FONT, MEdit.class.getResourceAsStream(path));
                ge.registerFont(font);
            } catch (Exception e) {
                LOGGER.error("An error occurred trying to load font {}", path, e);
            }
        }
        if (System.getProperty("os.name").toLowerCase().contains("mac")) {
            try {
                // Make the application look native.
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                // System look and feel is always present.
            }
        } else {
            ModernLookAndFeel.install(ApplicationPreferences.getInstance().isDarkMode() ? ModernLookAndFeel.Theme.DARK : ModernLookAndFeel.Theme.LIGHT);
        }
        JFrame f = new JFrame(MEdit.APPLICATION_TITLE);
        MEdit mEdit = new MEdit(f);
        try {
            mEdit.startServer();
            mEdit.initGui(args);
            SwingUtilities.invokeLater(() -> f.setVisible(true));
        } catch (IOException e) {
            LOGGER.warn("Instance already running.", e);
            LOGGER.info("Sending files...\n" + Arrays.asList(args));
            mEdit.sendFiles(args);
        }
    }
}
