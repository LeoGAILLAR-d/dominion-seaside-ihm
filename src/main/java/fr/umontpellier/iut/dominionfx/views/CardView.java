package fr.umontpellier.iut.dominionfx.views;

import fr.umontpellier.iut.dominionfx.ICard;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;

public class CardView extends Pane {

    public static final ObjectProperty<ICard> hoveredCardProperty = new SimpleObjectProperty<>();

    private ICard card;
    private ImageView imageView;

    public CardView(ICard card) {
        this.card = card;

        String nomImage = card.getName().replace(" ", "") + ".jpg";
        String cheminImage = "images/cards/" + nomImage;

        Image imageCarte = null;
        try {
            imageCarte = new Image(getClass().getClassLoader().getResourceAsStream(cheminImage));
        } catch (NullPointerException e) {
            System.err.println("Image introuvable : " + cheminImage);
        }

        imageView = new ImageView(imageCarte);
        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);

        this.getChildren().add(imageView);
        this.getStyleClass().add("card-view");

        this.setOnMouseEntered(e -> hoveredCardProperty.set(card));
        this.setOnMouseExited(e -> hoveredCardProperty.set(null));
    }

    public ICard getCard() {
        return card;
    }
}