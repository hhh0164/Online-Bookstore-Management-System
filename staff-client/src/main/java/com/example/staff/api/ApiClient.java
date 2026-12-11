package com.example.staff.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApiClient {

    private final String baseUrl;
    private final HttpClient http;
    private final ObjectMapper mapper;

    public ApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.http = HttpClient.newBuilder()
                .cookieHandler(new CookieManager())
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.mapper = new ObjectMapper().registerModule(new JavaTimeModule());
    }

    public StaffUser login(String loginId, String password) throws IOException, InterruptedException {
        JsonNode data = post("/api/auth/login", Map.of("loginId", loginId, "password", password));
        return new StaffUser(
                data.get("staffId").asLong(),
                data.get("loginId").asText(),
                data.get("name").asText(),
                data.get("role").asText());
    }

    public long createBook(String isbn, String title, long publisherId, BigDecimal price)
            throws IOException, InterruptedException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("isbn", isbn);
        body.put("title", title);
        body.put("publisherId", publisherId);
        body.put("price", price);
        body.put("status", "ON_SALE");
        JsonNode data = post("/api/books", body);
        return data.get("id").asLong();
    }

    public List<BookRow> listBooks(String keyword) throws IOException, InterruptedException {
        StringBuilder path = new StringBuilder("/api/books?status=ON_SALE&size=100");
        if (keyword != null && !keyword.isBlank()) {
            path.append("&keyword=").append(encode(keyword));
        }
        JsonNode page = getData(path.toString());
        List<BookRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new BookRow(
                    n.get("bookId").asLong(),
                    n.get("isbn").asText(),
                    n.get("title").asText(),
                    n.hasNonNull("stockQty") ? n.get("stockQty").asInt() : 0,
                    n.hasNonNull("price") ? n.get("price").decimalValue() : BigDecimal.ZERO));
        }
        return rows;
    }

    public List<InventoryRow> listInventory(boolean lowStockOnly)
            throws IOException, InterruptedException {
        String path = "/api/inventory?size=100";
        if (lowStockOnly) {
            path += "&lowStock=true";
        }
        JsonNode page = getData(path);
        return mapInventory(page.get("items"));
    }

    public void scanLowStockShortages() throws IOException, InterruptedException {
        post("/api/inventory/scan-low-stock", Map.of());
    }

    public void adjustInventory(long bookId, int changeQty) throws IOException, InterruptedException {
        post("/api/inventory/" + bookId + "/adjust", Map.of("changeQty", changeQty, "reason", "店员调整"));
    }

    public List<ShortageRow> listShortages(String status) throws IOException, InterruptedException {
        String path = "/api/shortages?size=100";
        if (status != null && !status.isBlank()) {
            path += "&status=" + encode(status);
        }
        JsonNode page = getData(path);
        List<ShortageRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new ShortageRow(
                    n.get("shortageId").asLong(),
                    n.get("bookId").asLong(),
                    n.get("isbn").asText(),
                    n.get("title").asText(),
                    n.get("quantity").asInt(),
                    n.get("status").asText(),
                    n.hasNonNull("customerName") ? n.get("customerName").asText() : ""));
        }
        return rows;
    }

    public long registerShortage(long bookId, int quantity, String note)
            throws IOException, InterruptedException {
        JsonNode data = post(
                "/api/shortages",
                Map.of("bookId", bookId, "quantity", quantity, "source", "MANUAL", "note", note));
        return data.get("shortageId").asLong();
    }

    public PoCreated purchaseFromShortage(long shortageId, long supplierId, BigDecimal unitPrice)
            throws IOException, InterruptedException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("supplierId", supplierId);
        if (unitPrice != null) {
            body.put("unitPrice", unitPrice);
        }
        body.put("expectedDate", LocalDate.now().plusDays(5).toString());
        JsonNode data = post("/api/shortages/" + shortageId + "/purchase", body);
        return new PoCreated(data.get("poId").asLong(), data.get("poNo").asText());
    }

    public List<PoRow> listPurchaseOrders() throws IOException, InterruptedException {
        JsonNode page = getData("/api/purchase-orders?size=50");
        List<PoRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new PoRow(
                    n.get("poId").asLong(),
                    n.get("poNo").asText(),
                    n.get("supplierName").asText(),
                    n.get("status").asText(),
                    n.get("totalAmount").decimalValue()));
        }
        return rows;
    }

    public JsonNode getPurchaseOrderDetail(long poId) throws IOException, InterruptedException {
        return getData("/api/purchase-orders/" + poId);
    }

    public ReceiveResult receivePurchase(long poId, List<ReceiveLine> lines)
            throws IOException, InterruptedException {
        List<Map<String, Object>> items = new ArrayList<>();
        for (ReceiveLine line : lines) {
            items.add(Map.of("poItemId", line.poItemId(), "quantity", line.quantity()));
        }
        JsonNode data = post("/api/purchase-orders/" + poId + "/receive", Map.of("items", items, "note", "Swing到货"));
        return new ReceiveResult(
                data.get("receiptNo").asText(),
                data.get("poStatus").asText());
    }

    public List<SupplierRow> listSuppliers() throws IOException, InterruptedException {
        JsonNode page = getData("/api/suppliers?size=50&status=ACTIVE");
        List<SupplierRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new SupplierRow(
                    n.get("supplierId").asLong(),
                    n.get("name").asText(),
                    n.hasNonNull("phone") ? n.get("phone").asText() : "",
                    n.hasNonNull("status") ? n.get("status").asText() : "ACTIVE"));
        }
        return rows;
    }

    public List<OrderRow> listOrders(String status, String paymentStatus)
            throws IOException, InterruptedException {
        StringBuilder path = new StringBuilder("/api/orders?size=50");
        if (status != null && !status.isBlank()) {
            path.append("&status=").append(encode(status));
        }
        if (paymentStatus != null && !paymentStatus.isBlank()) {
            path.append("&paymentStatus=").append(encode(paymentStatus));
        }
        JsonNode page = getData(path.toString());
        List<OrderRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new OrderRow(
                    n.get("orderId").asLong(),
                    n.get("orderNo").asText(),
                    n.get("customerName").asText(),
                    n.get("status").asText(),
                    n.get("paymentStatus").asText(),
                    n.get("payableAmount").decimalValue()));
        }
        return rows;
    }

    public ShipResult shipOrder(long orderId, String carrier, String trackingNo)
            throws IOException, InterruptedException {
        JsonNode data = post(
                "/api/orders/" + orderId + "/ship",
                Map.of("carrier", carrier, "trackingNo", trackingNo, "note", "Swing发货"));
        return new ShipResult(
                data.get("shipmentId").asLong(),
                data.get("orderStatus").asText(),
                data.get("paymentStatus").asText());
    }

    public void cancelOrder(long orderId) throws IOException, InterruptedException {
        post("/api/orders/" + orderId + "/cancel", Map.of());
    }

    public void createSupplier(String name, String phone) throws IOException, InterruptedException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", name);
        body.put("phone", phone);
        body.put("status", "ACTIVE");
        post("/api/suppliers", body);
    }

    public List<SupplierBookRow> listSupplierBooks(long supplierId) throws IOException, InterruptedException {
        JsonNode data = getData("/api/suppliers/" + supplierId + "/books");
        List<SupplierBookRow> rows = new ArrayList<>();
        for (JsonNode n : data) {
            rows.add(new SupplierBookRow(
                    n.get("bookId").asLong(),
                    n.get("isbn").asText(),
                    n.get("title").asText(),
                    n.get("supplyPrice").decimalValue()));
        }
        return rows;
    }

    public void upsertSupplierBook(long supplierId, long bookId, BigDecimal supplyPrice)
            throws IOException, InterruptedException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("supplyPrice", supplyPrice);
        body.put("leadTimeDays", 5);
        body.put("minOrderQty", 1);
        body.put("available", true);
        put("/api/suppliers/" + supplierId + "/books/" + bookId, body);
    }

    public List<CustomerRow> listCustomers() throws IOException, InterruptedException {
        JsonNode page = getData("/api/customers?size=100&status=ACTIVE");
        List<CustomerRow> rows = new ArrayList<>();
        for (JsonNode n : page.get("items")) {
            rows.add(new CustomerRow(
                    n.get("customerId").asLong(),
                    n.get("loginId").asText(),
                    n.get("name").asText(),
                    n.get("balance").decimalValue(),
                    n.hasNonNull("creditLevelName") ? n.get("creditLevelName").asText() : ""));
        }
        return rows;
    }

    public RechargeResult rechargeCustomer(long customerId, BigDecimal amount)
            throws IOException, InterruptedException {
        JsonNode data = post(
                "/api/customers/" + customerId + "/recharge",
                Map.of("amount", amount, "note", "Swing柜台充值"));
        return new RechargeResult(data.get("balance").decimalValue(), data.get("txnId").asLong());
    }

    public List<CreditLevelRow> listCreditLevels() throws IOException, InterruptedException {
        JsonNode data = getData("/api/credit-levels");
        List<CreditLevelRow> rows = new ArrayList<>();
        for (JsonNode n : data) {
            rows.add(new CreditLevelRow(
                    n.get("levelId").asInt(),
                    n.get("levelName").asText(),
                    n.get("discountRate").decimalValue(),
                    n.get("canOverdraft").asInt() == 1,
                    n.hasNonNull("overdraftLimit") ? n.get("overdraftLimit").decimalValue() : null));
        }
        return rows;
    }

    public void changeCustomerCreditLevel(long customerId, int creditLevelId)
            throws IOException, InterruptedException {
        put("/api/customers/" + customerId + "/credit-level",
                Map.of("creditLevelId", creditLevelId));
    }

    private List<InventoryRow> mapInventory(JsonNode items) {
        List<InventoryRow> rows = new ArrayList<>();
        for (JsonNode n : items) {
            rows.add(new InventoryRow(
                    n.get("bookId").asLong(),
                    n.get("isbn").asText(),
                    n.get("title").asText(),
                    n.get("stockQty").asInt(),
                    n.get("safetyStock").asInt()));
        }
        return rows;
    }

    private JsonNode getData(String path) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .GET()
                .header("Accept", "application/json")
                .build();
        return send(req);
    }

    private JsonNode post(String path, Object body) throws IOException, InterruptedException {
        return jsonRequest("POST", path, body);
    }

    private JsonNode put(String path, Object body) throws IOException, InterruptedException {
        return jsonRequest("PUT", path, body);
    }

    private JsonNode jsonRequest(String method, String path, Object body)
            throws IOException, InterruptedException {
        String json = mapper.writeValueAsString(body);
        HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .method(method, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .build();
        return send(req);
    }

    private JsonNode send(HttpRequest req) throws IOException, InterruptedException {
        HttpResponse<String> resp = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        JsonNode root = mapper.readTree(resp.body());
        String code = root.has("code") ? root.get("code").asText() : "OK";
        if (resp.statusCode() == 401 || "UNAUTHORIZED".equals(code)) {
            throw new ApiException("请先登录或 Session 已过期");
        }
        if (!"OK".equals(code)) {
            String msg = root.has("message") ? root.get("message").asText() : "请求失败";
            throw new ApiException(msg);
        }
        return root.get("data");
    }

    private static String encode(String s) {
        return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    public record StaffUser(long staffId, String loginId, String name, String role) {
    }

    public record BookRow(long bookId, String isbn, String title, int stockQty, BigDecimal price) {
    }

    public record InventoryRow(long bookId, String isbn, String title, int stockQty, int safetyStock) {
    }

    public record ShortageRow(
            long shortageId, long bookId, String isbn, String title, int quantity, String status, String customerName) {
    }

    public record SupplierRow(long supplierId, String name, String phone, String status) {
    }

    public record PoRow(long poId, String poNo, String supplierName, String status, BigDecimal totalAmount) {
    }

    public record PoCreated(long poId, String poNo) {
    }

    public record ReceiveLine(long poItemId, int quantity) {
    }

    public record ReceiveResult(String receiptNo, String poStatus) {
    }

    public record OrderRow(
            long orderId,
            String orderNo,
            String customerName,
            String status,
            String paymentStatus,
            BigDecimal payableAmount) {
    }

    public record ShipResult(long shipmentId, String orderStatus, String paymentStatus) {
    }

    public record SupplierBookRow(long bookId, String isbn, String title, BigDecimal supplyPrice) {
    }

    public record CustomerRow(
            long customerId, String loginId, String name, BigDecimal balance, String creditLevelName) {
    }

    public record RechargeResult(BigDecimal balance, long txnId) {
    }

    public record CreditLevelRow(
            int levelId, String levelName, BigDecimal discountRate,
            boolean canOverdraft, BigDecimal overdraftLimit) {
    }
}