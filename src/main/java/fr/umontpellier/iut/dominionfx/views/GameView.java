package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IGame;
import fr.umontpellier.iut.dominionfx.mechanics.SupplyPile;
import javafx.beans.binding.Bindings;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;

// On hérite maintenant de VBox !
public class GameView extends VBox {

    private IGame game;
    private CurrentPlayerView currentPlayerPane;
    private OtherPlayersView otherPlayersPane;

    @FXML
    private Label instruction;
    @FXML
    private FlowPane supplyPane;
    @FXML
    private HBox temporaryCardsPane;
    @FXML
    private Button skip;

    public GameView(IGame game) {
        this.game = game;
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getClassLoader().getResource("fxml/main.fxml"));
            loader.setRoot(this);
            loader.setController(this);
            loader.load();
        } catch (IOException e) {
            e.printStackTrace();
        }

        this.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        // 1. On instancie les vues périphériques
        this.otherPlayersPane = new OtherPlayersView(game);
        this.currentPlayerPane = new CurrentPlayerView(game);

        // 2. L'ordre d'ajout dans la VBox principale dicte l'affichage (Haut, puis le reste est géré par le FXML, puis Bas)
        // On ajoute les adversaires à l'index 0 (tout en haut)
        this.getChildren().add(0, otherPlayersPane);

        // On ajoute le joueur actif à l'index 2 (tout en bas, après le plateau central qui est déjà à l'index 1 par le FXML)
        this.getChildren().add(currentPlayerPane);

        createSupply();
        createBindings();
    }

    private void createSupply() {
        for (SupplyPile pile : game.getSupplyPiles()) {
            if (pile.isEmpty()) continue;

            VBox pileView = new VBox(5);
            pileView.setAlignment(Pos.CENTER);

            CardView cardView = new CardView(pile.get(0));
            cardView.setOnMouseClicked(e -> game.supplyCardWasChosen(pile.getName()));

            Label sizeLabel = new Label();
            sizeLabel.textProperty().bind(Bindings.size(pile).asString());
            sizeLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #3e2723;");

            pileView.getChildren().addAll(cardView, sizeLabel);
            supplyPane.getChildren().add(pileView);
        }
    }

    public void createBindings() {
        instruction.textProperty().bind(game.instructionProperty());

        game.temporaryCardsProperty().addListener((ListChangeListener<ICard>) change -> refreshTemporaryCards());
        refreshTemporaryCards();
    }

    private void refreshTemporaryCards() {
        temporaryCardsPane.getChildren().clear();
        for (ICard card : game.temporaryCardsProperty()) {
            CardView cardView = new CardView(card);
            cardView.setOnMouseClicked(e -> game.temporaryCardWasChosen(card.getName()));
            temporaryCardsPane.getChildren().add(cardView);
        }
    }

    @FXML
    private void onSkip() {
        game.skipWasChosen();
    }
}