package com.vaadin.starter.skeleton.view;

import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.spreadsheet.Spreadsheet;
import com.vaadin.flow.data.provider.DataProvider;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.DownloadHandler;
import com.vaadin.flow.server.streams.DownloadResponse;
import com.vaadin.starter.skeleton.model.AccessCertification;
import com.vaadin.starter.skeleton.service.SpreadsheetService;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Route(value = "viewer", layout = MainLayout.class)
@PageTitle("Access Certifications (user)")
@RolesAllowed("USER")
public class AccessCertificationsUserView extends VerticalLayout {

    private final Executor executor;

    public AccessCertificationsUserView(SpreadsheetService spreadsheetService) {
        this.executor = Executors.newCachedThreadPool();
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        DataProvider<AccessCertification, Void> dataProvider = DataProvider.fromCallbacks(
                query -> {
                    int limit = query.getLimit();
                    if (limit == 0) limit = 50;
                    int page = query.getOffset() / limit;
                    Pageable pageable = PageRequest.of(page, limit, Sort.by("uploadedAt").descending());
                    return spreadsheetService.findAll(pageable).stream();
                },
                query -> (int) spreadsheetService.count()
        );

        Grid<AccessCertification> grid = new Grid<>(AccessCertification.class, false);
        grid.setPageSize(50);
        grid.setDataProvider(dataProvider);
        grid.setSizeFull();

        grid.addColumn(AccessCertification::getFileName)
                .setHeader("File Name").setSortable(true).setAutoWidth(true);

        grid.addColumn(s -> formatSize(s.getFileContent() != null ? s.getFileContent().length : 0))
                .setHeader("File Size").setAutoWidth(true);

        grid.addColumn(AccessCertification::getUploader)
                .setHeader("Uploader").setAutoWidth(true);

        grid.addColumn(s -> s.getStatus() != null ? s.getStatus().name() : "")
                .setHeader("Status").setAutoWidth(true);

        grid.addComponentColumn(cert -> {
            Button previewBtn = new Button("Preview");
            previewBtn.addClickListener(e -> openPreviewDialog(cert));
            return previewBtn;
        }).setHeader("Preview").setAutoWidth(true);

        grid.addComponentColumn(cert -> new Anchor(
                DownloadHandler.fromInputStream(event -> new DownloadResponse(
                        new ByteArrayInputStream(cert.getFileContent()),
                        cert.getFileName(),
                        cert.getContentType(),
                        cert.getFileContent().length
                )),
                "Download"
        )).setHeader("Download").setAutoWidth(true);

        add(grid);
        expand(grid);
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
                        spreadsheet.setReportStyle(true); //Make the spreadsheet "read-only"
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

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1_048_576) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / 1_048_576.0);
    }
}
