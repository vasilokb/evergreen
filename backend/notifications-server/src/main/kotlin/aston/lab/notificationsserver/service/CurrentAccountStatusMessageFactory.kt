package aston.lab.notificationsserver.service

import aston.lab.notificationsserver.data.model.enums.StatusAccount
import org.springframework.stereotype.Component

@Component
class CurrentAccountStatusMessageFactory {

    fun createMessage(statusAccount: StatusAccount): String {
        return when (statusAccount) {
            StatusAccount.BLOCKED -> createBlockedMessage()
            StatusAccount.UNDER_REVIEW -> createUnderReviewMessage()
            StatusAccount.AWAITING_CONFIRMATION -> createAwaitingConfirmationMessage()
            StatusAccount.ACTIVE -> createActiveMessage()
            StatusAccount.CLOSED -> createClosedMessage()
        }
    }

    private fun createBlockedMessage(): String {
        return "Ваш аккаунт был заблокирован. Для выяснения причин свяжитесь с поддержкой."
    }

    private fun createUnderReviewMessage(): String {
        return "Ваш аккаунт находится на проверке. Это займет N часов."
    }

    private fun createActiveMessage(): String {
        return "Ваш аккаунт успешно активирован! Добро пожаловать!"
    }

    private fun createClosedMessage(): String {
        return "Ваш аккаунт закрыт. Будем ждать вас снова в EVERGREEN BANK."
    }

    private fun createAwaitingConfirmationMessage(): String {
        return "Мы получили вашу заявку на закрытие счета, но, видимо, у вас есть незакрытые операции, мы должны всё проверить. Ожидайте."
    }
}