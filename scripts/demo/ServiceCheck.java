import java.math.BigDecimal;
import java.util.List;
import sportshop.dao.admin.AdminDAO;
import sportshop.dao.customer.CustomerDAO;
import sportshop.dao.order.*;
import sportshop.dao.product.BrandDAO;
import sportshop.dao.product.CategoryDAO;
import sportshop.dto.admin.StockAdjustmentRequest;
import sportshop.dto.auth.AddressRequest;
import sportshop.dto.auth.RegisterRequest;
import sportshop.dto.order.CheckoutRequest;
import sportshop.dto.product.*;
import sportshop.model.admin.Admin;
import sportshop.model.order.Order;
import sportshop.model.order.Payment;
import sportshop.model.product.Brand;
import sportshop.model.product.Category;
import sportshop.service.admin.InventoryService;
import sportshop.service.cart.CartService;
import sportshop.service.customer.AddressService;
import sportshop.service.customer.AuthService;
import sportshop.service.order.CheckoutService;
import sportshop.service.order.OrderService;
import sportshop.service.order.PaymentService;
import sportshop.service.order.VietQr;
import sportshop.service.product.AdminProductService;
import sportshop.service.product.CatalogService;
import sportshop.util.*;

class ServiceCheck {
    static void check(boolean condition) {
        if (!condition) throw new AssertionError();
    }

    static void expectFailure(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected failure");
        } catch (IllegalStateException expected) {
            // Expected rejection.
        }
    }

    public static void main(String[] args) {
        String url = String.valueOf(DBUtil.getEmFactory().getProperties().get("jakarta.persistence.jdbc.url"));
        if (!url.startsWith("jdbc:h2:mem:")) throw new IllegalStateException("Requires in-memory H2");
        try {
            verify();
        } finally {
            DBUtil.getEmFactory().close();
        }
    }

    private static void verify() {
        var catalog = new CatalogService();
        BrandDAO.insert(new Brand("ok", "Sport", ""));
        check(catalog.listBrands().size() == 1);
        var auth = new AuthService();
        var user = auth.register(new RegisterRequest("Demo", "demo@example.org", "0123456789", "demo-pass"));
        check(auth.login("demo@example.org", "demo-pass").userId().equals(user.userId()));
        System.out.println("PASS: registration + login");
        var payments = new PaymentService();
        var order = new Order();
        order.setOrderId("o1");
        order.setStatus("PENDING");
        order.setCustomer(CustomerDAO.findById(user.userId()));
        OrderDAO.insert(order);
        payments.createCod(order);
        expectFailure(() -> payments.confirmPaid("o1"));
        check(PaymentDAO.findByOrderId("o1").getPaymentStatus().equals("UNPAID"));
        check(OrderDAO.updateStatus("o1", "PENDING", "CONFIRMED"));
        check(OrderDAO.updateStatus("o1", "CONFIRMED", "SHIPPING"));
        check(payments.confirmPaid("o1").getPaymentStatus().equals("PAID"));
        check(OrderDAO.findById("o1").getStatus().equals("COMPLETED"));
        System.out.println("PASS: COD and order completion");
        CategoryDAO.insert(new Category("c", null, "Shoes", "shoes"));
        var products = new AdminProductService();
        var price = BigDecimal.valueOf(200000);
        var product = products.create(new ProductRequest("Shoes", "", price, "c", "ok",
                List.of(new VariantRequest(null, "S1", "40", "red", price)), List.of()));
        var variant = product.variants().getFirst().variantId();
        var inventory = new InventoryService();
        var admin = new Admin("demo-admin", "admin@example.org", "unused", "Demo Admin", "0123456788");
        AdminDAO.insert(admin);
        inventory.adjustStock(admin.getUserId(), new StockAdjustmentRequest(variant, "IMPORT", 10, "Nhập kho đầu kỳ"));
        check(inventory.getStock(variant) == 10);
        check(admin.getUserId().equals(inventory.listLogs(variant, "IMPORT", 1, 1).getFirst().adminId()));
        System.out.println("PASS: initial stock imported by admin");
        var cart = new CartService();
        String uid = user.userId();
        check(cart.addToCart(uid, variant, 1).totalUnits() == 1);
        check(cart.updateQuantity(uid, variant, 2).totalUnits() == 2);
        var address = new AddressService().save(uid, null, new AddressRequest("Demo", "0123456789", "Street", "City", true));
        var request = new CheckoutRequest(address.addressId(), List.of(variant), "COD", null, "");
        var checkout = new CheckoutService(payments, inventory);
        check(checkout.preview(uid, request).orderId() == null);
        // Giỏ có 2 sản phẩm, yêu cầu xuất 3 phải hoàn tác cả đơn và thanh toán.
        var stale = new Order();
        stale.setOrderId("stale");
        stale.setStatus("PENDING");
        stale.setCustomer(CustomerDAO.findById(uid));
        stale.setAddressId(address.addressId());
        var payment = new Payment("p-stale", "stale", "COD", null, "UNPAID", null);
        payment.setOrder(stale);
        String cartId = cart.getCart(uid).cartId();
        var logs = List.of(inventory.buildOrderExportLog("stale", variant, 3));
        expectFailure(() -> OrderDAO.placeOrder(stale, payment, cartId, logs));
        check(OrderDAO.findById("stale") == null && PaymentDAO.findByOrderId("stale") == null);
        check(cart.getCart(uid).totalUnits() == 2 && inventory.getStock(variant) == 10);
        check(OrderDAO.findByCustomerId(uid).size() == 1);
        var placed = checkout.placeOrder(uid, request);
        check(cart.getCart(uid).totalUnits() == 0 && inventory.getStock(variant) == 8);
        var orders = new OrderService(inventory);
        orders.cancel(uid, placed.orderId(), false);
        check(inventory.getStock(variant) == 10);
        expectFailure(() -> orders.cancel(uid, placed.orderId(), false));
        check(inventory.getStock(variant) == 10);
        System.out.println("PASS: product, cart, checkout rollback, place order and cancel once");

        if (VietQr.enabled()) {
            cart.addToCart(uid, variant, 2);
            var qr = checkout.placeOrder(uid, new CheckoutRequest(
                    address.addressId(), List.of(variant), VietQr.METHOD, null, ""));
            String id = qr.orderId();
            String url = VietQr.image(id, qr.total());
            check(url.contains("?amount=" + qr.total().toBigIntegerExact()
                    + "&addInfo=" + VietQr.reference(id)));
            expectFailure(() -> orders.cancel(uid, id, false));
            check("PENDING".equals(OrderDAO.findById(id).getStatus()) && inventory.getStock(variant) == 8);
            orders.cancel(uid, id, true);
            check("CANCELLED".equals(OrderDAO.findById(id).getStatus()) && inventory.getStock(variant) == 10);
            expectFailure(() -> PaymentDAO.confirmTransferAndOrder(id));
            System.out.println("PASS: VietQR amount, reference, cancellation, stock and late confirmation");
        }
    }
}
