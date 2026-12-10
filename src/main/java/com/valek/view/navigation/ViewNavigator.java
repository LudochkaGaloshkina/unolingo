package com.valek.view.navigation;

import javafx.scene.Node;
import javafx.stage.Stage;

import java.util.function.Consumer;

/**
 * Абстракция навигации между экранами.
 * Контроллеры не знают, как именно загружается FXML и настраивается Stage.
 */
public interface ViewNavigator {

    <T> T open(String fxmlPath, Node owner);

    <T> T open(String fxmlPath, Node owner, Consumer<T> initializer);

    <T> T open(String fxmlPath, Stage stage);
}
