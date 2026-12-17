package controller;

import java.math.BigInteger;
import java.sql.SQLException;
import java.util.List;

import dao.StockDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import model.StockItem;

/**
 * Quản lý kho: cập nhật số lượng hàng, nhập thêm hàng,
 * kiểm tra số lượng tồn kho, cảnh báo khi sản phẩm hết hàng.
 */
public class StockController {
    private static final int MAX_QUANTITY = 1_000_000;
    private static final String ALL = "Tất cả";

    @FXML private Label lblSummary;
    @FXML private Label lblBanner;
    @FXML private Label lblSelected;
    @FXML private Label lblMessage;
    @FXML private TextField txtSearch;
    @FXML private TextField txtQuantity;
    @FXML private ComboBox<String> cboFilter;
    @FXML private TableView<StockItem> tblStock;
    @FXML private TableColumn<StockItem, String> colProduct;
    @FXML private TableColumn<StockItem, String> colCategory;
    @FXML private TableColumn<StockItem, String> colColor;
    @FXML private TableColumn<StockItem, String> colSize;
    @FXML private TableColumn<StockItem, Integer> colQuantity;
    @FXML private TableColumn<StockItem, String> colStatus;

    private final StockDAO stockDAO = new StockDAO();
    private final ObservableList<StockItem> all = FXCollections.observableArrayList();
    private final FilteredList<StockItem> filtered = new FilteredList<>(all, s -> true);

    @FXML
    private void initialize() {
        colProduct.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colColor.setCellValueFactory(new PropertyValueFactory<>("color"));
        colSize.setCellValueFactory(new PropertyValueFactory<>("size"));
        colQuantity.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        // Chia độ rộng cột theo tỉ lệ bề rộng bảng (cột Sản phẩm rộng nhất)
        bindWidth(colProduct, 0.35);
        bindWidth(colCategory, 0.15);
        bindWidth(colColor, 0.15);
        bindWidth(colSize, 0.08);
        bindWidth(colQuantity, 0.10);
        bindWidth(colStatus, 0.12);

        SortedList<StockItem> sorted = new SortedList<>(filtered);
        sorted.comparatorProperty().bind(tblStock.comparatorProperty());
        tblStock.setItems(sorted);
        tblStock.setPlaceholder(new Label("Không có sản phẩm phù hợp"));

        // Tô màu dòng: đỏ = hết hàng, vàng = sắp hết
        tblStock.setRowFactory(tv -> new TableRow<StockItem>() {
            @Override
            protected void updateItem(StockItem item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("stock-row-out", "stock-row-low");
                if (!empty && item != null) {
                    if (item.isOut()) getStyleClass().add("stock-row-out");
                    else if (item.isLow()) getStyleClass().add("stock-row-low");
                }
            }
        });

        cboFilter.getItems().addAll(ALL, "Còn hàng", "Sắp hết", "Hết hàng");
        cboFilter.setValue(ALL);
        txtSearch.textProperty().addListener((o, oldV, newV) -> applyFilter());
        cboFilter.valueProperty().addListener((o, oldV, newV) -> applyFilter());

        tblStock.getSelectionModel().selectedItemProperty().addListener((o, oldV, item) ->
                lblSelected.setText(item == null
                        ? "Chọn một dòng trong bảng để cập nhật số lượng"
                        : "Đang chọn: " + item.getFullName() + "  (tồn kho: " + item.getQuantity() + ")"));
        lblSelected.setText("Chọn một dòng trong bảng để cập nhật số lượng");

        lblBanner.managedProperty().bind(lblBanner.visibleProperty());
        lblBanner.setVisible(false);

        reload(-1);
    }

    private void bindWidth(TableColumn<StockItem, ?> col, double ratio) {
        col.prefWidthProperty().bind(tblStock.widthProperty().multiply(ratio));
        col.setResizable(false);
    }

    // ---------- Kiểm tra tồn kho ----------

    /** Nạp lại dữ liệu từ MySQL; keepId = id biến thể cần chọn lại sau khi nạp (-1: không chọn). */
    private void reload(int keepId) {
        try {
            List<StockItem> items = stockDAO.getAll();
            all.setAll(items);
        } catch (SQLException e) {
            all.clear();
            setMessage("Lỗi cơ sở dữ liệu: " + e.getMessage(), false);
        }
        updateSummary();
        if (keepId >= 0) {
            for (StockItem s : tblStock.getItems()) {
                if (s.getDetailId() == keepId) {
                    tblStock.getSelectionModel().select(s);
                    tblStock.scrollTo(s);
                    break;
                }
            }
        }
    }

    private void applyFilter() {
        String keyword = txtSearch.getText() == null ? "" : txtSearch.getText().trim().toLowerCase();
        String status = cboFilter.getValue();
        filtered.setPredicate(s -> {
            boolean okStatus = status == null || ALL.equals(status) || status.equals(s.getStatus());
            boolean okText = keyword.isEmpty()
                    || s.getProductName().toLowerCase().contains(keyword)
                    || s.getColor().toLowerCase().contains(keyword)
                    || s.getSize().toLowerCase().contains(keyword)
                    || (s.getCategory() != null && s.getCategory().toLowerCase().contains(keyword));
            return okStatus && okText;
        });
    }

    // ---------- Cảnh báo hết hàng ----------

    private void updateSummary() {
        int out = 0, low = 0;
        StringBuilder names = new StringBuilder();
        for (StockItem s : all) {
            if (s.isOut()) {
                if (out < 3) names.append(out == 0 ? "" : "; ").append(s.getFullName());
                out++;
            } else if (s.isLow()) {
                low++;
            }
        }
        lblSummary.setText(all.size() + " biến thể  ·  " + out + " hết hàng  ·  " + low + " sắp hết (từ 1 đến "
                + StockItem.LOW_STOCK + ")");

        lblBanner.getStyleClass().removeAll("stock-banner-out", "stock-banner-low");
        if (out > 0) {
            lblBanner.setText("⚠ CẢNH BÁO: " + out + " biến thể đã HẾT HÀNG – " + names
                    + (out > 3 ? "; và " + (out - 3) + " mục khác" : ""));
            lblBanner.getStyleClass().add("stock-banner-out");
            lblBanner.setVisible(true);
        } else if (low > 0) {
            lblBanner.setText("Lưu ý: " + low + " biến thể sắp hết hàng (tồn kho từ 1 đến "
                    + StockItem.LOW_STOCK + ").");
            lblBanner.getStyleClass().add("stock-banner-low");
            lblBanner.setVisible(true);
        } else {
            lblBanner.setVisible(false);
        }
    }

    // ---------- Nhập thêm hàng / Cập nhật số lượng ----------

    @FXML
    private void addStock() {
        StockItem item = selected();
        if (item == null) return;
        int n = readQuantity();
        if (n < 0) return;
        if (n == 0) {
            setMessage("Số lượng nhập thêm phải lớn hơn 0.", false);
            return;
        }
        if ((long) item.getQuantity() + n > MAX_QUANTITY) {
            setMessage("Tồn kho sau khi nhập vượt quá " + MAX_QUANTITY + ".", false);
            return;
        }
        try {
            int newQty = stockDAO.addQuantity(item.getDetailId(), n);
            txtQuantity.clear();
            reload(item.getDetailId());
            setMessage("Đã nhập thêm " + n + " – tồn kho mới của " + item.getFullName() + ": " + newQty, true);
        } catch (SQLException e) {
            setMessage("Lỗi cơ sở dữ liệu: " + e.getMessage(), false);
        }
    }

    @FXML
    private void updateStock() {
        StockItem item = selected();
        if (item == null) return;
        int n = readQuantity();
        if (n < 0) return;
        try {
            stockDAO.setQuantity(item.getDetailId(), n);
            txtQuantity.clear();
            reload(item.getDetailId());
            setMessage("Đã cập nhật tồn kho của " + item.getFullName() + " thành " + n + ".", true);
            if (n == 0) {
                Alert alert = new Alert(AlertType.WARNING, item.getFullName() + " đã HẾT HÀNG!");
                alert.setTitle("Cảnh báo hết hàng");
                alert.setHeaderText(null);
                alert.showAndWait();
            }
        } catch (SQLException e) {
            setMessage("Lỗi cơ sở dữ liệu: " + e.getMessage(), false);
        }
    }

    // ---------- Hàm hỗ trợ ----------

    private StockItem selected() {
        StockItem item = tblStock.getSelectionModel().getSelectedItem();
        if (item == null) setMessage("Hãy chọn một dòng trong bảng trước.", false);
        return item;
    }

    /** Đọc số lượng từ ô nhập; trả về -1 (kèm thông báo lỗi) nếu không hợp lệ. */
    private int readQuantity() {
        String text = txtQuantity.getText() == null ? "" : txtQuantity.getText().trim();
        BigInteger n;
        try {
            n = new BigInteger(text);
        } catch (NumberFormatException e) {
            setMessage("Số lượng phải là số nguyên (ví dụ: 20).", false);
            return -1;
        }
        if (n.signum() < 0) {
            setMessage("Số lượng không được âm.", false);
            return -1;
        }
        if (n.compareTo(BigInteger.valueOf(MAX_QUANTITY)) > 0) {
            setMessage("Số lượng không được vượt quá " + MAX_QUANTITY + ".", false);
            return -1;
        }
        return n.intValue();
    }

    private void setMessage(String text, boolean ok) {
        lblMessage.getStyleClass().removeAll("stock-msg-ok", "stock-msg-err");
        lblMessage.getStyleClass().add(ok ? "stock-msg-ok" : "stock-msg-err");
        lblMessage.setText(text);
    }
}
