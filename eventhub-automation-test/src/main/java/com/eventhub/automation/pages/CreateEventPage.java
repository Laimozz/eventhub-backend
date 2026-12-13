package com.eventhub.automation.pages;

import com.eventhub.automation.config.ConfigurationManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Page Object cho luồng 3 bước Tạo sự kiện mới (/organizer/events/new/* - CreateEventPage.tsx).
 */
public class CreateEventPage extends BasePage {

    // 1x1 transparent PNG hợp lệ dùng làm ảnh mẫu khi upload ảnh bìa / thumbnail / loại vé
    private static final byte[] SAMPLE_PNG_BYTES = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+ip1sAAAAASUVORK5CYII=");
    private static Path cachedSamplePng;

    // Header & common controls
    private final By pageTitle = By.xpath("//h1[contains(text(), 'Tạo sự kiện mới')]");
    private final By editPageTitle = By.xpath("//h1[contains(text(), 'Chỉnh sửa sự kiện')]");
    private final By cannotEditHeading = By.xpath("//h2[normalize-space()='Sự kiện không thể chỉnh sửa']");
    private final By btnCancelChanges = By.xpath("//footer//button[contains(., 'Hủy bỏ thay đổi')]");
    private final By btnConfirmDiscardEdit = By.xpath("//dialog[@open]//button[contains(., 'Bỏ thay đổi và về chi tiết')]");
    private final By errorBanner = By.cssSelector("p[role='alert'], p[class*='errorBanner']");
    private final By fieldErrors = By.cssSelector("p[class*='fieldError'][role='alert']");
    private final By draftNotice = By.cssSelector("p[role='status'], p[class*='notice']");
    private final By btnSaveDraft = By.xpath("//button[contains(., 'Lưu bản nháp')]");
    private final By btnPreview = By.xpath("//button[contains(., 'Xem trước')]");
    private final By previewDialog = By.cssSelector("dialog[open]");
    private final By btnCloseDialog = By.cssSelector("dialog[open] button[aria-label='Đóng']");

    // Step 1: Thông tin sự kiện
    private final By nameInput = By.id("name");
    private final By descriptionInput = By.id("description");
    private final By cityInput = By.id("city");
    private final By capacityInput = By.id("capacity");
    private final By addressInput = By.id("address");
    private final By startTimeInput = By.id("startTime");
    private final By endTimeInput = By.id("endTime");
    private final By bannerFileInput = By.id("bannerImage-file");
    private final By thumbnailFileInput = By.id("thumbnailImage-file");
    private final By btnNextStep2 = By.xpath("//button[contains(., 'Tiếp tục: Bước 2')]");

    // Step 2: Danh mục & Khách mời
    private final By categoryStepTitle = By.xpath("//h2[contains(text(), 'Danh mục sự kiện')]");
    private final By categorySelect = By.id("categoryId");
    private final By noCategoriesNote = By.xpath("//p[contains(., 'Chưa có danh mục')]");
    private final By btnAddGuest = By.xpath("//button[contains(., 'Thêm khách mời')]");
    private final By guestNameInput = By.id("guest-name");
    private final By guestRoleInput = By.id("guest-role");
    private final By guestDescInput = By.id("guest-description");
    private final By btnSaveGuest = By.xpath("//dialog[@open]//button[contains(., 'Lưu khách mời')]");
    private final By guestCards = By.cssSelector("article[class*='guestCard']");
    private final By btnNextStep3 = By.xpath("//button[contains(., 'Tiếp tục: Bước 3')]");

    // Step 3: Loại vé & Gửi duyệt
    private final By ticketsStepTitle = By.xpath("//h2[contains(text(), 'Danh sách loại vé phát hành')]");
    private final By btnAddTicket = By.xpath("//button[contains(., 'Thêm loại vé mới') or normalize-space()='Thêm loại vé']");
    private final By ticketNameInput = By.id("ticket-name");
    private final By ticketPriceInput = By.id("ticket-price");
    private final By ticketQuantityInput = By.id("ticket-quantity");
    private final By ticketSaleStartInput = By.id("ticket-sale-start");
    private final By ticketSaleEndInput = By.id("ticket-sale-end");
    private final By ticketDescInput = By.id("ticket-description");
    private final By ticketImageInput = By.id("ticket-image-file");
    private final By btnSaveTicket = By.xpath("//dialog[@open]//button[contains(., 'Lưu loại vé')]");
    private final By dialogFieldErrors = By.cssSelector("dialog[open] p[role='alert']");
    private final By ticketCards = By.cssSelector("article[class*='ticketCard']");
    private final By capacityExceededError = By.xpath("//p[contains(., 'Tổng số vé vượt sức chứa')]");
    private final By btnSubmitForApproval = By.xpath("//footer//button[contains(., 'Gửi Admin xét duyệt') or contains(., 'Lưu và gửi duyệt lại')]");

    // Success screen
    private final By successHeading = By.xpath("//h1[normalize-space()='Đã gửi sự kiện chờ duyệt!']");
    private final By successBody = By.cssSelector("section[class*='success'] p");

    public CreateEventPage(WebDriver driver) {
        super(driver);
    }

    public CreateEventPage open() {
        open(ConfigurationManager.getBaseUrl() + "/organizer/events/new/details");
        waitForVisibility(pageTitle);
        return this;
    }

    public CreateEventPage openEditByEventId(int eventId) {
        open(ConfigurationManager.getBaseUrl() + "/organizer/events/" + eventId + "/edit/details");
        return this;
    }

    public CreateEventPage waitForEditModeLoaded() {
        waitForVisibility(editPageTitle);
        waitForVisibility(nameInput);
        return this;
    }

    public boolean isCannotEditMessageDisplayed() {
        waitForVisibility(cannotEditHeading);
        return isDisplayed(cannotEditHeading);
    }

    public void enterDescription(String desc) {
        type(descriptionInput, desc);
    }

    public void clearName() {
        WebElement el = waitForVisibility(nameInput);
        highlightElement(el);
        ((JavascriptExecutor) driver).executeScript(
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                "setter.call(arguments[0], '');" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                el);
        delay();
    }

    public void clickCancelChanges() {
        click(btnCancelChanges);
        waitForVisibility(previewDialog);
    }

    public void confirmDiscardEdit() {
        click(btnConfirmDiscardEdit);
    }

    /** Tạo (hoặc tái sử dụng) file PNG 1x1 hợp lệ để upload ảnh sự kiện & loại vé. */
    public static synchronized Path getSamplePngPath() {
        if (cachedSamplePng != null && Files.exists(cachedSamplePng)) {
            return cachedSamplePng;
        }
        try {
            Path temp = Files.createTempFile("eventhub-auto-sample-", ".png");
            Files.write(temp, SAMPLE_PNG_BYTES);
            temp.toFile().deleteOnExit();
            cachedSamplePng = temp;
            return temp;
        } catch (IOException e) {
            throw new IllegalStateException("Không thể tạo file PNG mẫu cho kiểm thử: " + e.getMessage(), e);
        }
    }

    public void enterBasicInfo(String name, String desc, String city, String capacity, String address, String startTime, String endTime) {
        type(nameInput, name);
        type(descriptionInput, desc);
        type(cityInput, city);
        type(capacityInput, capacity);
        type(addressInput, address);
        setDateTimeInput(startTimeInput, startTime);
        setDateTimeInput(endTimeInput, endTime);
    }

    public void enterName(String name) {
        type(nameInput, name);
    }

    public void enterTimeRange(String startTime, String endTime) {
        setDateTimeInput(startTimeInput, startTime);
        setDateTimeInput(endTimeInput, endTime);
    }

    /** Gán giá trị YYYY-MM-DDTHH:mm chuẩn cho input[type='datetime-local'] trong React. */
    private void setDateTimeInput(By locator, String isoLocalDateTime) {
        WebElement el = waitForVisibility(locator);
        highlightElement(el);
        ((JavascriptExecutor) driver).executeScript(
                "var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;" +
                "setter.call(arguments[0], arguments[1]);" +
                "arguments[0].dispatchEvent(new Event('input', { bubbles: true }));" +
                "arguments[0].dispatchEvent(new Event('change', { bubbles: true }));",
                el, isoLocalDateTime);
        delay();
    }

    /** Upload ảnh bìa và ảnh thumbnail bắt buộc ở Bước 1. */
    public void uploadRequiredEventImages() {
        String pngPath = getSamplePngPath().toAbsolutePath().toString();
        driver.findElement(bannerFileInput).sendKeys(pngPath);
        driver.findElement(thumbnailFileInput).sendKeys(pngPath);
        delay();
    }

    public void clickNextStep() {
        click(btnNextStep2);
    }

    public void clickNextStep3() {
        click(btnNextStep3);
    }

    public void clickSubmitForApproval() {
        click(btnSubmitForApproval);
    }

    public boolean isErrorBannerDisplayed() {
        return isDisplayed(errorBanner);
    }

    public String getErrorBannerText() {
        return getText(errorBanner);
    }

    public int getFieldErrorCount() {
        return findElementsInstant(fieldErrors).size();
    }

    public boolean isAtCategoryStep() {
        return isDisplayed(categoryStepTitle);
    }

    public boolean isAtTicketsStep() {
        return isDisplayed(ticketsStepTitle);
    }

    public void waitForCategoryStep() {
        waitForVisibility(categoryStepTitle);
    }

    public void waitForTicketsStep() {
        waitForVisibility(ticketsStepTitle);
    }

    public void selectFirstCategory() {
        WebElement sel = waitForVisibility(categorySelect);
        new WebDriverWait(driver, Duration.ofSeconds(10), Duration.ofMillis(200))
                .until(d -> sel.isEnabled() && new Select(sel).getOptions().size() > 1);
        highlightElement(sel);
        new Select(sel).selectByIndex(1);
        delay();
    }

    public boolean isNoCategoriesNoteDisplayed() {
        return isDisplayed(noCategoriesNote);
    }

    public String getNoCategoriesNoteText() {
        return getText(noCategoriesNote);
    }

    /** Giả lập API /api/categories trả danh sách rỗng để kiểm thử Ngoại lệ 4.1. */
    public void mockEmptyCategoriesApi() {
        ((JavascriptExecutor) driver).executeScript("""
                if (!window.__origCatXhrOpen) {
                    window.__origCatXhrOpen = XMLHttpRequest.prototype.open;
                    window.__origCatXhrSend = XMLHttpRequest.prototype.send;
                }
                XMLHttpRequest.prototype.open = function(method, url) {
                    this.__catMockUrl = url;
                    return window.__origCatXhrOpen.apply(this, arguments);
                };
                XMLHttpRequest.prototype.send = function() {
                    if (this.__catMockUrl && this.__catMockUrl.indexOf('/categories') !== -1) {
                        var xhr = this;
                        setTimeout(function() {
                            Object.defineProperty(xhr, 'readyState', { configurable: true, value: 4 });
                            Object.defineProperty(xhr, 'status', { configurable: true, value: 200 });
                            Object.defineProperty(xhr, 'statusText', { configurable: true, value: 'OK' });
                            Object.defineProperty(xhr, 'responseText', { configurable: true, value: '[]' });
                            Object.defineProperty(xhr, 'response', { configurable: true, value: '[]' });
                            xhr.getAllResponseHeaders = function() { return 'content-type: application/json\\r\\n'; };
                            xhr.dispatchEvent(new Event('readystatechange'));
                            xhr.dispatchEvent(new Event('load'));
                            xhr.dispatchEvent(new Event('loadend'));
                        }, 30);
                        return;
                    }
                    return window.__origCatXhrSend.apply(this, arguments);
                };
                """);
    }

    public void addGuest(String name, String role, String description) {
        click(btnAddGuest);
        type(guestNameInput, name);
        type(guestRoleInput, role);
        if (description != null && !description.isEmpty()) {
            type(guestDescInput, description);
        }
        click(btnSaveGuest);
        waitForInvisibility(btnSaveGuest);
    }

    public int getGuestCount() {
        return findElementsInstant(guestCards).size();
    }

    public void openTicketEditor() {
        click(btnAddTicket);
        waitForVisibility(ticketNameInput);
    }

    public void fillTicketEditor(String name, String price, String quantity,
                                 String saleStart, String saleEnd, String description, boolean uploadImage) {
        type(ticketNameInput, name);
        type(ticketPriceInput, price);
        type(ticketQuantityInput, quantity);
        setDateTimeInput(ticketSaleStartInput, saleStart);
        setDateTimeInput(ticketSaleEndInput, saleEnd);
        if (description != null && !description.isEmpty()) {
            type(ticketDescInput, description);
        }
        if (uploadImage) {
            driver.findElement(ticketImageInput).sendKeys(getSamplePngPath().toAbsolutePath().toString());
            delay();
        }
    }

    public void clickSaveTicket() {
        click(btnSaveTicket);
    }

    public void addTicketType(String name, String price, String quantity,
                              String saleStart, String saleEnd, String description) {
        openTicketEditor();
        fillTicketEditor(name, price, quantity, saleStart, saleEnd, description, true);
        clickSaveTicket();
        waitForInvisibility(ticketNameInput);
    }

    public List<String> getDialogErrorMessages() {
        return findElementsInstant(dialogFieldErrors).stream()
                .map(el -> el.getText().trim())
                .toList();
    }

    public int getTicketTypeCount() {
        return findElementsInstant(ticketCards).size();
    }

    public boolean isCapacityExceededWarningDisplayed() {
        return isDisplayed(capacityExceededError);
    }

    public void clickSaveDraft() {
        click(btnSaveDraft);
    }

    public boolean isDraftNoticeDisplayed() {
        return isDisplayed(draftNotice);
    }

    public String getDraftNoticeText() {
        return getText(draftNotice);
    }

    public void clickPreview() {
        click(btnPreview);
        waitForVisibility(previewDialog);
    }

    public boolean isPreviewModalDisplayed() {
        return isDisplayed(previewDialog);
    }

    public String getPreviewDialogText() {
        return getText(previewDialog);
    }

    public void closeDialog() {
        if (isDisplayed(btnCloseDialog)) {
            click(btnCloseDialog);
            waitForInvisibility(previewDialog);
        }
    }

    public void waitForSuccessScreen() {
        new WebDriverWait(driver, Duration.ofSeconds(30), Duration.ofMillis(300))
                .until(ExpectedConditions.visibilityOfElementLocated(successHeading));
    }

    public String getSuccessBodyText() {
        return getText(successBody);
    }

    public int extractCreatedEventId() {
        String text = getSuccessBodyText();
        Matcher m = Pattern.compile("#(\\d+)").matcher(text);
        if (m.find()) {
            return Integer.parseInt(m.group(1));
        }
        throw new IllegalStateException("Không tìm thấy mã sự kiện (#id) trong màn hình thành công: " + text);
    }
}
