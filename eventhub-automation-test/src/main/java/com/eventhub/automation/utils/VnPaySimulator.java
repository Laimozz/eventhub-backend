package com.eventhub.automation.utils;

import com.eventhub.automation.config.ConfigurationManager;
import org.testng.SkipException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Duration;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Simulates the VNPay Sandbox callbacks so payment flows can be tested without a real card.
 * It signs callbacks exactly like the backend's VnPayService (sorted, URL-encoded query,
 * HMAC-SHA512 with the sandbox hash secret), so the backend's signature checks are exercised.
 */
public final class VnPaySimulator {

    public static final String RESPONSE_SUCCESS = "00";
    public static final String RESPONSE_PAYMENT_EXPIRED = "11";
    public static final String RESPONSE_CUSTOMER_CANCELED = "24";
    public static final String TRANSACTION_SUCCESS = "00";
    public static final String TRANSACTION_FAILED = "02";

    private static final ZoneId VNPAY_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter VNPAY_DATE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    private final String hashSecret;
    private final Map<String, String> paymentRequest;

    private VnPaySimulator(String hashSecret, Map<String, String> paymentRequest) {
        this.hashSecret = hashSecret;
        this.paymentRequest = paymentRequest;
    }

    /** Builds a simulator from the VNPay payment URL that EventHub redirected the browser to. */
    public static VnPaySimulator fromPaymentUrl(String paymentUrl) {
        String secret = ConfigurationManager.getVnpayHashSecret();
        if (secret.isBlank()) {
            throw new SkipException("Chưa cấu hình VNPAY_HASH_SECRET cho bộ test (biến môi trường, "
                    + "-Dvnpay.hash.secret hoặc file .env của backend) nên không thể giả lập callback VNPay.");
        }
        int queryStart = paymentUrl.indexOf('?');
        if (queryStart < 0) {
            throw new IllegalArgumentException("URL thanh toán VNPay không có tham số: " + paymentUrl);
        }
        Map<String, String> params = new TreeMap<>();
        for (String pair : paymentUrl.substring(queryStart + 1).split("&")) {
            int eq = pair.indexOf('=');
            if (eq > 0) {
                params.put(URLDecoder.decode(pair.substring(0, eq), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(eq + 1), StandardCharsets.UTF_8));
            }
        }
        return new VnPaySimulator(secret, params);
    }

    public String getAmount() {
        return paymentRequest.get("vnp_Amount");
    }

    public String getTransactionReference() {
        return paymentRequest.get("vnp_TxnRef");
    }

    /** Builds the signed callback query VNPay would send for the given result. */
    public String signedResultQuery(String responseCode, String transactionStatus) {
        return signedResultQueryWithAmount(responseCode, transactionStatus, paymentRequest.get("vnp_Amount"));
    }

    /** Builds a signed callback query with a custom vnp_Amount (e.g. to test amount tampering rejection). */
    public String signedResultQueryWithAmount(String responseCode, String transactionStatus, String vnpAmount) {
        Map<String, String> result = new TreeMap<>();
        result.put("vnp_TmnCode", paymentRequest.get("vnp_TmnCode"));
        result.put("vnp_TxnRef", paymentRequest.get("vnp_TxnRef"));
        result.put("vnp_Amount", vnpAmount);
        result.put("vnp_ResponseCode", responseCode);
        result.put("vnp_TransactionStatus", transactionStatus);
        result.put("vnp_BankCode", "NCB");
        result.put("vnp_OrderInfo", paymentRequest.getOrDefault("vnp_OrderInfo", "Thanh toan booking"));
        if (RESPONSE_SUCCESS.equals(responseCode)) {
            result.put("vnp_TransactionNo", String.valueOf(ThreadLocalRandom.current().nextLong(10_000_000L, 99_999_999L)));
            result.put("vnp_PayDate", ZonedDateTime.now(VNPAY_ZONE).format(VNPAY_DATE));
        }
        String query = result.entrySet().stream()
                .map(entry -> encode(entry.getKey()) + "=" + encode(entry.getValue()))
                .collect(Collectors.joining("&"));
        return query + "&vnp_SecureHash=" + sign(query);
    }

    /** Builds a callback query with a tampered 128-hex vnp_SecureHash to test signature verification. */
    public String tamperedSignatureQuery(String responseCode, String transactionStatus) {
        String valid = signedResultQuery(responseCode, transactionStatus);
        int hashIdx = valid.lastIndexOf("&vnp_SecureHash=");
        String prefix = valid.substring(0, hashIdx + "&vnp_SecureHash=".length());
        String originalHash = valid.substring(hashIdx + "&vnp_SecureHash=".length());
        char flipped = originalHash.charAt(0) == 'a' ? 'b' : 'a';
        return prefix + flipped + originalHash.substring(1);
    }

    /**
     * Sends the server-to-server IPN to the backend and returns the response body
     * (for example {"RspCode":"00","Message":"Confirm Success"}).
     */
    public String sendIpn(String signedQuery) {
        URI uri = URI.create(ConfigurationManager.getApiBaseUrl() + "/api/payments/vnpay/ipn?" + signedQuery);
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(20)).GET().build();
        try {
            HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException e) {
            throw new IllegalStateException("Không gọi được IPN backend tại " + ConfigurationManager.getApiBaseUrl()
                    + ": " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Bị gián đoạn khi gọi IPN backend", e);
        }
    }

    /** Return URL on the EventHub frontend that VNPay redirects the browser to. */
    public String returnUrl(String signedQuery) {
        return ConfigurationManager.getBaseUrl() + "/customer/payment-result?" + signedQuery;
    }

    private String sign(String value) {
        try {
            Mac mac = Mac.getInstance("HmacSHA512");
            mac.init(new SecretKeySpec(hashSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA512"));
            return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Không khởi tạo được chữ ký HMAC-SHA512", e);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
