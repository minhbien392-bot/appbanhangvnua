package util;

import java.io.InputStream;
import java.text.NumberFormat;
import java.util.Locale;

import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ViewUtil {

    public static String formatPrice(double price) {
        return NumberFormat.getIntegerInstance(new Locale("vi", "VN")).format(price) + " đ";
    }

    // Tạo ảnh phủ kín khung width x height (giống object-fit: cover)
    public static Node createImage(String path, double width, double height) {
        if (path != null && !path.isEmpty()) {
            // JavaFX không đọc được webp nên dùng file png cùng tên
            String resource = "/" + path.replace(".webp", ".png");
            System.out.println("Tìm ảnh: " + resource
                    + " -> " + ViewUtil.class.getResource(resource));
            InputStream in = ViewUtil.class.getResourceAsStream(resource);
            if (in != null) {
                Image image = new Image(in);
                if (!image.isError()) {
                    double scale = Math.max(width / image.getWidth(), height / image.getHeight());
                    double w = width / scale;
                    double h = height / scale;
                    ImageView view = new ImageView(image);
                    view.setViewport(new Rectangle2D(
                            (image.getWidth() - w) / 2, (image.getHeight() - h) / 2, w, h));
                    view.setFitWidth(width);
                    view.setFitHeight(height);
                    view.setSmooth(true);
                    return view;
                }
            }
        }
        Label noImage = new Label("Chưa có ảnh");
        noImage.getStyleClass().add("muted");
        return noImage;
    }
}