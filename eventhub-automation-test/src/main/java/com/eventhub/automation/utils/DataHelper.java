package com.eventhub.automation.utils;

import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;

public class DataHelper {
    private static final Random random = new Random();
    private static final AtomicLong SEQUENCE = new AtomicLong(1);

    public static String generateRandomEmail() {
        return "auto_" + System.currentTimeMillis() + "_" + SEQUENCE.getAndIncrement() + "@eventhub.test";
    }

    public static String generateRandomPhone() {
        return "09" + String.format("%08d", random.nextInt(100000000));
    }

    public static String generateRandomName() {
        String[] firstNames = {"Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Vũ", "Đặng", "Bùi"};
        String[] middleNames = {"Văn", "Thị", "Hải", "Đăng", "Minh", "Quốc", "Gia"};
        String[] lastNames = {"Nam", "Phúc", "Bảo", "Anh", "Vy", "Hân", "Linh", "Khang"};
        return firstNames[random.nextInt(firstNames.length)] + " " +
               middleNames[random.nextInt(middleNames.length)] + " " +
               lastNames[random.nextInt(lastNames.length)];
    }
}

