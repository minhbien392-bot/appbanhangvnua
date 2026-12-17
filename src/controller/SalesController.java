package controller;

import java.util.List;

import dao.ProductDAO;
import dao.BanHangDAO;

import model.Product;
import model.ProductDetail;
import model.Order;
import model.OrderDetail;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;

import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;

import javafx.scene.control.cell.PropertyValueFactory;

public class BanHangController {

    @FXML
    private TableView<Product> tableSanPham;

    @FXML
    private TableColumn<Product, Integer> colMaSP;

    @FXML
    private TableColumn<Product, String> colTenSP;

    @FXML
    private TableColumn<Product, Double> colGia;

    @FXML
    private TableColumn<Product, Integer> colTonKho;

    @FXML
    private ComboBox<ProductDetail> cbBienThe;

    @FXML
    private TextField txtSoLuong;

    @FXML
    private TableView<OrderDetail> tableGioHang;

    @FXML
    private TableColumn<OrderDetail, String> colGioTen;

    @FXML
    private TableColumn<OrderDetail, String> colGioBienThe;

    @FXML
    private TableColumn<OrderDetail, Integer> colGioSL;

    @FXML
    private TableColumn<OrderDetail, Double> colGioGia;

    @FXML
    private TableColumn<OrderDetail, Double> colGioTien;

    @FXML
    private TextField txtTenKH;

    @FXML
    private TextField txtSDT;

    @FXML
    private TextField txtDiaChi;

    @FXML
    private Label lblTongTien;

    private ProductDAO productDAO = new ProductDAO();

    private BanHangDAO banHangDAO = new BanHangDAO();

    private ObservableList<Product> dsSanPham =
            FXCollections.observableArrayList();

    private ObservableList<OrderDetail> gioHang =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        /* Cấu hình bảng sản phẩm */
        colMaSP.setCellValueFactory(
                new PropertyValueFactory<Product, Integer>("id"));

        colTenSP.setCellValueFactory(
                new PropertyValueFactory<Product, String>("name"));

        colGia.setCellValueFactory(
                new PropertyValueFactory<Product, Double>("price"));

        colTonKho.setCellValueFactory(
                new PropertyValueFactory<Product, Integer>("totalStock"));

        /* Cấu hình bảng giỏ hàng */    
        colGioTen.setCellValueFactory(
                new PropertyValueFactory<OrderDetail, String>("productName"));

        colGioBienThe.setCellValueFactory(
                new PropertyValueFactory<OrderDetail, String>("color"));

        colGioSL.setCellValueFactory(
                new PropertyValueFactory<OrderDetail, Integer>("quantity"));

        colGioGia.setCellValueFactory(
                new PropertyValueFactory<OrderDetail, Double>("price"));

        colGioTien.setCellValueFactory(
                new PropertyValueFactory<OrderDetail, Double>("subtotal"));

        tableSanPham.setItems(dsSanPham);
        tableGioHang.setItems(gioHang);

        /* Khi chọn sản phẩm thì tải các biến thể */
        tableSanPham.getSelectionModel()
                .selectedItemProperty()
                .addListener((obs, oldValue, newValue) -> {

                    cbBienThe.getItems().clear();

                    if (newValue != null) {
                        cbBienThe.getItems().addAll(
                                newValue.getDetails());
                    }
                });

        taiDanhSach();
    }

    /* Tải danh sách sản phẩm từ MySQL */
    @FXML
    public void taiDanhSach() {

        dsSanPham.clear();

        List<Product> list = productDAO.getAllProducts();

        if (list != null) {
            dsSanPham.addAll(list);
        }
    }

    /* Thêm sản phẩm vào giỏ */
    @FXML
    public void themVaoGio() {

        Product sp = tableSanPham.getSelectionModel()
                .getSelectedItem();

        ProductDetail detail = cbBienThe.getValue();

        if (sp == null) {
            thongBao("Vui long chon san pham!");
            return;
        }

        if (detail == null) {
            thongBao("Vui long chon bien the!");
            return;
        }

        int soLuong;

        try {
            soLuong = Integer.parseInt(txtSoLuong.getText());
        } catch (Exception e) {
            thongBao("So luong khong hop le!");
            return;
        }

        if (soLuong <= 0) {
            thongBao("So luong phai lon hon 0!");
            return;
        }

        if (soLuong > detail.getQuantity()) {
            thongBao("Khong du hang trong kho!");
            return;
        }

        /* Nếu biến thể đã có trong giỏ thì cộng số lượng */
        for (OrderDetail item : gioHang) {

            if (item.getProductDetailId() == detail.getId()) {

                int tongSL = item.getQuantity() + soLuong;

                if (tongSL > detail.getQuantity()) {
                    thongBao("So luong vuot qua ton kho!");
                    return;
                }

                item.setQuantity(tongSL);

                tableGioHang.refresh();
                capNhatTongTien();

                txtSoLuong.clear();

                return;
            }
        }

        /* Tạo dòng mới trong giỏ hàng */
        OrderDetail item = new OrderDetail(
                detail.getId(),
                soLuong,
                sp.getPrice()
        );

        item.setProductName(sp.getName());

        item.setColor(
                detail.getColor() + " / " + detail.getSize()
        );

        gioHang.add(item);

        tableGioHang.refresh();

        capNhatTongTien();

        txtSoLuong.clear();
    }

    /* Xóa sản phẩm khỏi giỏ */
    @FXML
    public void xoaKhoiGio() {

        OrderDetail item = tableGioHang.getSelectionModel()
                .getSelectedItem();

        if (item == null) {
            thongBao("Vui long chon san pham can xoa!");
            return;
        }

        gioHang.remove(item);

        capNhatTongTien();
    }

    /* Tính tổng tiền giỏ hàng */
    private void capNhatTongTien() {

        double tongTien = 0;

        for (OrderDetail item : gioHang) {
            tongTien += item.getSubtotal();
        }

        lblTongTien.setText(
                String.format("%,.0f VND", tongTien)
        );
    }

    /* Xác nhận bán hàng */
    @FXML
    public void xacNhanBanHang() {

        if (gioHang.isEmpty()) {
            thongBao("Gio hang dang rong!");
            return;
        }

        String tenKH = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        String diaChi = txtDiaChi.getText().trim();

        if (tenKH.isEmpty() || sdt.isEmpty()
                || diaChi.isEmpty()) {

            thongBao("Vui long nhap day du thong tin khach hang!");
            return;
        }

        Order order = new Order(
                tenKH,
                sdt,
                diaChi
        );

        order.getItems().addAll(gioHang);

        order.calculateTotal();

        try {

            int maDonHang = banHangDAO.banHang(order);

            thongBao(
                    "Ban hang thanh cong!\n"
                    + "Ma don hang: " + maDonHang
                    + "\nTong tien: "
                    + String.format("%,.0f VND",
                            order.getTotalAmount())
            );

            /* Xóa giỏ sau khi bán thành công */
            gioHang.clear();

            txtTenKH.clear();
            txtSDT.clear();
            txtDiaChi.clear();

            txtSoLuong.clear();

            capNhatTongTien();

            /* Tải lại số lượng tồn kho */
            taiDanhSach();

            cbBienThe.getItems().clear();

        } catch (Exception e) {

            thongBao("Ban hang that bai!\n" + e.getMessage());
        }
    }

    /* Hiển thị thông báo */
    private void thongBao(String noiDung) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Thong bao");
        alert.setHeaderText(null);
        alert.setContentText(noiDung);

        alert.showAndWait();
    }
}
