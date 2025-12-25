package aston.lab.notificationsserver.service.impl

import aston.lab.notificationsserver.data.model.enums.Channel
import aston.lab.notificationsserver.service.NotificationSenderService
import io.mockk.every
import io.mockk.mockk
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertSame
import kotlin.test.assertTrue

class NotificationServiceRegistryImplTest {

    @Test
    fun `should return correct sender for each channel`() {
        val smsSender = mockk<NotificationSenderService>()
        val emailSender = mockk<NotificationSenderService>()
        val pushSender = mockk<NotificationSenderService>()

        every { smsSender.getChannel() } returns Channel.SMS
        every { emailSender.getChannel() } returns Channel.EMAIL
        every { pushSender.getChannel() } returns Channel.PUSH

        val registry = NotificationServiceRegistryImpl(listOf(smsSender, emailSender, pushSender))

        assertSame(smsSender, registry.getSender(Channel.SMS))
        assertSame(emailSender, registry.getSender(Channel.EMAIL))
        assertSame(pushSender, registry.getSender(Channel.PUSH))
    }

    @Test
    fun `should throw exception for unsupported channel`() {
        val smsSender = mockk<NotificationSenderService>()
        every { smsSender.getChannel() } returns Channel.SMS

        val registry = NotificationServiceRegistryImpl(listOf(smsSender))

        val ex = assertFailsWith<IllegalArgumentException> {
            registry.getSender(Channel.EMAIL)
        }
        assertTrue(ex.message!!.contains("Unsupported notification channel"))
    }
}
