package com.vaadin.starter.skeleton.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.spreadsheet.Spreadsheet;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.flow.server.streams.UploadHandler;
import com.vaadin.starter.skeleton.model.AccessCertification;
import com.vaadin.starter.skeleton.model.AccessCertificationStatus;
import com.vaadin.starter.skeleton.service.SpreadsheetService;
import jakarta.annotation.security.PermitAll;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Access Certifications (role-based)")
@PermitAll
public class AccessCertificationsRoleBasedView extends VerticalLayout {

    private final Executor executor;
    private final SpreadsheetService spreadsheetService;
    private Grid<AccessCertification> grid;
    private DataProvider<AccessCertification, Void> dataProvider;

    public AccessCertificationsRoleBasedView(SpreadsheetService spreadsheetService) {
        this.executor = Executors.newCachedThreadPool();
        this.spreadsheetService = spreadsheetService;

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        boolean isAdmin = hasRole(auth, "ROLE_ADMIN");
        boolean isUser = hasRole(auth, "ROLE_USER");

        if (!isAdmin && !isUser) {
            setSizeFull();
            setAlignItems(Alignment.CENTER);
            setJustifyContentMode(JustifyContentMode.CENTER);
            add(new Paragraph("You don't have access to this application."));
            return;
        }

        setSizeFull();
        setPadding(true);
        setSpacing(true);

        // --- Lazy data provider ---
        dataProvider = DataProvider.fromCallbacks(
                query -> {
                    int limit = query.getLimit();
                    if (limit == 0) limit = 50;
                    int page = query.getOffset() / limit;
                    Pageable pageable = PageRequest.of(page, limit, Sort.by("uploadedAt").descending());
                    return spreadsheetService.findAll(pageable).stream();
                },
                query -> (int) spreadsheetService.count()
        );

        // --- Upload section (ADMIN only) ---
        if (isAdmin) {
            TextField uploaderField = new TextField("Uploader Name");
            uploaderField.setPlaceholder("Your name");
            uploaderField.setWidth("200px");

            Upload upload = new Upload(UploadHandler.inMemory((metadata, data) -> {
                AccessCertification accessCertification = new AccessCertification();
                accessCertification.setFileName(metadata.fileName());
                accessCertification.setContentType(metadata.contentType());
                accessCertification.setFileContent(data);
                accessCertification.setUploader(uploaderField.getValue().isBlank() ? "Anonymous" : uploaderField.getValue());
                accessCertification.setUploadedAt(LocalDateTime.now());
                accessCertification.setStatus(AccessCertificationStatus.PENDING);
                spreadsheetService.save(accessCertification);
                dataProvider.refreshAll();
                Notification.show("Uploaded: " + metadata.fileName());
            }));
            upload.setAcceptedFileTypes(
                    "application/vnd.ms-excel",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            );
            upload.setMaxFiles(1);

            HorizontalLayout uploadBar = new HorizontalLayout(uploaderField, upload);
            uploadBar.setAlignItems(Alignment.END);
            add(uploadBar);
        }

        // --- Grid ---
        grid = new Grid<>(AccessCertification.class, false);
        grid.setPageSize(50);
        grid.setDataProvider(dataProvider);
        grid.setSizeFull();

        grid.addColumn(AccessCertification::getFileName)
                .setHeader("File Name")
                .setSortable(true)
                .setAutoWidth(true);

        grid.addColumn(s -> formatSize(s.getFileContent() != null ? s.getFileContent().length : 0))
                .setHeader("File Size")
                .setAutoWidth(true);

        grid.addColumn(AccessCertification::getUploader)
                .setHeader("Uploader")
                .setAutoWidth(true);

        grid.addColumn(s -> s.getStatus() != null ? s.getStatus().name() : "")
                .setHeader("Status")
                .setAutoWidth(true);

        // Preview column
        grid.addComponentColumn(accessCertification -> {
            Button previewBtn = new Button("Preview");
            previewBtn.addClickListener(e -> openPreviewDialog(accessCertification));
            return previewBtn;
        }).setHeader("Preview").setAutoWidth(true);

        // Download column
        grid.addComponentColumn(accessCertification -> {
            Anchor anchor = new Anchor(
                    DownloadHandler.fromInputStream(event -> new DownloadResponse(
                            new ByteArrayInputStream(accessCertification.getFileContent()),
                            accessCertification.getFileName(),
                            accessCertification.getContentType(),
                            accessCertification.getFileContent().length
                    )),
                    "Download"
            );
            return anchor;
        }).setHeader("Download").setAutoWidth(true);

        // Actions column (ADMIN only)
        if (isAdmin) {
            grid.addComponentColumn(cert -> {
                Button approveBtn = new Button("Approve");
                approveBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS);
                approveBtn.addClickListener(e -> confirmAction("Approve", cert.getFileName(), reason -> {
                    spreadsheetService.updateStatus(cert.getId(), AccessCertificationStatus.APPROVED, reason);
                    dataProvider.refreshAll();
                }));

                Button rejectBtn = new Button("Reject");
                rejectBtn.addThemeVariants(ButtonVariant.LUMO_ERROR);
                rejectBtn.addClickListener(e -> confirmAction("Reject", cert.getFileName(), reason -> {
                    spreadsheetService.updateStatus(cert.getId(), AccessCertificationStatus.REJECTED, reason);
                    dataProvider.refreshAll();
                }));

                boolean actioned = cert.getStatus() != AccessCertificationStatus.PENDING;
                approveBtn.setEnabled(!actioned);
                rejectBtn.setEnabled(!actioned);

                HorizontalLayout actions = new HorizontalLayout(approveBtn, rejectBtn);
                actions.setSpacing(true);
                return actions;
            }).setHeader("Actions").setAutoWidth(true);
        }

        add(grid);
        expand(grid);
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals(role));
    }

    private void openPreviewDialog(AccessCertification cert) {
        Dialog dialog = new Dialog();
        dialog.setWidth("90vw");
        dialog.setHeight("85vh");
        dialog.setHeaderTitle("Preview: " + cert.getFileName());

        Span loadingText = new Span("Please wait while spreadsheet loads...");
        ProgressBar loadingBar = new ProgressBar();
        loadingBar.setIndeterminate(true);
        VerticalLayout loadingLayout = new VerticalLayout(loadingText, loadingBar);
        loadingLayout.setAlignItems(Alignment.CENTER);
        dialog.add(loadingLayout);

        Button closeBtn = new Button("Close", ev -> dialog.close());
        dialog.getFooter().add(closeBtn);
        dialog.open();

        UI ui = UI.getCurrent();
        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        var spreadsheet = new Spreadsheet(new ByteArrayInputStream(cert.getFileContent()));
                        spreadsheet.setReportStyle(true);
                        spreadsheet.setSizeFull();
                        return spreadsheet;
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }, executor)
                .thenAccept(spreadsheet -> ui.access(() -> {
                    dialog.remove(loadingLayout);
                    dialog.add(spreadsheet);
                }))
                .exceptionally(ex -> {
                    ui.access(() -> {
                        dialog.remove(loadingLayout);
                        dialog.add("Could not load spreadsheet: " + ex.getMessage());
                    });
                    return null;
                });
    }

    private void confirmAction(String action, String fileName, Consumer<String> onConfirm) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle(action + " Spreadsheet");

        TextArea reasonField = new TextArea("Reason");
        reasonField.setPlaceholder("Enter reason for " + action.toLowerCase() + "...");
        reasonField.setWidthFull();
        reasonField.setRequired(true);
        reasonField.setMinLength(1);

        Button confirmBtn = new Button(action, e -> {
            String reason = reasonField.getValue().trim();
            if (reason.isBlank()) {
                reasonField.setInvalid(true);
                reasonField.setErrorMessage("Reason is required");
                return;
            }
            onConfirm.accept(reason);
            dialog.close();
        });
        if ("Reject".equals(action)) confirmBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);
        else confirmBtn.addThemeVariants(ButtonVariant.LUMO_SUCCESS, ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());

        dialog.add(new Paragraph("Are you sure you want to " + action.toLowerCase() + " \"" + fileName + "\"?"), reasonField);
        dialog.getFooter().add(cancelBtn, confirmBtn);
        dialog.open();
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1_048_576) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / 1_048_576.0);
    }
}
