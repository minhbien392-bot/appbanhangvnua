package model;

/**
 * Một dòng trong kho = một biến thể sản phẩm (sản phẩm + màu + size) và số lượng tồn.
 * Dữ liệu lấy từ bảng product_detail JOIN product.
 */
public class StockItem {
    // Tồn kho từ 1 đến LOW_STOCK được coi là "sắp hết"
    public static final int LOW_STOCK = 5;

    private int detailId;       // product_detail.id
    private int productId;
    private String productName;
    private String category;
    private String color;
    private String size;
    private int quantity;

    public StockItem(int detailId, int productId, String productName, String category,
                     String color, String size, int quantity) {
        this.detailId = detailId;
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.color = color;
        this.size = size;
        this.quantity = quantity;
    }

    public int getDetailId() { return detailId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public String getCategory() { return category; }
    public String getColor() { return color; }
    public String getSize() { return size; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public boolean isOut() { return quantity <= 0; }
    public boolean isLow() { return quantity > 0 && quantity <= LOW_STOCK; }

    public String getStatus() {
        return isOut() ? "Hết hàng" : (isLow() ? "Sắp hết" : "Còn hàng");
    }

    /** Tên đầy đủ để hiển thị trong thông báo, ví dụ: Áo thun basic cotton – Trắng / S */
    public String getFullName() {
        return productName + " – " + color + " / " + size;
    }

    @Override
    public String toString() {
        return "StockItem [detailId=" + detailId + ", " + getFullName() + ", quantity=" + quantity + "]";
    }
}
