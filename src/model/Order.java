package model;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private int id;
    private String customerName;
    private String phone;
    private String address;
    private double totalAmount;
    private String status;
    private Timestamp orderDate;

    // Danh sách dòng chi tiết của đơn hàng
    private List<OrderDetail> items = new ArrayList<>();

    public Order() {
    }

    public Order(String customerName, String phone, String address) {
        this.customerName = customerName;
        this.phone = phone;
        this.address = address;
        this.status = "Moi";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(Timestamp orderDate) {
        this.orderDate = orderDate;
    }

    public List<OrderDetail> getItems() {
        return items;
    }

    public void setItems(List<OrderDetail> items) {
        this.items = items;
    }

    // Tính tổng tiền từ các dòng chi tiết (chức năng của bạn phụ trách bán hàng)
    public void calculateTotal() {
        double sum = 0;
        for (OrderDetail item : items) {
            sum += item.getSubtotal();
        }
        this.totalAmount = sum;
    }

    @Override
    public String toString() {
        return "Order [id=" + id + ", customerName=" + customerName
                + ", totalAmount=" + totalAmount + ", status=" + status + "]";
    }
}