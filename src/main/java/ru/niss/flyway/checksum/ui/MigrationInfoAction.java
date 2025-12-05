package ru.niss.flyway.checksum.ui;

import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.NotNull;
import ru.niss.flyway.checksum.FlywayMigrationInfo;

import java.io.File;

/**
 * File context menu action for resolving file migration info.
 *
 * @author Niss
 */
public class MigrationInfoAction extends AnAction {

    @Override
    public void update(@NotNull AnActionEvent e) {
        final VirtualFile file = e.getData(CommonDataKeys.VIRTUAL_FILE);
        boolean enabled = file != null &&
                ("sql".equalsIgnoreCase(file.getExtension()) || "java".equalsIgnoreCase(file.getExtension()));
        e.getPresentation().setEnabledAndVisible(enabled);
    }

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        final Project project = e.getProject();
        final VirtualFile virtualFile = e.getData(CommonDataKeys.VIRTUAL_FILE);

        if (virtualFile == null || project == null) {
            return;
        }

        final File file = new File(virtualFile.getPath());
        final FlywayMigrationInfo migrationInfo = new FlywayMigrationInfo(file);

        if (!migrationInfo.isValidMigration()) {
            Messages.showWarningDialog(project,
                    "File '" + file.getName() + "' doesn't appear to be a valid Flyway migration.",
                    "Invalid Flyway Migration File");
            return;
        }

        new MigrationInfoDialog(project, migrationInfo).show();
    }

    @Override
    public @NotNull ActionUpdateThread getActionUpdateThread() {
        return ActionUpdateThread.BGT;
    }

}
