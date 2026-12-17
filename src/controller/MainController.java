package controller;

import java.io.IOException;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import model.Product;

public class MainController {
    @FXML private StackPane contentArea;
    @FXML private Button btnProducts;
    @FXML private Button btnManage;
    @FXML private Button btnStock;
    @FXML private Button btnSales;

    @FXML
    private void initialize() {
        showProducts();
    }

    @FXML
    public void showProducts() {
        setActive(btnProducts);
        ProductListController controller = load("/view/products.fxml");
        controller.setMainController(this);
    }

    public void showProductDetail(Product product) {
        ProductDetailController controller = load("/view/product-detail.fxml");
        controller.setMainController(this);
        controller.setProduct(product);
    }

    // Các bạn khác thay showComingSoon(...) bằng load("/view/ten-file.fxml")
    @FXML
    private void showManage() {
        setActive(btnManage);
        load("/view/product-manage.fxml");
    }

    @FXML
    private void showStock() {
        setActive(btnStock);
        showComingSoon("Quản lý kho");
    }

    @FXML
    private void showSales() {
        setActive(btnSales);
        showComingSoon("Bán hàng");
        load("/view/ban-hang.fxml");
    }

    // Nạp file fxml vào vùng nội dung và trả về controller của file đó
    private <T> T load(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(path));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
            return loader.getController();
        } catch (IOException e) {
            throw new IllegalStateException("Không nạp được " + path, e);
        }
    }

    private void showComingSoon(String name) {
        contentArea.getChildren().setAll(new Label(name + " đang được phát triển"));
    }

    private void setActive(Button active) {
        for (Button b : new Button[] { btnProducts, btnManage, btnStock, btnSales }) {
            b.getStyleClass().remove("active");
        }
        active.getStyleClass().add("active");
    }
}
