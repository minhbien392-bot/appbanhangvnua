package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import connect.Connect;
import model.Product;
import model.ProductDetail;

public class ProductDAO {

    /**
     * Lấy danh sách tất cả sản phẩm, mỗi sản phẩm kèm danh sách chi tiết (màu, size, tồn kho)
     * và tổng tồn kho.
     */
    public List<Product> getAllProducts() {
        String sql = "SELECT p.id, p.name, p.description, p.price, p.main_image, "
                   + "       p.category, p.created_at, "
                   + "       pd.id AS detail_id, pd.color, pd.size, pd.quantity "
                   + "FROM product p "
                   + "LEFT JOIN product_detail pd ON p.id = pd.product_id "
                   + "ORDER BY p.id, pd.id";

        Map<Integer, Product> map = new LinkedHashMap<>();

        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int productId = rs.getInt("id");

                Product p = map.get(productId);
                if (p == null) {
                    p = new Product();
                    p.setId(productId);
                    p.setName(rs.getString("name"));
                    p.setDescription(rs.getString("description"));
                    p.setPrice(rs.getDouble("price"));
                    p.setMainImage(rs.getString("main_image"));
                    p.setCategory(rs.getString("category"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    map.put(productId, p);
                }

                int detailId = rs.getInt("detail_id");
                if (!rs.wasNull()) {
                    ProductDetail d = new ProductDetail();
                    d.setId(detailId);
                    d.setProductId(productId);
                    d.setColor(rs.getString("color"));
                    d.setSize(rs.getString("size"));
                    d.setQuantity(rs.getInt("quantity"));

                    p.getDetails().add(d);
                    p.setTotalStock(p.getTotalStock() + d.getQuantity());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return new ArrayList<>(map.values());
    }

    /**
     * Lấy danh sách các danh mục hiện có trong bảng product
     */
    public List<String> getAllCategories() {
        List<String> list = new ArrayList<>();
        String sql = "SELECT DISTINCT category FROM product "
                   + "WHERE category IS NOT NULL AND category <> '' "
                   + "ORDER BY category";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("category"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Thêm sản phẩm mới vào bảng product, trả về ID tự tăng vừa tạo (-1 nếu thất bại)
     */
    public int insertProduct(Product p) throws SQLException {
        String sql = "INSERT INTO product (name, description, price, main_image, category) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getMainImage());
            ps.setString(5, p.getCategory());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Cập nhật thông tin chung của sản phẩm
     */
    public boolean updateProduct(Product p) throws SQLException {
        String sql = "UPDATE product SET name = ?, description = ?, price = ?, "
                   + "main_image = ?, category = ? WHERE id = ?";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setDouble(3, p.getPrice());
            ps.setString(4, p.getMainImage());
            ps.setString(5, p.getCategory());
            ps.setInt(6, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa sản phẩm theo ID (tự động xóa biến thể nếu chưa phát sinh đơn hàng)
     */
    public boolean deleteProduct(int productId) throws SQLException {
        String sql = "DELETE FROM product WHERE id = ?";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Thêm biến thể màu sắc - size - tồn kho cho sản phẩm
     */
    public int insertProductDetail(ProductDetail d) throws SQLException {
        String sql = "INSERT INTO product_detail (product_id, color, size, quantity) "
                   + "VALUES (?, ?, ?, ?)";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, d.getProductId());
            ps.setString(2, d.getColor());
            ps.setString(3, d.getSize());
            ps.setInt(4, d.getQuantity());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }
        return -1;
    }

    /**
     * Cập nhật biến thể màu sắc - size - tồn kho
     */
    public boolean updateProductDetail(ProductDetail d) throws SQLException {
        String sql = "UPDATE product_detail SET color = ?, size = ?, quantity = ? WHERE id = ?";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, d.getColor());
            ps.setString(2, d.getSize());
            ps.setInt(3, d.getQuantity());
            ps.setInt(4, d.getId());
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Xóa một biến thể sản phẩm
     */
    public boolean deleteProductDetail(int detailId) throws SQLException {
        String sql = "DELETE FROM product_detail WHERE id = ?";
        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, detailId);
            return ps.executeUpdate() > 0;
        }
    }
}