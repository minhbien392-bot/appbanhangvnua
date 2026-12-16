package controller;

import java.util.List;

import dao.ProductDAO;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.Product;
import model.ProductDetail;
import util.ViewUtil;

public class ProductListController {
    @FXML private Label lblCount;
    @FXML private FlowPane productGrid;

    private final ProductDAO productDAO = new ProductDAO();
    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        List<Product> products = productDAO.getAllProducts();
        lblCount.setText(products.isEmpty()
                ? "Chưa có sản phẩm nào."
                : "Tổng cộng " + products.size() + " sản phẩm");
        for (Product p : products) {
            productGrid.getChildren().add(createCard(p));
        }
    }

    private VBox createCard(Product p) {
        StackPane imageBox = new StackPane(ViewUtil.createImage(p.getMainImage(), 248, 220));
        imageBox.getStyleClass().add("image-box");
        imageBox.setMinHeight(220);
        imageBox.setMaxHeight(220);

        if (p.getTotalStock() == 0) {
            Label badge = new Label("Hết hàng");
            badge.getStyleClass().add("badge-out");
            StackPane.setAlignment(badge, Pos.TOP_LEFT);
            StackPane.setMargin(badge, new Insets(10));
            imageBox.getChildren().add(badge);
        }

        Label category = new Label(p.getCategory() == null ? "" : p.getCategory().toUpperCase());
        category.getStyleClass().add("category");

        Label name = new Label(p.getName());
        name.getStyleClass().add("card-title");
        name.setWrapText(true);
        name.setMinHeight(40);

        Label price = new Label(ViewUtil.formatPrice(p.getPrice()));
        price.getStyleClass().add("price");

        Label stock = new Label("Tồn kho: " + p.getTotalStock());
        stock.getStyleClass().add("muted");

        FlowPane variants = new FlowPane(6, 6);
        variants.setPrefWrapLength(216);
        for (ProductDetail d : p.getDetails()) {
            Label chip = new Label(d.getColor() + " / " + d.getSize() + "  " + d.getQuantity());
            chip.getStyleClass().add("chip");
            if (d.getQuantity() == 0) {
                chip.getStyleClass().add("chip-out");
            }
            variants.getChildren().add(chip);
        }

        VBox body = new VBox(6, category, name, price, stock, variants);
        body.setPadding(new Insets(14, 16, 18, 16));

        VBox card = new VBox(imageBox, body);
        card.getStyleClass().add("card");
        card.setPrefWidth(250);
        card.setMaxWidth(250);
        card.setOnMouseClicked(e -> mainController.showProductDetail(p));
        return card;
    }
}