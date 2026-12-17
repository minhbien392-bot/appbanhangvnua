package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import connect.Connect;
import model.StockItem;

/** Truy vấn phục vụ phần Quản lý kho (bảng product_detail). */
public class StockDAO {

    private Connection open() throws SQLException {
        Connection con = Connect.getConnect();
        if (con == null) {
            throw new SQLException("Không kết nối được MySQL. Hãy kiểm tra MySQL đang chạy "
                    + "(cổng 3307) và đã nhập database quanlybanhangvnua.");
        }
        return con;
    }

    /** Kiểm tra số lượng tồn kho: toàn bộ biến thể kèm tên sản phẩm. */
    public List<StockItem> getAll() throws SQLException {
        String sql = "SELECT pd.id, pd.product_id, p.name, p.category, pd.color, pd.size, pd.quantity "
                   + "FROM product_detail pd "
                   + "JOIN product p ON p.id = pd.product_id "
                   + "ORDER BY p.id, pd.id";
        List<StockItem> list = new ArrayList<>();
        try (Connection con = open();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new StockItem(rs.getInt("id"), rs.getInt("product_id"),
                        rs.getString("name"), rs.getString("category"),
                        rs.getString("color"), rs.getString("size"), rs.getInt("quantity")));
            }
        }
        return list;
    }

    /** Cập nhật số lượng hàng: đặt lại tồn kho thành số lượng mới. */
    public void setQuantity(int detailId, int quantity) throws SQLException {
        String sql = "UPDATE product_detail SET quantity = ? WHERE id = ?";
        try (Connection con = open(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, quantity);
            ps.setInt(2, detailId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("Không tìm thấy biến thể sản phẩm (có thể đã bị xóa).");
            }
        }
    }

    /**
     * Nhập thêm hàng: cộng thêm vào tồn kho ngay trong câu UPDATE
     * (an toàn khi có người khác vừa bán hàng), trả về tồn kho mới.
     */
    public int addQuantity(int detailId, int amount) throws SQLException {
        String update = "UPDATE product_detail SET quantity = quantity + ? WHERE id = ?";
        String select = "SELECT quantity FROM product_detail WHERE id = ?";
        try (Connection con = open()) {
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setInt(1, amount);
                ps.setInt(2, detailId);
                if (ps.executeUpdate() == 0) {
                    throw new SQLException("Không tìm thấy biến thể sản phẩm (có thể đã bị xóa).");
                }
            }
            try (PreparedStatement ps = con.prepareStatement(select)) {
                ps.setInt(1, detailId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt(1) : 0;
                }
            }
        }
    }

    public static void main(String[] args) throws SQLException {
        for (StockItem s : new StockDAO().getAll()) {
            System.out.println(s + " - " + s.getStatus());
        }
    }
}
