package ru.niss.flyway.checksum.ui;

import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.ui.popup.Balloon;
import com.intellij.openapi.ui.popup.JBPopupFactory;
import com.intellij.ui.Gray;
import com.intellij.ui.JBColor;
import com.intellij.ui.components.JBLabel;
import com.intellij.ui.components.JBPanel;
import com.intellij.ui.components.JBTextField;
import com.intellij.util.ui.JBUI;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import ru.niss.flyway.checksum.FlywayMigrationInfo;

import javax.swing.*;
import java.awt.*;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;

/**
 * IDE dialog for migration info display.
 *
 * @author Niss
 */
public class MigrationInfoDialog extends DialogWrapper {

    private final FlywayMigrationInfo migrationInfo;

    private final Project project;

    private JTextArea sqlTextArea;

    public MigrationInfoDialog(@Nullable final Project project, final FlywayMigrationInfo migrationInfo) {
        super(project);
        this.project = project;
        this.migrationInfo = migrationInfo;

        setTitle("Flyway Migration Information");
        setOKButtonText("Close");
        setResizable(true);
        init();
    }

    @Override
    protected @Nullable JComponent createCenterPanel() {
        final JBPanel<JBPanel<?>> panel = new JBPanel<>(new BorderLayout(10, 10));
        panel.setPreferredSize(new Dimension(600, 400));

        // Upper panel with info
        final JPanel infoPanel = createInfoPanel();
        panel.add(infoPanel, BorderLayout.NORTH);

        // Panel with SQL
        final JPanel sqlPanel = createSqlPanel();
        panel.add(sqlPanel, BorderLayout.CENTER);

        // Lower panel with buttons
        final JPanel buttonPanel = createButtonPanel();
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createInfoPanel() {
        final JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Migration Info"));

        final GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = JBUI.insets(5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // File name
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JBLabel("File:"), gbc);
        gbc.gridx = 1;
        panel.add(new JBLabel(migrationInfo.getFileName()), gbc);

        // Version
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JBLabel("Version:"), gbc);
        gbc.gridx = 1;
        final JBTextField versionField = new JBTextField(migrationInfo.getVersion() != null
                ? migrationInfo.getVersion() : "N/A");
        versionField.setEditable(false);
        panel.add(versionField, gbc);

        // Description
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JBLabel("Description:"), gbc);
        gbc.gridx = 1;
        final JBTextField descriptionField = new JBTextField(migrationInfo.getDescription() != null
                ? migrationInfo.getDescription() : "N/A");
        descriptionField.setEditable(false);
        panel.add(descriptionField, gbc);

        // Checksum (Hex)
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JBLabel("Checksum (Hex):"), gbc);
        gbc.gridx = 1;
        final JBTextField hexField = new JBTextField(migrationInfo.getHexChecksum());
        hexField.setEditable(false);
        panel.add(hexField, gbc);

        // Checksum (Decimal)
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JBLabel("Checksum (Decimal):"), gbc);
        gbc.gridx = 1;
        final JBTextField decField = new JBTextField(migrationInfo.getDecimalChecksum());
        decField.setEditable(false);
        panel.add(decField, gbc);

        return panel;
    }

    private JPanel createSqlPanel() {
        final JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Update SQL Script"));

        sqlTextArea = new JTextArea(migrationInfo.getUpdateSql());
        sqlTextArea.setEditable(false);
        sqlTextArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        sqlTextArea.setLineWrap(false);
        sqlTextArea.setRows(6);

        panel.add(sqlTextArea, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createButtonPanel() {
        final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        final JButton copyChecksumButton = new JButton("Copy Decimal Checksum to Clipboard");
        copyChecksumButton.addActionListener(e -> copyChecksumToClipboard());
        panel.add(copyChecksumButton);

        final JButton copyButton = new JButton("Copy SQL to Clipboard");
        copyButton.addActionListener(e -> copySqlToClipboard());
        panel.add(copyButton);

        return panel;
    }

    private void copySqlToClipboard() {
        final StringSelection selection = new StringSelection(sqlTextArea.getText());
        final Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);

        showBalloonNotification("SQL copied to clipboard!", Balloon.Position.above);
    }

    private void copyChecksumToClipboard() {
        final StringSelection selection = new StringSelection(migrationInfo.getDecimalChecksum());
        final Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
        clipboard.setContents(selection, selection);

        showBalloonNotification("Decimal checksum copied to clipboard!", Balloon.Position.above);
    }

    /**
     * Show notification for several seconds.
     *
     * @param title    notif title
     * @param position notif position
     */
    private void showBalloonNotification(final String title, final Balloon.Position position) {
        if (project == null || getRootPane() == null) {
            return;
        }

        JBPopupFactory.getInstance()
                .createHtmlTextBalloonBuilder(
                        "<html><b>" + title + "</b></html>",
                        null,
                        new JBColor(new Color(60, 63, 65, 100), new Color(60, 63, 65, 100)),
                        null)
                .setFadeoutTime(2000) // 2 seconds
                .setHideOnAction(true)
                .setHideOnClickOutside(true)
                .setHideOnKeyOutside(true)
                .setBorderColor(new JBColor(Gray._85, Gray._85))
                .setShadow(false)
                .createBalloon()
                .show(JBPopupFactory.getInstance().guessBestPopupLocation(sqlTextArea), position);
    }

    @Override
    protected Action @NotNull [] createActions() {
        return new Action[]{getOKAction()};
    }

}
