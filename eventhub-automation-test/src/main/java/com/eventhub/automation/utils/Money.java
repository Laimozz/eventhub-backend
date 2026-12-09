package com.eventhub.automation.utils;

/** Chuyển chuỗi tiền hiển thị theo định dạng vi-VN (ví dụ "1.400.000 ₫") về số VND. */
public final class Money {

    private Money() {
    }

    public static long parse(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Chuỗi tiền rỗng");
        }
        // vi-VN dùng '.' phân tách hàng nghìn và ',' cho phần thập phân; giá vé là số nguyên VND.
        String integerPart = text.split(",")[0].replaceAll("[^0-9]", "");
        if (integerPart.isEmpty()) {
            throw new IllegalArgumentException("Không đọc được số tiền từ: '" + text + "'");
        }
        return Long.parseLong(integerPart);
    }
}
