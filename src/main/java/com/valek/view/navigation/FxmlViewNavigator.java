package com.valek.view.navigation;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URL;
import java.util.function.Consumer;

@Component
@RequiredArgsConstructor
public class FxmlViewNavigator implements ViewNavigator {

    private static final String WINDOW_TITLE = "Unolingo";

    private final ConfigurableApplicationContext context;

    @Override
    public <T> T open(String fxmlPath, Node owner) {
        return open(fxmlPath, stageOf(owner), controller -> {
        });
    }

    @Override
    public <T> T open(String fxmlPath, Node owner, Consumer<T> initializer) {
        return open(fxmlPath, stageOf(owner), initializer);
    }

    @Override
    public <T> T open(String fxmlPath, Stage stage) {
        return open(fxmlPath, stage, controller -> {
        });
    }

    private Stage stageOf(Node node) {
        return (Stage) node.getScene().getWindow();
    }

    private <T> T open(String fxmlPath, Stage stage, Consumer<T> initializer) {

        URL resource = getClass().getResource(fxmlPath);

        if (resource == null) {
            throw new IllegalStateException("Не найден FXML-экран: " + fxmlPath);
        }

        try {
            FXMLLoader loader = new FXMLLoader(resource);
            loader.setControllerFactory(context::getBean);

            Parent root = loader.load();
            T controller = loader.getController();

            initializer.accept(controller);

            boolean wasMaximized = stage.isMaximized();

            stage.setScene(new Scene(root));
            stage.setTitle(WINDOW_TITLE);

            if (wasMaximized) {
                stage.setMaximized(false);
            }

            stage.setMaximized(true);

            return controller;
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось открыть экран: " + fxmlPath, exception);
        }
    }
}
