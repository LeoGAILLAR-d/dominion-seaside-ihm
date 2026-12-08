package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.DominionIHM;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class ScoresView extends StackPane {

    public ScoresView(DominionIHM ihm) {
        getStyleClass().add("scores-view");

        VBox parchmentBox = new VBox(20);
        parchmentBox.setAlignment(Pos.CENTER);
        parchmentBox.getStyleClass().add("scores-parchment");
        parchmentBox.setMaxSize(500, 400);

        Label title = new Label("FIN DE PARTIE");
        title.getStyleClass().add("scores-title");
        parchmentBox.getChildren().add(title);

        for (IPlayer player : DominionIHM.getGame().getPlayers()) {
            Label scoreLabel = new Label(player.getName() + " : " + player.getVictoryPoints() + " points");
            scoreLabel.getStyleClass().add("score-label");
            parchmentBox.getChildren().add(scoreLabel);
        }

        Button quitButton = new Button("Quitter");
        quitButton.getStyleClass().add("home-button");

        quitButton.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Quitter le jeu");
            alert.setHeaderText("Confirmation");
            alert.setContentText("Voulez vous vraiment quitter ?");
            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                ihm.stopGame();
            }
        });

        parchmentBox.getChildren().add(quitButton);
        getChildren().add(parchmentBox);
    }
}