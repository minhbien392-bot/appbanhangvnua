package controller;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import dao.ProductDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.FileChooser;
import model.Product;
import model.ProductDetail;
import util.ViewUtil;

public class ProductManageController {

    @FXML private Label lblSummary;
    @FXML private TextField txtSearch;
    @FXML private ComboBox<String> cbFilterCategory;

    @FXML private TableView<Product> tblProducts;
    @FXML private TableColumn<Product, Integer> colId;
    @FXML private TableColumn<Product, String> colName;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, Double> colPrice;
    @FXML private TableColumn<Product, Integer> colStock;

    @FXML private Label lblFormTitle;
    @FXML private Label lblProductId;
    @FXML private StackPane imagePreviewBox;
    @FXML private TextField txtImage;
    @FXML private TextField txtName;
    @FXML private ComboBox<String> cbCategory;
    @FXML private TextField txtPrice;
    @FXML private TextArea txtDescription;

    @FXML private Button btnAddProduct;
    @FXML private Button btnUpdateProduct;
    @FXML private Button btnDeleteProduct;

    @FXML private Label lblVariantHint;
    @FXML private TableView<ProductDetail> tblVariants;
    @FXML private TableColumn<ProductDetail, String> colVarColor;
    @FXML private TableColumn<ProductDetail, String> colVarSize;
    @FXML private TableColumn<ProductDetail, Integer> colVarQty;

    @FXML private TextField txtVarColor;
    @FXML private TextField txtVarSize;
    @FXML private TextField txtVarQty;

    @FXML private Button btnAddVar;
    @FXML private Button btnUpdateVar;
    @FXML private Button btnDeleteVar;

    private final ProductDAO productDAO = new ProductDAO();
    private final ObservableList<Product> masterProducts = FXCollections.observableArrayList();
    private FilteredList<Product> filteredProducts;

    private final ObservableList<ProductDetail> variantList = FXCollections.observableArrayList();

    private Product selectedProduct;
    private ProductDetail selectedVariant;

    @FXML
    private void initialize() {
        setupProductTable();
        setupVariantTable();
        setupFilters();
        loadData(null);
        updateImagePreview(null);
    }

    private void setupProductTable() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("totalStock"));

        // Định dạng cột giá bán theo chuẩn VNUA Shop
        colPrice.setCellFactory(col -> new TableCell<Product, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(ViewUtil.formatPrice(price));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #1f2937;");
                }
            }
        });

        // Cảnh báo tồn kho thấp (<= 10) hoặc hết hàng (= 0)
        colStock.setCellFactory(col -> new TableCell<Product, Integer>() {
            @Override
            protected void updateItem(Integer stock, boolean empty) {
                super.updateItem(stock, empty);
                if (empty || stock == null) {
                    setText(null);
                    setStyle("");
                } else if (stock == 0) {
                    setText("0 (Hết hàng)");
                    setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                } else if (stock <= 10) {
                    setText(stock + " (Sắp hết)");
                    setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                } else {
                    setText(String.valueOf(stock));
                    setStyle("-fx-text-fill: #059669; -fx-font-weight: bold;");
                }
            }
        });

        tblProducts.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                populateProductForm(newVal);
            }
        });
    }

    private void setupVariantTable() {
        colVarColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colVarSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colVarQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));

        tblVariants.setItems(variantList);
        tblVariants.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            selectedVariant = newVal;
            if (newVal != null) {
                txtVarColor.setText(newVal.getColor());
                txtVarSize.setText(newVal.getSize());
                txtVarQty.setText(String.valueOf(newVal.getQuantity()));
                btnUpdateVar.setDisable(false);
                btnDeleteVar.setDisable(false);
            } else {
                btnUpdateVar.setDisable(true);
                btnDeleteVar.setDisable(true);
            }
        });
    }

    private void setupFilters() {
        filteredProducts = new FilteredList<>(masterProducts, p -> true);
        tblProducts.setItems(filteredProducts);

        txtSearch.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());
        cbFilterCategory.valueProperty().addListener((obs, oldVal, newVal) -> applyFilter());
    }

    private void applyFilter() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String category = cbFilterCategory.getValue();

        filteredProducts.setPredicate(p -> {
            boolean matchCategory = (category == null || category.equals("Tất cả danh mục"))
                    || (p.getCategory() != null && p.getCategory().equalsIgnoreCase(category));

            boolean matchKeyword = keyword.isEmpty()
                    || (p.getName() != null && p.getName().toLowerCase().contains(keyword))
                    || String.valueOf(p.getId()).equals(keyword);

            return matchCategory && matchKeyword;
        });

        lblSummary.setText("Hiển thị " + filteredProducts.size() + " / " + masterProducts.size() + " sản phẩm");
    }

    private void loadData(Integer selectProductId) {
        List<Product> products = productDAO.getAllProducts();
        masterProducts.setAll(products);

        // Nạp danh sách danh mục
        Set<String> categories = new LinkedHashSet<>(Arrays.asList(
                "Áo thun", "Áo sơ mi", "Áo polo", "Áo khoác",
                "Quần jean", "Quần kaki", "Quần short", "Váy đầm"
        ));
        categories.addAll(productDAO.getAllCategories());

        String currentFilter = cbFilterCategory.getValue();
        ObservableList<String> filterItems = FXCollections.observableArrayList();
        filterItems.add("Tất cả danh mục");
        filterItems.addAll(categories);
        cbFilterCategory.setItems(filterItems);
        cbFilterCategory.setValue(currentFilter != null && filterItems.contains(currentFilter)
                ? currentFilter : "Tất cả danh mục");

        cbCategory.setItems(FXCollections.observableArrayList(categories));
        applyFilter();

        if (selectProductId != null) {
            for (Product p : masterProducts) {
                if (p.getId() == selectProductId) {
                    tblProducts.getSelectionModel().select(p);
                    populateProductForm(p);
                    break;
                }
            }
        }
    }

    private void populateProductForm(Product p) {
        selectedProduct = p;
        lblFormTitle.setText("Cập nhật sản phẩm");
        lblProductId.setText("Mã: #" + p.getId());
        txtName.setText(p.getName());
        cbCategory.setValue(p.getCategory());
        txtPrice.setText(String.format("%.0f", p.getPrice()));
        txtImage.setText(p.getMainImage() != null ? p.getMainImage() : "");
        txtDescription.setText(p.getDescription() != null ? p.getDescription() : "");
        updateImagePreview(p.getMainImage());

        btnAddProduct.setDisable(true);
        btnUpdateProduct.setDisable(false);
        btnDeleteProduct.setDisable(false);

        // Nạp biến thể màu/size của sản phẩm đang chọn
        variantList.setAll(p.getDetails());
        clearVariantInputs();
        btnAddVar.setDisable(false);
        lblVariantHint.setText("Đang quản lý SP #" + p.getId() + " (" + variantList.size() + " biến thể)");
    }

    @FXML
    private void handleClearProductForm() {
        selectedProduct = null;
        tblProducts.getSelectionModel().clearSelection();

        lblFormTitle.setText("Thêm sản phẩm mới");
        lblProductId.setText("Mã: Tự động");
        txtName.clear();
        cbCategory.setValue(null);
        txtPrice.clear();
        txtImage.clear();
        txtDescription.clear();
        updateImagePreview(null);

        btnAddProduct.setDisable(false);
        btnUpdateProduct.setDisable(true);
        btnDeleteProduct.setDisable(true);

        variantList.clear();
        clearVariantInputs();
        btnAddVar.setDisable(true);
        lblVariantHint.setText("Lưu sản phẩm trước để thêm màu/size");
    }

    private void clearVariantInputs() {
        selectedVariant = null;
        tblVariants.getSelectionModel().clearSelection();
        txtVarColor.clear();
        txtVarSize.clear();
        txtVarQty.clear();
        btnUpdateVar.setDisable(true);
        btnDeleteVar.setDisable(true);
    }

    @FXML
    private void handleRefresh() {
        txtSearch.clear();
        cbFilterCategory.setValue("Tất cả danh mục");
        loadData(selectedProduct != null ? selectedProduct.getId() : null);
    }

    @FXML
    private void handleChooseImage() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Chọn ảnh sản phẩm");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Tệp hình ảnh", "*.png", "*.jpg", "*.jpeg", "*.webp")
        );
        File file = chooser.showOpenDialog(txtImage.getScene().getWindow());
        if (file != null) {
            try {
                // Copy ảnh vào src/images và bin/images để ViewUtil hiển thị ngay lập tức
                String fileName = file.getName();
                Path srcDir = Paths.get("src", "images");
                Files.createDirectories(srcDir);
                Files.copy(file.toPath(), srcDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

                Path binDir = Paths.get("bin", "images");
                if (Files.exists(Paths.get("bin"))) {
                    Files.createDirectories(binDir);
                    Files.copy(file.toPath(), binDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                }

                String dbPath = "images/" + fileName;
                txtImage.setText(dbPath);
                updateImagePreview(dbPath);
            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR, "Lỗi chọn ảnh", "Không thể sao chép tệp ảnh: " + e.getMessage());
            }
        }
    }

    private void updateImagePreview(String path) {
        imagePreviewBox.getChildren().setAll(ViewUtil.createImage(path, 82, 82));
    }

    @FXML
    private void handleAddProduct() {
        Product p = validateAndBuildProduct();
        if (p == null) return;

        try {
            int newId = productDAO.insertProduct(p);
            if (newId > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công",
                        "Đã thêm sản phẩm mới! Bạn có thể thêm các biến thể Màu/Size ở khung bên dưới.");
                loadData(newId);
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cơ sở dữ liệu", e.getMessage());
        }
    }

    @FXML
    private void handleUpdateProduct() {
        if (selectedProduct == null) return;
        Product p = validateAndBuildProduct();
        if (p == null) return;
        p.setId(selectedProduct.getId());

        try {
            if (productDAO.updateProduct(p)) {
                showAlert(Alert.AlertType.INFORMATION, "Thành công", "Đã cập nhật thông tin sản phẩm!");
                loadData(p.getId());
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Lỗi cập nhật", e.getMessage());
        }
    }

    @FXML
    private void handleDeleteProduct() {
        if (selectedProduct == null) return;

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Xác nhận xóa");
        confirm.setHeaderText("Xóa sản phẩm: " + selectedProduct.getName());
        confirm.setContentText("Toàn bộ biến thể màu sắc/size của sản phẩm này cũng sẽ bị xóa. Bạn chắc chắn chứ?");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                if (productDAO.deleteProduct(selectedProduct.getId())) {
                    showAlert(Alert.AlertType.INFORMATION, "Đã xóa", "Đã xóa sản phẩm thành công!");
                    handleClearProductForm();
                    loadData(null);
                }
            } catch (SQLException e) {
                if (e.getErrorCode() == 1451) {
                    showAlert(Alert.AlertType.WARNING, "Không thể xóa",
                            "Sản phẩm này đã phát sinh đơn hàng trong hệ thống nên không thể xóa!");
                } else {
                    showAlert(Alert.AlertType.ERROR, "Lỗi xóa sản phẩm", e.getMessage());
                }
            }
        }
    }

    @FXML
    private void handleAddVariant() {
        if (selectedProduct == null) return;
        ProductDetail d = validateAndBuildVariant();
        if (d == null) return;
        d.setProductId(selectedProduct.getId());

        try {
            if (productDAO.insertProductDetail(d) > 0) {
                loadData(selectedProduct.getId());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                showAlert(Alert.AlertType.WARNING, "Trùng biến thể",
                        "Màu '" + d.getColor() + "' và Size '" + d.getSize() + "' đã tồn tại cho sản phẩm này!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi thêm biến thể", e.getMessage());
            }
        }
    }

    @FXML
    private void handleUpdateVariant() {
        if (selectedProduct == null || selectedVariant == null) return;
        ProductDetail d = validateAndBuildVariant();
        if (d == null) return;
        d.setId(selectedVariant.getId());
        d.setProductId(selectedProduct.getId());

        try {
            if (productDAO.updateProductDetail(d)) {
                loadData(selectedProduct.getId());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                showAlert(Alert.AlertType.WARNING, "Trùng biến thể",
                        "Cặp màu sắc và kích cỡ này đã tồn tại!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi sửa biến thể", e.getMessage());
            }
        }
    }

    @FXML
    private void handleDeleteVariant() {
        if (selectedProduct == null || selectedVariant == null) return;

        try {
            if (productDAO.deleteProductDetail(selectedVariant.getId())) {
                loadData(selectedProduct.getId());
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {
                showAlert(Alert.AlertType.WARNING, "Không thể xóa",
                        "Biến thể này đã nằm trong hóa đơn bán hàng nên không thể xóa!");
            } else {
                showAlert(Alert.AlertType.ERROR, "Lỗi xóa biến thể", e.getMessage());
            }
        }
    }

    private Product validateAndBuildProduct() {
        String name = txtName.getText() == null ? "" : txtName.getText().trim();
        String category = cbCategory.getValue() == null ? "" : cbCategory.getValue().trim();
        String priceText = txtPrice.getText() == null ? "" : txtPrice.getText().trim().replace(",", "");
        String image = txtImage.getText() == null ? "" : txtImage.getText().trim();
        String desc = txtDescription.getText() == null ? "" : txtDescription.getText().trim();

        if (name.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập tên sản phẩm!");
            txtName.requestFocus();
            return null;
        }
        if (category.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng chọn hoặc nhập danh mục!");
            cbCategory.requestFocus();
            return null;
        }

        double price;
        try {
            price = Double.parseDouble(priceText);
            if (price < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Sai định dạng", "Giá bán phải là số hợp lệ (lớn hơn hoặc bằng 0)!");
            txtPrice.requestFocus();
            return null;
        }

        Product p = new Product();
        p.setName(name);
        p.setCategory(category);
        p.setPrice(price);
        p.setMainImage(image.isEmpty() ? null : image);
        p.setDescription(desc);
        return p;
    }

    private ProductDetail validateAndBuildVariant() {
        String color = txtVarColor.getText() == null ? "" : txtVarColor.getText().trim();
        String size = txtVarSize.getText() == null ? "" : txtVarSize.getText().trim().toUpperCase();
        String qtyText = txtVarQty.getText() == null ? "" : txtVarQty.getText().trim();

        if (color.isEmpty() || size.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Thiếu thông tin", "Vui lòng nhập đầy đủ Màu sắc và Size!");
            return null;
        }

        int qty;
        try {
            qty = Integer.parseInt(qtyText);
            if (qty < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Sai định dạng", "Số lượng tồn kho phải là số nguyên >= 0!");
            txtVarQty.requestFocus();
            return null;
        }

        ProductDetail d = new ProductDetail();
        d.setColor(color);
        d.setSize(size);
        d.setQuantity(qty);
        return d;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}