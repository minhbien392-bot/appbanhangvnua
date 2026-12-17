
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import connect.Connect;
import model.Order;
import model.OrderDetail;

public class BanHangDAO {

    public int banHang(Order order) throws SQLException {

        if (order == null || order.getItems() == null
                || order.getItems().isEmpty()) {
            throw new SQLException("Gio hang rong!");
        }

        order.calculateTotal();

        Connection con = Connect.getConnect();

        if (con == null) {
            throw new SQLException("Khong ket noi duoc MySQL!");
        }

        try {
            con.setAutoCommit(false);

            /* Tạo đơn hàng */
            String sqlOrder =
                "INSERT INTO orders "
                + "(customer_name, phone, address, total_amount, status) "
                + "VALUES (?, ?, ?, ?, ?)";

            int orderId;

            try (PreparedStatement ps = con.prepareStatement(
                    sqlOrder, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, order.getCustomerName());
                ps.setString(2, order.getPhone());
                ps.setString(3, order.getAddress());
                ps.setDouble(4, order.getTotalAmount());
                ps.setString(5, "Moi");

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException("Khong tao duoc don hang!");
                    }
                    orderId = rs.getInt(1);
                }
            }

            /* kiểm tra tồn kho và dữ liệu */
            String sqlCheck =
                "SELECT quantity FROM product_detail "
                + "WHERE id = ? FOR UPDATE";

            /* Cập nhật tồn kho */
            String sqlUpdate =
                "UPDATE product_detail "
                + "SET quantity = quantity - ? "
                + "WHERE id = ? AND quantity >= ?";

            /* Lưu chi tiết đơn hàng */
            String sqlDetail =
                "INSERT INTO order_detail "
                + "(order_id, product_detail_id, quantity, price) "
                + "VALUES (?, ?, ?, ?)";

            try (PreparedStatement psCheck = con.prepareStatement(sqlCheck);
                 PreparedStatement psUpdate = con.prepareStatement(sqlUpdate);
                 PreparedStatement psDetail = con.prepareStatement(sqlDetail)) {

                for (OrderDetail item : order.getItems()) {

                    if (item.getQuantity() <= 0) {
                        throw new SQLException("So luong khong hop le!");
                    }

                    psCheck.setInt(1, item.getProductDetailId());

                    int tonKho;

                    try (ResultSet rs = psCheck.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Khong tim thay bien the san pham!"
                            );
                        }
                        tonKho = rs.getInt("quantity");
                    }

                    if (item.getQuantity() > tonKho) {
                        throw new SQLException(
                            "Khong du hang trong kho!"
                        );
                    }

                    psUpdate.setInt(1, item.getQuantity());
                    psUpdate.setInt(2, item.getProductDetailId());
                    psUpdate.setInt(3, item.getQuantity());

                    if (psUpdate.executeUpdate() != 1) {
                        throw new SQLException(
                            "Cap nhat ton kho that bai!"
                        );
                    }

                    psDetail.setInt(1, orderId);
                    psDetail.setInt(2, item.getProductDetailId());
                    psDetail.setInt(3, item.getQuantity());
                    psDetail.setDouble(4, item.getPrice());

                    psDetail.executeUpdate();

                    item.setOrderId(orderId);
                }
            }

            con.commit();

            order.setId(orderId);

            return orderId;

        } catch (SQLException e) {

            con.rollback();
            throw e;

        } finally {

            con.close();
        }
    }
}
