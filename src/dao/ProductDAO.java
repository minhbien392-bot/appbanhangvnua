package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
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
     * và tổng tồn kho. Chỉ dùng 1 câu truy vấn JOIN để tránh gọi CSDL nhiều lần.
     */
    public List<Product> getAllProducts() {
        String sql = "SELECT p.id, p.name, p.description, p.price, p.main_image, "
                   + "       p.category, p.created_at, "
                   + "       pd.id AS detail_id, pd.color, pd.size, pd.quantity "
                   + "FROM product p "
                   + "LEFT JOIN product_detail pd ON p.id = pd.product_id "
                   + "ORDER BY p.id, pd.id";

        // LinkedHashMap giữ đúng thứ tự sản phẩm theo id
        Map<Integer, Product> map = new LinkedHashMap<>();

        try (Connection con = Connect.getConnect();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int productId = rs.getInt("id");

                // Nếu chưa có sản phẩm này trong map thì tạo mới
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

                // Sản phẩm chưa có chi tiết thì detail_id sẽ là NULL (do LEFT JOIN)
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

    public static void main(String[] args) {
        for (Product p : new ProductDAO().getAllProducts()) {
            System.out.println(p + " - tồn kho: " + p.getTotalStock());
            for (ProductDetail d : p.getDetails()) {
                System.out.println("    " + d);
            }
        }
    }
}