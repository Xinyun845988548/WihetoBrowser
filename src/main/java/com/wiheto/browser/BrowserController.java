package com.wiheto.browser;

import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebHistory;
import javafx.scene.web.WebView;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;

public class BrowserController {
    private final WebView webView;
    private final WebEngine engine;
    private final HBox toolbar;
    private final TextField addressBar;
    private final Button backBtn;
    private final Button forwardBtn;
    private final Button reloadBtn;
    private final Button homeBtn;
    private final Button goBtn;

    private static final String HOME_URL = "https://www.bing.com";

    public BrowserController() {
        webView = new WebView();
        engine = webView.getEngine();

        addressBar = new TextField();
        addressBar.setPromptText("输入网址，例如 https://example.com");
        addressBar.setPrefColumnCount(60);

        backBtn = new Button("← 返回");
        forwardBtn = new Button("→ 前进");
        reloadBtn = new Button("⟳ 刷新");
        homeBtn = new Button("⌂ 主页");
        goBtn = new Button("打开");

        toolbar = new HBox(8, backBtn, forwardBtn, reloadBtn, homeBtn, addressBar, goBtn);
        toolbar.setPadding(new Insets(8));
        toolbar.getStyleClass().add("toolbar");

        // Button actions
        backBtn.setOnAction(e -> goBack());
        forwardBtn.setOnAction(e -> goForward());
        reloadBtn.setOnAction(e -> reload());
        homeBtn.setOnAction(e -> loadHome());
        goBtn.setOnAction(e -> navigateFromAddress());

        // Enter key in address bar triggers navigation
        addressBar.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                navigateFromAddress();
            }
        });

        // Sync address bar with current location
        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                String loc = engine.getLocation();
                addressBar.setText(loc);
                updateNavButtons();
            } else if (newState == Worker.State.FAILED) {
                showError("页面加载失败：" + engine.getLocation());
            }
        });

        // Update title
        engine.titleProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
                // Could be used to update window title via external callback
            }
        });

        updateNavButtons();
    }

    public WebView getWebView() {
        return webView;
    }

    public HBox getToolbar() {
        return toolbar;
    }

    public void loadHome() {
        safeLoad(HOME_URL);
    }

    private void navigateFromAddress() {
        String input = addressBar.getText();
        if (input == null) {
            showError("请输入网址");
            return;
        }
        String url = normalizeUrl(input.trim());
        if (url == null) {
            showError("网址格式不正确，仅支持 http/https");
            return;
        }
        safeLoad(url);
    }

    private void safeLoad(String url) {
        if (!isHttpUrl(url)) {
            showError("已拦截非 http/https 地址");
            return;
        }
        try {
            engine.load(url);
        } catch (Exception ex) {
            showError("打开失败：" + ex.getMessage());
        }
    }

    private void goBack() {
        WebHistory history = engine.getHistory();
        if (history.getCurrentIndex() > 0) {
            history.go(-1);
        }
        updateNavButtons();
    }

    private void goForward() {
        WebHistory history = engine.getHistory();
        if (history.getCurrentIndex() + 1 < history.getEntries().size()) {
            history.go(1);
        }
        updateNavButtons();
    }

    private void reload() {
        String loc = engine.getLocation();
        if (loc != null && !loc.isEmpty()) {
            engine.reload();
        }
    }

    private void updateNavButtons() {
        WebHistory history = engine.getHistory();
        int idx = history.getCurrentIndex();
        backBtn.setDisable(idx <= 0);
        forwardBtn.setDisable(idx + 1 >= history.getEntries().size());
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("错误");
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(msg, "未知错误"));
        alert.show();
    }

    private boolean isHttpUrl(String url) {
        try {
            URI uri = new URI(url);
            String scheme = uri.getScheme();
            return scheme != null && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));
        } catch (URISyntaxException e) {
            return false;
        }
    }

    private String normalizeUrl(String input) {
        if (input.isEmpty()) return null;
        // Prevent javascript: and file: schemes for security
        if (input.startsWith("javascript:") || input.startsWith("file:")) return null;
        String candidate = input;
        if (!input.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*$")) {
            candidate = "https://" + input; // default to https
        }
        try {
            URI uri = new URI(candidate);
            String scheme = uri.getScheme();
            if (scheme == null) return null;
            if (!scheme.equalsIgnoreCase("http") && !scheme.equalsIgnoreCase("https")) return null;
            return uri.toString();
        } catch (URISyntaxException e) {
            return null;
        }
    }
}
