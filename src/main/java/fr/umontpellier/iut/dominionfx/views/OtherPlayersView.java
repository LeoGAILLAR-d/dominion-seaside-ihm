package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.IGame;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

public class OtherPlayersView extends FlowPane {

    private IGame game;

    public OtherPlayersView(IGame game) {
        this.game = game;
        this.setHgap(30);
        this.setVgap(15);
        this.setPadding(new Insets(10));
        this.setAlignment(Pos.CENTER);

        createBindings();
    }

    private void createBindings() {
        game.currentPlayerProperty().addListener((obs, oldPlayer, newPlayer) -> {
            refreshView(newPlayer);
        });
        refreshView(game.currentPlayerProperty().get());
    }

    private void refreshView(IPlayer currentPlayer) {
        this.getChildren().clear();
        if (currentPlayer == null) {
            return;
        }

        for (IPlayer player : game.getPlayers()) {
            if (player != currentPlayer) {
                VBox playerBox = new VBox(5);
                playerBox.setAlignment(Pos.CENTER);
                playerBox.setStyle("-fx-background-color: rgba(255,255,255,0.7); -fx-padding: 10; -fx-background-radius: 8;");

                Label nameLabel = new Label(player.getName());
                nameLabel.getStyleClass().add("texte-grand");

                Label handLabel = new Label();
                handLabel.textProperty().bind(Bindings.concat("En main : ", Bindings.size(player.getHand())));

                Label drawLabel = new Label();
                drawLabel.textProperty().bind(Bindings.concat("Pioche : ", Bindings.size(player.getDraw())));

                Label discardLabel = new Label();
                discardLabel.textProperty().bind(Bindings.concat("Défausse : ", Bindings.size(player.getDiscard())));

                playerBox.getChildren().addAll(nameLabel, handLabel, drawLabel, discardLabel);
                this.getChildren().add(playerBox);
            }
        }
    }
}