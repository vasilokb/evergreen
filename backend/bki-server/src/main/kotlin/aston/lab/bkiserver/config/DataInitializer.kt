package aston.lab.bkiserver.config

import aston.lab.bkiserver.data.model.Client
import aston.lab.bkiserver.data.model.Credit
import aston.lab.bkiserver.data.model.CreditRating
import aston.lab.bkiserver.data.model.OverdueStatus
import aston.lab.bkiserver.data.model.ScoreRating
import org.springframework.boot.CommandLineRunner
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Profile
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import java.time.LocalDate

@Configuration
class DataInitializer {

    @Bean
    @Profile("!test")
    fun initData(mongoTemplate: MongoTemplate): CommandLineRunner {
        return CommandLineRunner {
            val innRomashka = "1234567890"

            val clientExists = mongoTemplate.exists(
                Query(Criteria.where("INN").`is`(innRomashka)),
                Client::class.java
            )

            if (clientExists) {
                println("\n===== TEST DATA ALREADY EXISTS. SKIPPING INITIALIZATION =====")
                return@CommandLineRunner
            }

            println("\n===== STARTING DATA INITIALIZATION =====")

            mongoTemplate.dropCollection("clients")
            mongoTemplate.dropCollection("credits")

            // Создаем тестового клиента Гвоздика без истории
            val clientGvozdika = mongoTemplate.save(
                Client(
                    organization = "ООО Гвоздика",
                    legalAddress = "г. Волгоград, ул. Ленина, д.102",
                    OGRN = "1122334455667",
                    INN = "0987654321",
                    director = "Петров Петр Петрович",
                    contact = "+7 (495) 123-45-67"
                )
            )

            // Создаем тестового клиента Ромашка с закрытыми и активными кредитами
            val clientRomashka = mongoTemplate.save(
                Client(
                    organization = "ООО Ромашка",
                    legalAddress = "г. Москва, ул. Ленина, д.1",
                    OGRN = "1234567890123",
                    INN = innRomashka,
                    director = "Иванов Иван Иванович",
                    contact = "+7 (495) 123-45-67"
                )
            )

            // Активный кредит для Ромашки
            mongoTemplate.save(
                Credit(
                    clientId = clientRomashka.INN,
                    isClosed = false,
                    amountRemaining = 500_000,
                    startDate = LocalDate.now().minusMonths(3),
                    totalAmount = 1_000_000,
                    paidAmount = 500_000,
                    paymentsMade = 5,
                    paymentsPlanned = 12,
                    overdueDays = 0,
                    overdueStatus = OverdueStatus.NONE
                )
            )

            // Закрытый кредит для Ромашки
            mongoTemplate.save(
                Credit(
                    clientId = clientRomashka.INN,
                    isClosed = true,
                    amountRemaining = 0,
                    startDate = LocalDate.now().minusYears(1),
                    closeDate = LocalDate.now().minusMonths(2),
                    totalAmount = 500_000,
                    paidAmount = 500_000,
                    paymentsMade = 12,
                    paymentsPlanned = 12,
                    overdueDays = 0,
                    overdueStatus = OverdueStatus.NONE
                )
            )

            // Создаем тестового клиента Тюльпан с открытым кредитом
            val clientTyulpan = mongoTemplate.save(
                Client(
                    organization = "ООО Тюльпан",
                    legalAddress = "г. Питер, ул. Ленина, д.1",
                    OGRN = "3344556677889",
                    INN = "1111111111",
                    director = "Сидоров Иван Иванович",
                    contact = "+7 (495) 111-22-33"
                )
            )

            // Активный кредит для Тюльпана
            mongoTemplate.save(
                Credit(
                    clientId = clientTyulpan.INN,
                    isClosed = false,
                    amountRemaining = 1_500_000,
                    startDate = LocalDate.now().minusMonths(4),
                    totalAmount = 1_200_000,
                    paidAmount = 700_000,
                    paymentsMade = 6,
                    paymentsPlanned = 15,
                    overdueDays = 0,
                    overdueStatus = OverdueStatus.NONE
                )
            )

            mongoTemplate.save(
                CreditRating(
                    clientId = clientTyulpan,
                    requestDate = LocalDate.now(),
                    scoreLetter = ScoreRating.BB.letter,
                    scoreDescription = ScoreRating.BB.description,
                    scoreReason = ScoreRating.BB.reason
                )
            )

            println("\n===== DATA INITIALIZATION FINISHED =====")
        }
    }
}