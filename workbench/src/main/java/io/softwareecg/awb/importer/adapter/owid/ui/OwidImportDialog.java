package io.softwareecg.awb.importer.adapter.owid.ui;

import io.softwareecg.awb.importer.ui.dialogs.fileimport.FileImportDialog;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.net.URI;

/**
 * Import dialog for OWID COVID-19 data files.
 * Uses the standard FileImportDialog layout with directory/file selection.
 * <p>
 * The header names the two files Our World in Data offers and opens them in the browser. Up to
 * 7 March 2023 the data set had the daily counts of Johns Hopkins University; on 8 March 2023 OWID
 * replaced the whole series, back to 2020, with the weekly counts of the WHO: the sum of a week on
 * one day and 0 on the other six (owid/covid-19-data#2784). The daily counts are kept in a file of
 * their own. They show the course of the waves; the weekly file reaches up to today.
 */
public class OwidImportDialog extends FileImportDialog {

    private static final Logger LOG = LoggerFactory.getLogger(OwidImportDialog.class);

    /** The daily counts of Johns Hopkins University, 1 January 2020 to 7 March 2023. */
    private static final String DAILY_DATA_URL =
            "https://raw.githubusercontent.com/owid/covid-19-data/master/public/data/owid-covid-data-old.csv";

    /** The weekly counts of the WHO up to today, from the catalog of Our World in Data. */
    private static final String WEEKLY_DATA_URL = "https://catalog.ourworldindata.org/garden/covid/latest/compact/compact.csv";

    private static final String TEXT_STYLE = "-fx-text-fill: #cce5ff;";
    private static final String LINK_STYLE = TEXT_STYLE + " -fx-border-color: transparent; -fx-padding: 0 0 5 0;";

    @Override
    protected void loadView() {
        super.loadView();
        addDataSourceLinks();
    }

    private void addDataSourceLinks() {
        VBox header = (VBox) getTop();
        if (header == null) {
            return;
        }
        header.getChildren().addAll(
                description("Daily values 2020-01-01 to 2023-03-07 (Johns Hopkins University), for the course of the waves:"),
                link(DAILY_DATA_URL),
                description("Weekly values up to today (WHO), the sum of a week on one day:"),
                link(WEEKLY_DATA_URL));
    }

    private static Label description(String text) {
        Label label = new Label(text);
        label.setStyle(TEXT_STYLE);
        return label;
    }

    private static Hyperlink link(String url) {
        Hyperlink link = new Hyperlink(url);
        link.setStyle(LINK_STYLE);
        link.setOnAction(e -> openUrl(url));
        return link;
    }

    private static void openUrl(String url) {
        new Thread(() -> {
            try {
                Desktop.getDesktop().browse(new URI(url));
            } catch (Exception ex) {
                LOG.warn("Could not open browser for URL: {}", url, ex);
            }
        }).start();
    }
}
