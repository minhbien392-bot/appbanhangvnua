package controller;

import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import model.Product;
import model.ProductDetail;
import util.ViewUtil;

public class ProductDetailController {
    @FXML private StackPane imageBox;
    @FXML private Label lblCategory;
    @FXML private Label lblName;
    @FXML private Label lblPrice;
    @FXML private Label lblStock;
    @FXML private Label lblDescription;
    @FXML private TableView<ProductDetail> tblDetails;
    @FXML private TableColumn<ProductDetail, String> colColor;
    @FXML private TableColumn<ProductDetail, String> colSize;
    @FXML private TableColumn<ProductDetail, Integer> colQuantity;
    @FXML private TableColumn<ProductDetail, String> colStatus;

    private MainController mainController;

    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    @FXML
    private void initialize() {
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colStatus.setCellValueFactory(cell -> new ReadOnlyStringWrapper(
                cell.getValue().getQuantity() == 0 ? "Hết hàng" : "Còn hàng"));
        tblDetails.setPlaceholder(new Label("Sản phẩm chưa có biến thể"));
    }

    public void setProduct(Product p) {
        imageBox.getChildren().setAll(ViewUtil.createImage(p.getMainImage(), 300, 390));
        lblCategory.setText(p.getCategory() == null ? "" : p.getCategory().toUpperCase());
        lblName.setText(p.getName());
        lblPrice.setText(ViewUtil.formatPrice(p.getPrice()));
        lblStock.setText("Tổng tồn kho: " + p.getTotalStock());
        lblDescription.setText(p.getDescription());
        tblDetails.setItems(FXCollections.observableArrayList(p.getDetails()));
    }

    @FXML
    private void goBack() {
        mainController.showProducts();
    }
}