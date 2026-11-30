package br.com.caixeiro.view;

import javafx.scene.Group;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Visual representation of the postal delivery truck.
 */
public class PostalTruckView extends Group {
    private static final double TRUCK_SCALE = 0.8;

    public PostalTruckView() {
        Rectangle body = new Rectangle(-48, -24, 72, 42);
        body.setArcWidth(10);
        body.setArcHeight(10);
        body.setFill(Color.web("#FFD400"));
        body.setStroke(Color.web("#FFF4A3"));
        body.setStrokeWidth(3);

        Polygon cabin = new Polygon(
                24.0, -24.0,
                42.0, -24.0,
                58.0, -6.0,
                58.0, 18.0,
                24.0, 18.0
        );
        cabin.setFill(Color.web("#FFD400"));
        cabin.setStroke(Color.web("#FFF4A3"));
        cabin.setStrokeWidth(3);

        Polygon window = new Polygon(
                30.0, -19.0,
                40.0, -19.0,
                50.0, -7.0,
                30.0, -7.0
        );
        window.setFill(Color.web("#2563EB"));

        Rectangle stripe = new Rectangle(-44, 4, 62, 7);
        stripe.setFill(Color.web("#E53935"));

        Text brand = new Text(-40, -2, "CORREIOS");
        brand.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        brand.setFill(Color.web("#172033"));

        Circle frontWheel = new Circle(44, 20, 9);
        Circle backWheel = new Circle(-30, 20, 9);

        for (Circle wheel : new Circle[]{frontWheel, backWheel}) {
            wheel.setFill(Color.web("#172033"));
            wheel.setStroke(Color.WHITE);
            wheel.setStrokeWidth(3);
        }

        Group truck = new Group(
                body,
                cabin,
                window,
                stripe,
                brand,
                frontWheel,
                backWheel
        );

        truck.setScaleX(TRUCK_SCALE);
        truck.setScaleY(TRUCK_SCALE);

        getChildren().add(truck);

        setManaged(false);
        setMouseTransparent(true);
        setVisible(true);
        setOpacity(1.0);
    }
}
