package model;

public class OrderDetail {
    private int id;
    private int orderId;
    private int productDetailId;
    private int quantity;
    private double price; // giá tại thời điểm mua

    // Các trường chỉ dùng để hiển thị (lấy bằng JOIN, không có trong bảng order_detail)
    private String productName;
    private String color;
    private String size;

    public OrderDetail() {
    }

    public OrderDetail(int productDetailId, int quantity, double price) {
        this.productDetailId = productDetailId;
        this.quantity = quantity;
        this.price = price;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getProductDetailId() {
        return productDetailId;
    }

    public void setProductDetailId(int productDetailId) {
        this.productDetailId = productDetailId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    // Thành tiền = giá x số lượng
    public double getSubtotal() {
        return price * quantity;
    }

    @Override
    public String toString() {
        return "OrderDetail [productDetailId=" + productDetailId + ", quantity=" + quantity
                + ", price=" + price + "]";
    }
}