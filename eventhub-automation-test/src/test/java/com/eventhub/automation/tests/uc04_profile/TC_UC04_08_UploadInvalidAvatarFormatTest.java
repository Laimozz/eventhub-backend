package com.eventhub.automation.tests.uc04_profile;

import com.eventhub.automation.pages.ProfilePage;
import com.eventhub.automation.utils.AuthTestData;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TC_UC04_08_UploadInvalidAvatarFormatTest extends ProfileTestSupport {

    @Test(description = "TC_UC04_08: Tải ảnh đại diện thất bại khi chọn tệp không phải định dạng ảnh JPG/PNG")
    public void testUploadInvalidAvatarFormat() throws IOException {
        ProfilePage profilePage = loginAndOpenEditProfile();
        String originalAvatarUrl = getOriginalProfile().avatarUrl();

        Path tempTextFile = Files.createTempFile("invalid_avatar_", ".txt");
        try {
            Files.writeString(tempTextFile, "Not an image file", StandardCharsets.UTF_8);

            // Chọn tệp .txt không hợp lệ vào input file avatar
            profilePage.selectAvatarFile(tempTextFile.toAbsolutePath().toString());

            String toast = profilePage.waitForToastText();
            Assert.assertTrue(toast.contains(MSG_AVATAR_INVALID_FORMAT),
                    "Phải hiển thị thông báo lỗi định dạng ảnh không hợp lệ, thực tế: " + toast);

            AuthTestData.ProfileRecord dbAfter = AuthTestData.findProfileByEmail(getOriginalProfile().email());
            Assert.assertEquals(dbAfter.avatarUrl(), originalAvatarUrl,
                    "avatar_url trong CSDL không được thay đổi khi chọn tệp sai định dạng");
        } finally {
            Files.deleteIfExists(tempTextFile);
        }
    }
}

