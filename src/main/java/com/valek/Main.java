package com.valek;

import com.valek.view.navigation.FxmlViews;
import com.valek.view.navigation.ViewNavigator;
import javafx.application.Application;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

public class Main extends Application {

    private ConfigurableApplicationContext context;

    @Override
    public void init() {
        context = new SpringApplicationBuilder(SpringBootApp.class).run();
    }

    @Override
    public void start(Stage stage) {
        Image applicationIcon = new Image(getClass().getResourceAsStream("/images/shark-logo.png"));

        stage.getIcons().add(applicationIcon);

        ViewNavigator viewNavigator = context.getBean(ViewNavigator.class);

        viewNavigator.open(FxmlViews.LOGIN, stage);

        stage.show();
    }

    @Override
    public void stop() {
        context.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
