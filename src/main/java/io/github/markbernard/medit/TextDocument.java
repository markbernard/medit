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
import java.awt.Font;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardWatchEventKinds;
import java.nio.file.WatchEvent;
import java.nio.file.WatchKey;
import java.nio.file.WatchService;
import java.nio.file.attribute.FileTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

import javax.print.attribute.PrintRequestAttributeSet;
import javax.swing.Action;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.event.CaretEvent;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.TextAction;
import javax.swing.text.Utilities;

import org.apache.commons.io.FileUtils;
import org.apache.tika.detect.DefaultEncodingDetector;
import org.apache.tika.detect.EncodingDetector;
import org.apache.tika.detect.EncodingResult;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.parser.ParseContext;
import org.fife.ui.rsyntaxtextarea.RSyntaxTextArea;
import org.fife.ui.rsyntaxtextarea.SyntaxConstants;
import org.fife.ui.rsyntaxtextarea.Theme;
import org.fife.ui.rtextarea.Gutter;
import org.fife.ui.rtextarea.GutterIconInfo;
import org.fife.ui.rtextarea.RTextScrollPane;
import org.fife.ui.rtextarea.RUndoManager;
import org.fife.ui.rtextarea.SearchContext;
import org.fife.ui.rtextarea.SearchEngine;
import org.fife.ui.rtextarea.TextMode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.markbernard.medit.action.EditAction;
import io.github.markbernard.medit.dialog.DifferenceDialog;
import io.github.markbernard.medit.dialog.EncodingDialog;
import io.github.markbernard.medit.dialog.GoToDialog;
import io.github.markbernard.medit.theme.ThemeManager;

import static io.github.markbernard.medit.ApplicationPreferences.FILE_PATH_SEPARATOR;
import static io.github.markbernard.medit.ApplicationPreferences.NEW_LINE_CHAR;
import static io.github.markbernard.medit.ApplicationPreferences.TEMP_FOLDER;

/**
 * @author Mark Bernard
 */
public class TextDocument extends JPanel implements DocumentListener, KeyListener, FocusListener {
    private static final long serialVersionUID = -6937922244390572212L;
    private static final Logger LOGGER = LoggerFactory.getLogger(TextDocument.class);
    private static final long BACKUP_INTERVAL = 1000l * 60l * 5l; //5 minutes
    private final transient Object fileAccessLock = new Object();
    
    private final transient MEdit mEdit;
    private MyRSyntaxTextArea syntaxTextArea;
    private RTextScrollPane textScrollPane;
    private transient LanguageInfo languageInfo;

    private String newFileName = "";
    private String fileName;
    private String filePath = "";
    private boolean dirty;
    private boolean readOnly;
    private RUndoManager undoManager;
    private transient Charset charset;
    private StringBuilder contentBuffer;
    private FileTime fileTime;
    private long fileLength;
    private boolean checkForFileChanges;
    private Thread watchDogThread;
    private boolean backupAlive;
    private final Object threadLock = new Object();
    private Thread backupThread;
    private long nextBackupTime;
    private boolean saving;
    private File backupFile;

    private final transient ApplicationPreferences applicationPreferences = ApplicationPreferences.getInstance();
    
    /**
     * @param mEdit 
     * @param documentNumber Number to place beside new in the new file name.
     */
    public TextDocument(MEdit mEdit, int documentNumber) {
        checkForFileChanges = false;
        backupAlive = true;
        saving = false;
        this.mEdit = mEdit;
        newFileName = "new " + documentNumber;
        fileName = newFileName;
        charset = StandardCharsets.UTF_8;
        contentBuffer = new StringBuilder();
        backupMonitor();
        createGui();
        setLanguageInfo(DocumentFormatType.determineFormatFromFile(""));
        watchDog();
        enableMacroActions();
    }

    /**
     * @param mEdit 
     * @param file Full path to the file
     */
    public TextDocument(MEdit mEdit, File file) {
        checkForFileChanges = true;
        backupAlive = true;
        saving = false;
        this.mEdit = mEdit;
        contentBuffer = new StringBuilder();
        parseFileName(file.getAbsolutePath().replace("\\", "/"));
        backupMonitor();
        createGui();
        SwingUtilities.invokeLater(() -> loadFile(file) );
        watchDog();
        enableMacroActions();
    }
    
    private void createGui() {
        setLayout(new BorderLayout());
        syntaxTextArea = new MyRSyntaxTextArea();
        syntaxTextArea.setSyntaxEditingStyle(SyntaxConstants.SYNTAX_STYLE_NONE);
        textScrollPane = new RTextScrollPane(syntaxTextArea);
        textScrollPane.setLineNumbersEnabled(applicationPreferences.isEnableLineNumbers());
        add(textScrollPane, BorderLayout.CENTER);
        syntaxTextArea.addCaretListener((CaretEvent e) -> updateStatusBar(e.getDot()) );
        syntaxTextArea.addKeyListener(mEdit);
        syntaxTextArea.addKeyListener(this);
        undoManager = syntaxTextArea.getUndoManager();
        syntaxTextArea.setFont(applicationPreferences.getCurrentFont());
        removeKeyStrokes(syntaxTextArea);
        updateStatusBar(syntaxTextArea.getCaretPosition());
        syntaxTextArea.setTabsEmulated(applicationPreferences.isSpacesInsteadOfTabs());
        syntaxTextArea.setTabSize(applicationPreferences.getTabSize());
        syntaxTextArea.setLineWrap(applicationPreferences.isWordWrap());
        updateAfterTheme();
        textScrollPane.setIconRowHeaderEnabled(true);
        disableCtrlTab(syntaxTextArea);
        syntaxTextArea.addFocusListener(this);
        syntaxTextArea.getDocument().addDocumentListener(this);
        dirty = false;
    }

    /**
     * If a theme switch occurs while MEdit is running this needs to be called again.
     */
    public void updateAfterTheme() {
        GutterIconInfo[] infoList = textScrollPane.getGutter().getBookmarks();
        Gutter gutter = textScrollPane.getGutter();
        gutter.setBookmarkIcon(new IconGenerator("/icons/" + (applicationPreferences.isDarkMode() ? "dark" : "light") + "/16x16/bookmark.png").loadIcon());
        gutter.setBookmarkingEnabled(true);
        for (GutterIconInfo info : infoList) {
            try {
                int offset = info.getMarkedOffset();
                int line = syntaxTextArea.getLineOfOffset(offset);
                gutter.toggleBookmark(line);
            } catch (BadLocationException e) {
                /* should not happen as i am getting locations that already exist */
            }
        }
    }
    
    private void disableCtrlTab(JComponent component) {
        // 1. Remove Ctrl+Tab from Forward Traversal Keys
        Set<AWTKeyStroke> forwardKeys = new HashSet<>(
            component.getFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS)
        );
        forwardKeys.remove(KeyStroke.getKeyStroke(KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK));
        component.setFocusTraversalKeys(KeyboardFocusManager.FORWARD_TRAVERSAL_KEYS, forwardKeys);

        // 2. Remove Ctrl+Shift+Tab from Backward Traversal Keys
        Set<AWTKeyStroke> backwardKeys = new HashSet<>(
            component.getFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS)
        );
        backwardKeys.remove(KeyStroke.getKeyStroke(
            KeyEvent.VK_TAB, InputEvent.CTRL_DOWN_MASK | InputEvent.SHIFT_DOWN_MASK
        ));
        component.setFocusTraversalKeys(KeyboardFocusManager.BACKWARD_TRAVERSAL_KEYS, backwardKeys);
    }
    
    /**
     * @return The title for this document.
     */
    public String getTitle() {
        return (dirty ? "*" : "") + fileName;
    }

    /**
     * Cut the selected text and place it in the system clipboard
     */
    public void cut() {
        int start = syntaxTextArea.getSelectionStart();
        syntaxTextArea.cut();
        syntaxTextArea.setSelectionStart(start);
        syntaxTextArea.setSelectionEnd(start);
    }

    /**
     * Copy the selected text and place it in the system clipboard
     */
    public void copy() {
        syntaxTextArea.copy();
    }

    /**
     * @param flavor
     * @param clipboard
     */
    public void performPaste(DataFlavor flavor, Clipboard clipboard) {
        try {
            String data = (String) clipboard.getData(flavor);
            int start = syntaxTextArea.getSelectionStart();
            int end = syntaxTextArea.getSelectionEnd();
            int length = end - start;
            Document doc = syntaxTextArea.getDocument();
            doPaste(length, doc,start, data);
        } catch (UnsupportedFlavorException | IOException e) {
            // generally this should not happen since we checked before hand if the flavor passed in was available.
            //if a mistake occurs we can still try standard paste
            syntaxTextArea.paste();
        }
    }

    private void doPaste(int length, Document doc, int start, String data) {
        try {
            if (length > 0) {
                doc.remove(start, length);
            }
            doc.insertString(start, data, null);
            int location = start + data.length();
            syntaxTextArea.setSelectionStart(location);
            syntaxTextArea.setSelectionEnd(location);
        } catch (BadLocationException e) {
            //looks like there is nothing to remove
            //if a mistake occurs we can still try standard paste
            syntaxTextArea.paste();
        }
    }

    /**
     * @param findTerm
     * @param matchCase
     * @param useRegex 
     * @param wholeWord 
     * @param findDownDirection
     */
    public void findNext(String findTerm, boolean matchCase, boolean useRegex, boolean wholeWord, boolean findDownDirection) {
        SearchContext searchContext = new SearchContext();
        searchContext.setMatchCase(matchCase);
        searchContext.setSearchFor(findTerm);
        searchContext.setRegularExpression(useRegex);
        searchContext.setSearchForward(findDownDirection);
        searchContext.setWholeWord(wholeWord);
        SearchEngine.find(syntaxTextArea, searchContext);
    }
    
    /**
     * @param findTerm
     * @param replaceTerm
     * @param matchCase
     * @param useRegex 
     * @param wholeWord 
     */
    public void performReplace(String findTerm, String replaceTerm, boolean matchCase, boolean useRegex, boolean wholeWord) {
        SearchContext searchContext = new SearchContext();
        searchContext.setMatchCase(matchCase);
        searchContext.setSearchFor(findTerm);
        searchContext.setRegularExpression(useRegex);
        searchContext.setSearchForward(true);
        searchContext.setWholeWord(wholeWord);
        searchContext.setReplaceWith(replaceTerm);
        SearchEngine.replace(syntaxTextArea, searchContext);
    }

    /**
     * @param findTerm
     * @param replaceTerm
     * @param matchCase
     * @param useRegex 
     * @param wholeWord 
     */
    public void replaceAll(String findTerm, String replaceTerm, boolean matchCase, boolean useRegex, boolean wholeWord) {
        SearchContext searchContext = new SearchContext();
        searchContext.setMatchCase(matchCase);
        searchContext.setSearchFor(findTerm);
        searchContext.setRegularExpression(useRegex);
        searchContext.setSearchForward(true);
        searchContext.setWholeWord(wholeWord);
        searchContext.setReplaceWith(replaceTerm);
        SearchEngine.replaceAll(syntaxTextArea, searchContext);
    }
    
    /**
     * Remove search markings
     */
    public void removeSearchMarks() {
        syntaxTextArea.clearMarkAllHighlights();
    }
    
    /**
     * @return the selected text
     */
    public String getSelectedText() {
        String result = syntaxTextArea.getSelectedText();
        if (result == null) {
            result = "";
        }
        
        return result;
    }

    /**
     * Place the cursor on the beginning of the line number select by the user.
     * 
     * @param parentFrame 
     */
    public void goTo(JFrame parentFrame) {
        GoToDialog goToDialog = new GoToDialog(parentFrame);
        if (goToDialog.showDialog()) {
            int lineNumber = goToDialog.getLineNumber();
            
            if (lineNumber == 1) {
                syntaxTextArea.setCaretPosition(0);
            } else if (lineNumber >= 0) {
                String[] lines = syntaxTextArea.getText().split("\\n|\\r\\n");
                int pos = 0;
                if (lineNumber <= lines.length) {
                    for (int i=1;i<lineNumber;i++) {
                        pos += lines[i - 1].length();
                        pos++;
                    }
                    syntaxTextArea.setCaretPosition(pos);
                }
            }
        }
        goToDialog.dispose();
    }

    /**
     * Selects all text in the JTextArea.
     */
    public void selectAll() {
        syntaxTextArea.setSelectionStart(0);        
        syntaxTextArea.setSelectionEnd(syntaxTextArea.getText().length());
    }

    /**
     * Toggle word wrapping
     * 
     * @param formatWordWrap 
     * @param toolbar 
     */
    public void wordWrap() {
        syntaxTextArea.setLineWrap(applicationPreferences.isWordWrap());
        syntaxTextArea.revalidate();
    }

    /**
     * @param selectedFont
     */
    public void setSelectedFont(Font selectedFont) {
        syntaxTextArea.setFont(selectedFont);
    }

    /**
     * @return the fileName
     */
    public String getFileName() {
        return fileName;
    }

    /**
     * @param fileName the fileName to set
     */
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /**
     * @return the filePath
     */
    public String getFilePath() {
        return filePath;
    }

    /**
     * @param filePath the filePath to set
     */
    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    /**
     * @return The full path to the file.
     */
    public String getFullFilePath() {
        return filePath + FILE_PATH_SEPARATOR + fileName;
    }

    /**
     * @return the charset
     */
    public Charset getCharset() {
        return charset;
    }

    /**
     * @param charset the charset to set
     */
    public void setCharset(Charset charset) {
        this.charset = charset;
        updateStatusBar(syntaxTextArea.getCaretPosition());
    }

    /**
     * Operations to update the GUI when a document tab is selected.
     */
    public void shown() {
        syntaxTextArea.requestFocusInWindow();
        updateStatusBar(syntaxTextArea.getCaretPosition());
        if (!fileName.equals(newFileName)) {
            applicationPreferences.setCurrentFileName(fileName);
            applicationPreferences.setCurrentFilePath(filePath);
        }
    }
    
    private void updateStatusBar(int position) {
        SwingUtilities.invokeLater(() -> {
            try {
                //solution for row and column from http://java-sl.com/tip_row_column.html
                Point caratPosition = calculatePosition(position);
                mEdit.updateStatusBar(String.format("Ln %d, Col %d", caratPosition.y, caratPosition.x));
            } catch (BadLocationException e) {
                //not critical if the position in the
                //status bar does not get updated.
                LOGGER.warn("Could not update status bar.", e);
            }
        });
    }
    
    private Point calculatePosition(int position) throws BadLocationException {
        int line = 0;
        int column = 1;
        int offset = position;
        while (offset > 0) {
            offset = Utilities.getRowStart(syntaxTextArea, offset - 1);
            line++;
        }
        int rowStart = Utilities.getRowStart(syntaxTextArea, position);
        if (rowStart > -1) {
            column = position - rowStart + 1;
        }
        if (column == 1) {
            line++;
        }
        
        return new Point(column, line);
    }

    /**
     * If overwrite mode is active then characters are removed when new characters are typed.
     * 
     * @param position
     * @param length
     */
    public void processInsert(int position, int length) {
        if (!mEdit.isInsertMode()) {
            mEdit.setInsertMode(true);
            Document document = syntaxTextArea.getDocument();
            try {
                int trimLength = length;
                if (position + trimLength > syntaxTextArea.getText().length()) {
                    trimLength = syntaxTextArea.getText().length() - position;
                }
                if (trimLength > 0) {
                    document.remove(position, trimLength);
                }
            } catch (BadLocationException e) {
                LOGGER.error("Could not find position to insert text.", e);
            }
            mEdit.setInsertMode(false);
        }
    }

    private void loadFile(File path) {
        synchronized (fileAccessLock) {
            try (TikaInputStream tikaInputStream = TikaInputStream.get(new BufferedInputStream(new FileInputStream(path))) ) {
                syntaxTextArea.getDocument().removeDocumentListener(this);
                checkFileEncoding(tikaInputStream);
                Reader in = new InputStreamReader(tikaInputStream);
                contentBuffer.setLength(0);
                contentBuffer.append(loadFileContents(in));
                String fullPathToFile = path.getAbsolutePath();
                setLanguageInfo(DocumentFormatType.determineFormatFromFile(fullPathToFile));
                checkForUserTheme(fullPathToFile);
                undoManager.discardAllEdits();
                readOnly = !path.canWrite() && !Files.isWritable(path.toPath());
                updateStatusBar(syntaxTextArea.getCaretPosition());
                syntaxTextArea.getDocument().addDocumentListener(this);
                fileLength = Files.size(path.toPath());
                fileTime = Files.getLastModifiedTime(path.toPath());
                checkForNewerBackup(path);
                syntaxTextArea.setText(contentBuffer.toString());
                syntaxTextArea.setCaretPosition(0);
                syntaxTextArea.getUndoManager().discardAllEdits();
                dirty = false;
                updateStatusBar(syntaxTextArea.getCaretPosition());
            } catch (FileNotFoundException e) {
                JOptionPane.showMessageDialog(this, "Unable to find the file: " + path, "Error loading file", JOptionPane.ERROR_MESSAGE);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Unable to load the file: " + path, "Error loading file", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void checkForUserTheme(String fullPathToFile) {
        SwingUtilities.invokeLater(() -> {
            int index = fullPathToFile.lastIndexOf(".");
            if (index > -1) {
                String extension = fullPathToFile.substring(index + 1).toLowerCase();
                Theme theme = ThemeManager.loadNativeTheme(extension);
                if (theme != null) {
                    theme.apply(syntaxTextArea);
                }
            }
        });
    }
    
    /**
     * 
     */
    public void reloadTheme() {
        checkForUserTheme(filePath + FILE_PATH_SEPARATOR + fileName);
    }

    private void checkFileEncoding(TikaInputStream tikaInputStream) throws IOException {
        EncodingDetector detector = new DefaultEncodingDetector();
        Metadata metadata = new Metadata();
        ParseContext context = new ParseContext();
        
        tikaInputStream.enableRewind();
        List<EncodingResult> results = detector.detect(tikaInputStream, metadata, context);
        if (!results.isEmpty()) {
            charset = results.get(0).getCharset();
        } else {
            charset = StandardCharsets.UTF_8;
        }
        if (charset.equals(StandardCharsets.ISO_8859_1)) {
            charset = StandardCharsets.UTF_8;
        }
        Map<Charset, Set<String>> encodingAliasMap = EncodingType.getEncodingAliasMap();
        if (EncodingType.getSupportedEncodings().contains(charset) && !encodingAliasMap.containsKey(charset)) {
            for (Entry<Charset, Set<String>> entry : encodingAliasMap.entrySet()) {
                if (entry.getValue().contains(entry.getKey().name())) {
                    charset = entry.getKey();
                    break;
                }
            }
        }
        tikaInputStream.rewind();
    }

    private String loadFileContents(Reader in) throws IOException {
        StringBuilder content = new StringBuilder();
        String line = null;
        BufferedReader reader = new BufferedReader(in);
        while ((line = reader.readLine()) != null) {
            content.append(line);
            content.append(NEW_LINE_CHAR);
        }
        in.close();
        
        return content.toString();
    }
    
    private void checkForNewerBackup(File path) {
        backupFile = new File(path.getAbsolutePath() + ".new");
        if (backupFile.exists()) {
            try {
                FileTime backupFileTime = Files.getLastModifiedTime(backupFile.toPath());
                if (backupFileTime.toInstant().isAfter(fileTime.toInstant())) {
                    if (JOptionPane.showConfirmDialog(mEdit, "A newer backup version exists. Do you want to view it?\nClick Yes to view differences. Click no to delete the backup.", "New Backup Exists", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                        loadBackupFile(backupFile);
                    }
                    backupFile.delete();
                }
            } catch (IOException e) {
                LOGGER.error("Could not get file time for " + backupFile.getAbsolutePath(), e);
            }
        }
    }

    private void loadBackupFile(File backupFile) {
        try (Reader in = new BufferedReader(new InputStreamReader(new FileInputStream(backupFile), StandardCharsets.UTF_8))) {
            StringBuilder backupContent = new StringBuilder(loadFileContents(in));
            DifferenceDialog differenceDialog = new DifferenceDialog(mEdit.getParentFrame(), contentBuffer.toString(), backupContent.toString());
            differenceDialog.setVisible(true);
            if (!differenceDialog.isKeepOriginal()) {
                contentBuffer.setLength(0);
                contentBuffer.append(backupContent.toString());
            }
        } catch (IOException e) {
            LOGGER.warn("Could not load backup file: " + backupFile.getAbsolutePath(), e);
        }
    }
    
    /**
     * @param orphanFile
     */
    public void loadOrphanFile(File orphanFile) {
        loadFile(orphanFile);
        fileName = orphanFile.getName();
        int index = fileName.indexOf(".new");
        if (index > 0) {
            fileName = fileName.substring(0, index);
        }
    }
    
    /**
     * 
     */
    public void setOrphanDirty() {
        dirty = true;
        nextBackupTime = 0;
    }
    
    private void watchDog() {
        synchronized (threadLock) {
            if (watchDogThread == null) {
                watchDogThread = new Thread(() -> {
                    try (WatchService watchService = FileSystems.getDefault().newWatchService()) {
                        Path dir = Path.of(filePath);
                        dir.register(watchService, StandardWatchEventKinds.ENTRY_CREATE, StandardWatchEventKinds.ENTRY_DELETE, StandardWatchEventKinds.ENTRY_MODIFY);
                        
                        while (true) {
                            WatchKey key = watchService.take();
                            
                            for (WatchEvent<?> event : key.pollEvents()) {
                                WatchEvent.Kind<?> kind = event.kind();
                                if (kind == StandardWatchEventKinds.OVERFLOW) {
                                    continue;
                                }
                                
                                Path relativePath = (Path) event.context();
                                Path fullPath = dir.resolve(relativePath);
                                
                                if (fullPath.endsWith(fileName) && checkForFileChanges && !filePath.isBlank()) {
                                    startMonitor();
                                }
                            }
                            
                            if (!key.reset()) {
                                break;
                            }
                        }
                    } catch (IOException | InterruptedException e) {
                        LOGGER.error("An error occurred monitoring " + filePath, e);
                    }
                }, "Watchdog: " + fileName);
                watchDogThread.start();
            }
        }
    }
    
    private void startMonitor() {
        File file = new File(filePath + FILE_PATH_SEPARATOR + fileName);
        synchronized (fileAccessLock) {
            try {
                if (fileLength != Files.size(file.toPath()) || fileTime.toInstant().isAfter(Files.getLastModifiedTime(file.toPath()).toInstant())) {
                    if (JOptionPane.showConfirmDialog(mEdit.getParentFrame(), 
                            "The file on disk has changed.\nClick yes to reload the contents from disk and lose any current changes.\nClick no to do nothing.", 
                            "File Changed", 
                            JOptionPane.YES_NO_OPTION, 
                            JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                        SwingUtilities.invokeLater(() ->  loadFile(new File(filePath + FILE_PATH_SEPARATOR + fileName)) );
                    } else {
                        dirty = true;
                        fileLength = Files.size(file.toPath());
                        fileTime = Files.getLastModifiedTime(file.toPath());
                    }
                }
            } catch (IOException e) {
                LOGGER.error("Could no get file time for " + fileName, e);
            }
        }
    }
    
    private void backupMonitor() {
        synchronized (threadLock) {
            if (backupThread == null) {
                backupThread = new Thread(() -> {
                    nextBackupTime = System.currentTimeMillis() + BACKUP_INTERVAL;
                    while (backupAlive) {
                        long timeCheck = System.currentTimeMillis();
                        if (saving) {
                            nextBackupTime = timeCheck + BACKUP_INTERVAL;
                        } else if (dirty && timeCheck >= nextBackupTime) {
                            performBackup();
                            nextBackupTime = timeCheck + BACKUP_INTERVAL;
                        } else {
                            try { Thread.sleep(5000); } catch (InterruptedException e) { /** Cannot do anything about interruption */ } // check again in 5 seconds.
                        }
                    }
                }, "Backup-" + fileName);
                backupThread.start();
            }
        }
    }
    
    private void performBackup() {
        if (filePath.isBlank()) {
            backupFile = new File(TEMP_FOLDER + fileName + ".new");
            backupFile.getParentFile().mkdirs();
            backupFile.deleteOnExit();
        } else {
            backupFile = new File(filePath + FILE_PATH_SEPARATOR + fileName + ".new");
        }
        saveFile(backupFile.getAbsolutePath(), false);
    }

    private void removeKeyStrokes(RSyntaxTextArea textArea) {
        InputMap targetMap = null;
        InputMap parentMap = textArea.getInputMap();
        
        while (parentMap != null) {
            targetMap = parentMap;
            parentMap = targetMap.getParent();
        }
        
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_A, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_C, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_K, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_V, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_X, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_SLASH, InputEvent.CTRL_DOWN_MASK));
        targetMap.remove(KeyStroke.getKeyStroke(KeyEvent.VK_INSERT, 0));
    }
    
    /**
     * Save an existing document. If there is no existing document then call saveAs.
     * If a call to saveAs is made and the user cancels during the file save dialog 
     * then false will be returned.
     * 
     * @param backupFileBeforeSave 
     * @return true if the save was not interrupted, false otherwise
     */
    public boolean save() {
        boolean result = false;
        
        if (dirty && checkEncoding()) {
            if (fileName.equals(newFileName)) {
                result = saveAs();
            } else {
                saveFile(filePath + FILE_PATH_SEPARATOR + fileName, true);
                
                result = true;
            }
        }
        
        return result;
    }

    /**
     * Display a dialog to the user asking for a location and name of the file
     * to save. If the user cancels the dialog then return false.
     * 
     * @param backupFileBeforeSave 
     * @return false if the user cancels the file save dialog, true otherwise
     */
    public boolean saveAs() {
        boolean result = true;
        
        if (checkEncoding()) {
            String lastFilePath = applicationPreferences.getCurrentFilePath();
            JFileChooser fileChooser = new JFileChooser(lastFilePath);
            fileChooser.setSelectedFile(new File(applicationPreferences.getCurrentFilePath() + FILE_PATH_SEPARATOR + fileName));
            if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                String selectedFilePath = selectedFile.getAbsolutePath().replace("\\", "/");
                parseFileName(selectedFilePath);
                setLanguageInfo(DocumentFormatType.determineFormatFromFile(selectedFilePath));
                saveFile(filePath + FILE_PATH_SEPARATOR + fileName, true);
            } else {
                result = false;
            }
        }
        
        return result;
    }
    
    /**
     * 
     */
    public void reload() {
        if (!dirty || JOptionPane.showConfirmDialog(mEdit.getParentFrame(), "Reloading will cause all changes to be lost.\nClick Yes to reload and lose all changes.\nClick No to cancel the reload.", "Reload File", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
            loadFile(new File(filePath + FILE_PATH_SEPARATOR + fileName));
            mEdit.setTitle();
        }
    }
    
    private boolean checkEncoding() {
        boolean encodingOk = EncodingType.getEncodingAliasMap().containsKey(charset);

        if (!encodingOk && JOptionPane.showConfirmDialog(mEdit.getParentFrame(), "<html><p>The current encoding (<b>" + charset.displayName() + "</b>) is not supported for saving.</p><p>To continue saving you must select a new encoding.</p><p>Click <b>OK</b> to change encodings.</p><p>Click <b>Cancel</b> to not save the current changes.</p><html>", "Invalid Encoding", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.OK_OPTION) {
            EncodingDialog encodingDialog = new EncodingDialog(mEdit.getParentFrame(), charset);
            if (encodingDialog.showDialog()) {
                encodingOk = true;
                charset = encodingDialog.getCharset();
            }
        }
        
        return encodingOk;
    }

    private void saveFile(final String path, boolean clearDirty) {
        final JComponent parentComponent = this;
        SwingUtilities.invokeLater(() -> {
            synchronized (fileAccessLock) {
                saving = true;
                try {
                    File file = new File(path);
                    if (clearDirty) {
                        File backupFile = new File(file.getAbsolutePath() + ".bak");
                        try {
                            FileUtils.copyFile(file, backupFile);
                        } catch (IOException e) {
                            LOGGER.error("Could not backup " + file.getAbsolutePath() + " before save.", e);
                        }
                    }
                    try (Writer out = new OutputStreamWriter(new FileOutputStream(path), charset)) {
                        if (applicationPreferences.isConvertTabsOrSpacesOnSave()) {
                            if (applicationPreferences.isSpacesInsteadOfTabs()) {
                                syntaxTextArea.convertTabsToSpaces();
                            } else {
                                syntaxTextArea.convertSpacesToTabs();
                            }
                        }
                        out.write(syntaxTextArea.getText());
                        out.flush();
                        if (clearDirty) {
                            dirty = false;
                            if (backupFile != null && backupFile.exists()) {
                                backupFile.delete();
                                backupFile = null;
                            }
                        }
                        fileLength = Files.size(file.toPath());
                        fileTime = Files.getLastModifiedTime(file.toPath());
                        checkForFileChanges = true;
                    } catch (FileNotFoundException e) {
                        String errorMessage = "Unable to create the file: " + path + "\n" + e.getMessage();
                        if (readOnly) {
                            errorMessage = "Unable to write to file: " + path + "\n" + e.getMessage();
                        }
                        JOptionPane.showMessageDialog(parentComponent, errorMessage, "Error saving file", JOptionPane.ERROR_MESSAGE);
                    } catch (IOException e) {
                        JOptionPane.showMessageDialog(parentComponent, "Unable to save the file: " + path, "Error saving file", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    saving = false;
                }
            }
        });
    }
    
    /**
     * Check if this tab can be closed. If it is the last tab
     * a check is made to see if it is a new tab with no changes.
     * If it is false will be returned.
     * 
     * @param isLast true if this is the last open tab
     * @return True if the user is ok to close the document
     */
    public boolean requestClose(boolean isLast) {
        DirtyStatus status = checkDirty();
        
        boolean saveCompleted = true;
        if (status.equals(DirtyStatus.SAVE_FILE)) {
            saveCompleted = save();
        } else if (status.equals(DirtyStatus.DONT_SAVE_FILE)) {
            saveCompleted = true;
        } else if (status.equals(DirtyStatus.CANCEL_ACTION)) {
            saveCompleted = false;
        }
        
        return saveCompleted;
    }

    private DirtyStatus checkDirty() {
        DirtyStatus result = DirtyStatus.DONT_SAVE_FILE;
        
        if (dirty) {
            String saveFilePath = (fileName.equals(newFileName) ? fileName : applicationPreferences.getCurrentFilePath() + FILE_PATH_SEPARATOR + fileName);
            int choice = JOptionPane.showOptionDialog(this, 
                    "Do you want to save changes to " + saveFilePath + "?", 
                    "JNotepad", 
                    JOptionPane.YES_NO_CANCEL_OPTION, 
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    new String[] {"Save", "Don't Save", "Cancel"}, 
                    "Save");
            if (choice == JOptionPane.YES_OPTION) {
                result = DirtyStatus.SAVE_FILE;
            } else if (choice == JOptionPane.NO_OPTION) {
                result = DirtyStatus.DONT_SAVE_FILE;
            } else if (choice == JOptionPane.CANCEL_OPTION) {
                result = DirtyStatus.CANCEL_ACTION;
            }
        }
        
        return result;
    }

    private void parseFileName(String path) {
        int index = path.lastIndexOf("/");
        if (index > -1) {
            filePath = path.substring(0, index);
            fileName = path.substring(index + 1);
        } else {
            filePath = "";
            fileName = path;
        }
    }

    /**
     * Undo the last text input
     */
    public void undo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
        }
    }
    
    /**
     * @return true if undo is available
     */
    public boolean canUndo() {
        return undoManager.canUndo();
    }

    /**
     * Undo the last text input
     */
    public void redo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
        }
    }
    
    /**
     * @return true if redo is available
     */
    public boolean canRedo() {
        return undoManager.canRedo();
    }

    /**
     * @return the languageInfo
     */
    public LanguageInfo getLanguageInfo() {
        return languageInfo;
    }

    /**
     * @param languageInfo the languageInfo to set
     */
    public void setLanguageInfo(LanguageInfo languageInfo) {
        this.languageInfo = languageInfo;
        syntaxTextArea.setSyntaxEditingStyle(languageInfo.getLanguage());
        updateStatusBar(syntaxTextArea.getCaretPosition());
    }

    /**
     * @return true if in insert mode or false for overwrite mode
     */
    public boolean isInsertMode() {
        return syntaxTextArea.getTextMode() == TextMode.INSERT;
    }
    
    /**
     * @param insertMode
     */
    public void setInsertMode(boolean insertMode) {
        syntaxTextArea.setTextMode(insertMode ? TextMode.INSERT : TextMode.OVERWRITE);
    }
    
    private void documentUpdated() {
        if (!dirty) {
            dirty = true;
            mEdit.setTitle();
            nextBackupTime = 0;
        }
        repaint();
    }

    /**
     * 
     */
    public void uppercase() {
        int selectionStart = syntaxTextArea.getSelectionStart();
        int selectionEnd = syntaxTextArea.getSelectionEnd();
        
        if (selectionStart != selectionEnd) {
            syntaxTextArea.replaceRange(syntaxTextArea.getSelectedText().toUpperCase(), selectionStart, selectionEnd);
        }
    }
    
    /**
     * 
     */
    public void lowercase() {
        int selectionStart = syntaxTextArea.getSelectionStart();
        int selectionEnd = syntaxTextArea.getSelectionEnd();
        
        if (selectionStart != selectionEnd) {
            syntaxTextArea.replaceRange(syntaxTextArea.getSelectedText().toLowerCase(), selectionStart, selectionEnd);
        }
        
    }
    
    /**
     * 
     */
    public void updateConfiguration() {
        syntaxTextArea.setTabSize(applicationPreferences.getTabSize());
        syntaxTextArea.setTabsEmulated(applicationPreferences.isSpacesInsteadOfTabs());
        textScrollPane.setLineNumbersEnabled(applicationPreferences.isEnableLineNumbers());
    }
    
    /**
     * @param printRequestAttributeSet
     * @throws PrinterException 
     */
    public void doPrint(PrintRequestAttributeSet printRequestAttributeSet) throws PrinterException {
        PrinterJob printerJob = PrinterJob.getPrinterJob();
        if (printerJob.printDialog(printRequestAttributeSet)) {
            printerJob.setPrintable(syntaxTextArea);
            printerJob.print();
        }
    }

    /**
     * @return the readOnly
     */
    public boolean isReadOnly() {
        return readOnly;
    }

    /**
     * @return the dirty
     */
    public boolean isDirty() {
        return dirty;
    }

    /**
     * 
     */
    public void playbackLastMacro() {
        syntaxTextArea.playbackLastMacro();
    }

    private void enableMacroActions() {
        EditAction.FindNextInAreaAction findNextInAreaAction = new EditAction.FindNextInAreaAction(mEdit);
        syntaxTextArea.getActionMap().put(findNextInAreaAction.getMacroID(), findNextInAreaAction);

        // 2. Bind a shortcut (e.g., Ctrl+G) in the InputMap
        KeyStroke keyStroke = KeyStroke.getKeyStroke(KeyEvent.VK_G, InputEvent.CTRL_DOWN_MASK);
        syntaxTextArea.getInputMap().put(keyStroke, findNextInAreaAction.getMacroID());
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        if (keyCode == KeyEvent.VK_DOWN && Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_SCROLL_LOCK)) {
            JScrollBar bar = textScrollPane.getVerticalScrollBar();
            int unitIncrement = syntaxTextArea.getFontMetrics(syntaxTextArea.getFont()).getHeight();
            int maximum = bar.getMaximum();
            int value = bar.getValue();
            value += unitIncrement;
            if (value > maximum) {
                value = maximum;
            }
            bar.setValue(value);
        } else if (keyCode == KeyEvent.VK_UP && Toolkit.getDefaultToolkit().getLockingKeyState(KeyEvent.VK_SCROLL_LOCK)) {
            JScrollBar bar = textScrollPane.getVerticalScrollBar();
            int unitIncrement = syntaxTextArea.getFontMetrics(syntaxTextArea.getFont()).getHeight();
            int minimum = bar.getMinimum();
            int value = bar.getValue();
            value -= unitIncrement;
            if (value < minimum) {
                value = minimum;
            }
            bar.setValue(value);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        /** not used */
    }

    @Override
    public void keyTyped(KeyEvent e) {
        /** not used */
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        documentUpdated();
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        documentUpdated();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        documentUpdated();
    }
    
    @Override
    public void focusGained(FocusEvent e) {
        checkForFileChanges = true;
    }

    @Override
    public void focusLost(FocusEvent e) {
        checkForFileChanges = false;
    }

    @Override
    public void removeNotify() {
        backupAlive = false;
    }
    
    enum DirtyStatus {
        SAVE_FILE, DONT_SAVE_FILE, CANCEL_ACTION;
    }
    
    class MyRSyntaxTextArea extends RSyntaxTextArea {
        private static final long serialVersionUID = 6337584329571047798L;
        
        private final Action[] customActions;
        
        public MyRSyntaxTextArea() {
            customActions = new Action[]{new EditAction.FindNextInAreaAction(mEdit)};
        }
        
        @Override
        public Action[] getActions() {
            Action[] parentActions = super.getActions();
            if (parentActions == null || customActions == null) {
                return parentActions;
            } else {
                return TextAction.augmentList(parentActions, customActions);
            }
        }
    }
}
