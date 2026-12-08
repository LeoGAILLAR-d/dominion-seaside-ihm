package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.ICard;
import fr.umontpellier.iut.dominionfx.IGame;
import fr.umontpellier.iut.dominionfx.IPlayer;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class CurrentPlayerView extends VBox {

    private IGame game;
    private ObjectProperty<? extends IPlayer> currentPlayer;

    private Label playerName;
    private HBox statsPane;
    private Label actionsLabel;
    private Label buysLabel;
    private Label moneyLabel;
    private Button playTreasuresButton;

    private Label pirateShipLabel;
    private Label nativeVillageLabel;
    private Label islandLabel;

    private Button yesButton;
    private Button noButton;
    private HBox yesNoBox;

    private HBox playArea;
    private VBox drawBox;
    private Label drawCountLabel;
    private HBox handPane;
    private VBox discardBox;
    private StackPane discardVisual;
    private Label discardCountLabel;

    public CurrentPlayerView(IGame game) {
        this.game = game;
        this.setAlignment(Pos.CENTER);
        this.setSpacing(15);
        this.setPadding(new Insets(10, 10, 30, 10));

        this.playerName = new Label();
        this.playerName.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #3e2723;");

        this.actionsLabel = new Label();
        this.actionsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        this.buysLabel = new Label();
        this.buysLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        this.moneyLabel = new Label();
        this.moneyLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        this.pirateShipLabel = new Label();
        this.nativeVillageLabel = new Label();
        this.islandLabel = new Label();

        this.pirateShipLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        this.nativeVillageLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        this.islandLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        this.playTreasuresButton = new Button("Jouer Trésors");
        this.playTreasuresButton.setOnAction(e -> {
            if (currentPlayer.get() != null) {
                currentPlayer.get().playTreasuresWasChosen();
            }
        });

        this.statsPane = new HBox(20);
        this.statsPane.setAlignment(Pos.CENTER);
        this.statsPane.getChildren().addAll(actionsLabel, buysLabel, moneyLabel, pirateShipLabel, nativeVillageLabel, islandLabel, playTreasuresButton);

        this.playArea = new HBox(20);
        this.playArea.setAlignment(Pos.CENTER);

        this.drawBox = new VBox(5);
        this.drawBox.setAlignment(Pos.CENTER);
        Label drawTitle = new Label("Pioche");
        drawTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        StackPane drawVisual = new StackPane();
        drawVisual.setPrefSize(100, 150);
        drawVisual.setStyle("-fx-background-color: #2c3e50; -fx-border-color: #f1c40f; -fx-border-width: 3; -fx-border-radius: 5; -fx-background-radius: 5;");
        this.drawCountLabel = new Label();
        this.drawCountLabel.setStyle("-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;");
        drawVisual.getChildren().add(drawCountLabel);
        this.drawBox.getChildren().addAll(drawTitle, drawVisual);

        this.handPane = new HBox(10);
        this.handPane.setAlignment(Pos.CENTER);

        ScrollPane scrollHand = new ScrollPane(handPane);
        scrollHand.setFitToHeight(true);
        scrollHand.setFitToWidth(true);
        scrollHand.setMinHeight(180);
        scrollHand.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollHand.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollHand.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        HBox.setHgrow(scrollHand, Priority.ALWAYS);

        this.discardBox = new VBox(5);
        this.discardBox.setAlignment(Pos.CENTER);
        Label discardTitle = new Label("Défausse");
        discardTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        this.discardVisual = new StackPane();
        this.discardVisual.setPrefSize(100, 150);
        this.discardVisual.setStyle("-fx-background-color: transparent; -fx-border-color: gray; -fx-border-width: 2; -fx-border-style: dashed; -fx-border-radius: 5;");
        this.discardCountLabel = new Label();
        this.discardCountLabel.setStyle("-fx-font-weight: bold;");
        this.discardBox.getChildren().addAll(discardTitle, discardVisual, discardCountLabel);

        yesButton = new Button("Oui");
        noButton = new Button("Non");

        yesButton.setOnAction(e -> {
            if (currentPlayer.get() != null) {
                currentPlayer.get().answer("Yes");
            }
        });

        noButton.setOnAction(e -> {
            if (currentPlayer.get() != null) {
                currentPlayer.get().answer("No");
            }
        });

        yesNoBox = new HBox(10, yesButton, noButton);
        yesNoBox.setAlignment(Pos.CENTER);

        this.playArea.getChildren().addAll(drawBox, scrollHand, discardBox);

        this.getChildren().addAll(playerName, statsPane, yesNoBox, playArea);

        createBindings();
    }

    private void createBindings() {
        this.currentPlayer = game.currentPlayerProperty();

        playerName.textProperty().bind(Bindings.createStringBinding(() -> {
            IPlayer player = currentPlayer.get();
            if (player == null) {
                return "En attente de joueurs...";
            }
            return player.getName();
        }, currentPlayer));

        ListChangeListener<ICard> handCardsListener = change -> {
            refreshHand();
        };

        ListChangeListener<ICard> discardCardsListener = change -> {
            refreshDiscard();
        };

        ChangeListener<IPlayer> currentPlayerChangeListener = (obs, oldPlayer, newPlayer) -> {
            if (oldPlayer != null) {
                oldPlayer.getHand().removeListener(handCardsListener);
                oldPlayer.getDiscard().removeListener(discardCardsListener);
                actionsLabel.textProperty().unbind();
                buysLabel.textProperty().unbind();
                moneyLabel.textProperty().unbind();
                drawCountLabel.textProperty().unbind();
                discardCountLabel.textProperty().unbind();
                pirateShipLabel.textProperty().unbind();
                nativeVillageLabel.textProperty().unbind();
                islandLabel.textProperty().unbind();
                yesNoBox.visibleProperty().unbind();
                yesNoBox.managedProperty().unbind();
            }
            if (newPlayer != null) {
                newPlayer.getHand().addListener(handCardsListener);
                newPlayer.getDiscard().addListener(discardCardsListener);
                actionsLabel.textProperty().bind(Bindings.concat("Actions : ", newPlayer.numberOfActionsProperty()));
                buysLabel.textProperty().bind(Bindings.concat("Achats : ", newPlayer.numberOfBuysProperty()));
                moneyLabel.textProperty().bind(Bindings.concat("Pièces : ", newPlayer.moneyProperty()));
                pirateShipLabel.textProperty().bind(Bindings.concat("Pirate : ", newPlayer.pirateShipCounterProperty()));
                nativeVillageLabel.textProperty().bind(Bindings.concat("Native Village : ", Bindings.size(newPlayer.getNativeVillageMat())));
                islandLabel.textProperty().bind(Bindings.concat("Island : ", Bindings.size(newPlayer.getIslandMat())));
                drawCountLabel.textProperty().bind(Bindings.size(newPlayer.getDraw()).asString());
                discardCountLabel.textProperty().bind(Bindings.concat("Total : ", Bindings.size(newPlayer.getDiscard())));
                yesNoBox.visibleProperty().bind(newPlayer.waitForYesOrNoProperty());
                yesNoBox.managedProperty().bind(newPlayer.waitForYesOrNoProperty());
            }
            refreshHand();
            refreshDiscard();
        };

        currentPlayer.addListener(currentPlayerChangeListener);

        if (currentPlayer.get() != null) {
            currentPlayer.get().getHand().addListener(handCardsListener);
            currentPlayer.get().getDiscard().addListener(discardCardsListener);
            actionsLabel.textProperty().bind(Bindings.concat("Actions : ", currentPlayer.get().numberOfActionsProperty()));
            buysLabel.textProperty().bind(Bindings.concat("Achats : ", currentPlayer.get().numberOfBuysProperty()));
            moneyLabel.textProperty().bind(Bindings.concat("Pièces : ", currentPlayer.get().moneyProperty()));
            pirateShipLabel.textProperty().bind(Bindings.concat("Pirate : ", currentPlayer.get().pirateShipCounterProperty()));
            nativeVillageLabel.textProperty().bind(Bindings.concat("Native Village : ", Bindings.size(currentPlayer.get().getNativeVillageMat())));
            islandLabel.textProperty().bind(Bindings.concat("Island : ", Bindings.size(currentPlayer.get().getIslandMat())));
            drawCountLabel.textProperty().bind(Bindings.size(currentPlayer.get().getDraw()).asString());
            discardCountLabel.textProperty().bind(Bindings.concat("Total : ", Bindings.size(currentPlayer.get().getDiscard())));
            yesNoBox.visibleProperty().bind(currentPlayer.get().waitForYesOrNoProperty());
            yesNoBox.managedProperty().bind(currentPlayer.get().waitForYesOrNoProperty());
        }
        refreshHand();
        refreshDiscard();
    }

    public void refreshHand() {
        handPane.getChildren().clear();
        IPlayer player = currentPlayer.get();
        if (player == null) {
            return;
        }

        for (ICard card : player.getHand()) {
            CardView cardView = new CardView(card);
            cardView.setOnMouseClicked(e -> {
                player.cardInHandWasChosen(card.getName());
            });
            handPane.getChildren().add(cardView);
        }
    }

    public void refreshDiscard() {
        discardVisual.getChildren().clear();
        IPlayer player = currentPlayer.get();
        if (player == null) {
            return;
        }

        if (!player.getDiscard().isEmpty()) {
            ICard topCard = player.getDiscard().get(player.getDiscard().size() - 1);
            CardView cardView = new CardView(topCard);
            discardVisual.getChildren().add(cardView);
            discardVisual.setStyle("-fx-border-color: transparent;");
        } else {
            discardVisual.setStyle("-fx-background-color: transparent; -fx-border-color: gray; -fx-border-width: 2; -fx-border-style: dashed; -fx-border-radius: 5;");
        }
    }
}