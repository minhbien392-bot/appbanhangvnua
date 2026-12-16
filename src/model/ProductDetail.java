package model;

public class ProductDetail {
    private int id;
    private int productId;
    private String color;
    private String size;
    private int quantity; // số lượng tồn kho

    public ProductDetail() {
    }

    public ProductDetail(int id, int productId, String color, String size, int quantity) {
        this.id = id;
        this.productId = productId;
        this.color = color;
        this.size = size;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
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

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return "ProductDetail [id=" + id + ", color=" + color + ", size=" + size
                + ", quantity=" + quantity + "]";
    }
}