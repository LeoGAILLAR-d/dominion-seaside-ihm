package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HomeView extends StackPane {
    private final ComboBox<Integer> playerCountBox;

    public HomeView(DominionIHM app) {
        getStyleClass().add("home-view");

        VBox parchmentBox = new VBox(25);
        parchmentBox.setAlignment(Pos.CENTER);
        parchmentBox.getStyleClass().add("scores-parchment");
        parchmentBox.setMaxSize(500, 400);

        Label title = new Label("DOMINION");
        title.getStyleClass().add("home-title");

        Label labelJoueurs = new Label("Nombre de joueurs");
        labelJoueurs.getStyleClass().add("home-label");

        playerCountBox = new ComboBox<>();
        playerCountBox.getItems().addAll(2, 3, 4);
        playerCountBox.setValue(2);
        playerCountBox.getStyleClass().add("home-combo-box");

        Button playButton = new Button("Jouer");
        playButton.getStyleClass().add("home-button");

        playButton.setOnAction(e -> {
            app.setNumberOfPlayers(playerCountBox.getValue());
            app.setPlayersAndGame();
            app.startGame();
        });

        parchmentBox.getChildren().addAll(
                title,
                labelJoueurs,
                playerCountBox,
                playButton
        );

        getChildren().add(parchmentBox);
    }

    public int getPlayerCount() {
        return playerCountBox.getValue();
    }
}