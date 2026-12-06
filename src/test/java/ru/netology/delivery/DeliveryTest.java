package ru.netology.delivery;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.Allure;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import ru.netology.delivery.data.DataGenerator;
import ru.netology.delivery.data.DeliveryData;

import java.io.ByteArrayInputStream;
import java.time.Duration;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.screenshot;

class DeliveryTest {
    private static final Duration NOTIFICATION_TIMEOUT = Duration.ofSeconds(15);

    @BeforeEach
    void addAllureListener() {
        SelenideLogger.addListener("AllureSelenide", new AllureSelenide()
                .screenshots(true)
                .savePageSource(false));
    }

    @AfterEach
    void removeAllureListener() {
        SelenideLogger.removeListener("AllureSelenide");
    }

    @Test
    @DisplayName("Клиент может перенести встречу по доставке карты")
    void shouldRescheduleDelivery() {
        DeliveryData client = DataGenerator.generateClient();
        String firstDate = DataGenerator.generateDate(4);
        String newDate = DataGenerator.generateDate(7);

        open("http://localhost:9999");
        $("[data-test-id='city'] input").setValue(client.getCity());
        $("[data-test-id='name'] input").setValue(client.getName());
        $("[data-test-id='phone'] input").setValue(client.getPhone());
        $("[data-test-id='agreement']").click();

        SelenideElement dateInput = $("[data-test-id='date'] input");
        SelenideElement scheduleButton = $$("button").findBy(exactText("Запланировать"));
        SelenideElement successMessage = $("[data-test-id='success-notification'] .notification__content");

        dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), firstDate);
        scheduleButton.click();
        successMessage.shouldHave(exactText("Встреча успешно запланирована на " + firstDate),
                NOTIFICATION_TIMEOUT);

        dateInput.sendKeys(Keys.chord(Keys.CONTROL, "a"), newDate);
        scheduleButton.click();

        SelenideElement replanNotification = $("[data-test-id='replan-notification']");
        replanNotification.shouldBe(visible, NOTIFICATION_TIMEOUT)
                .$$("button").findBy(exactText("Перепланировать")).click();

        successMessage.shouldHave(exactText("Встреча успешно запланирована на " + newDate),
                NOTIFICATION_TIMEOUT);

        Allure.addAttachment("Уведомление после переноса встречи", "image/png",
                new ByteArrayInputStream(screenshot(OutputType.BYTES)), ".png");
    }
}
