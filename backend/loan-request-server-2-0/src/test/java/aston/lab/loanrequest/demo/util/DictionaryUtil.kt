package aston.lab.loanrequest.demo.util

import aston.lab.loanrequest.demo.data.model.LoanPledge
import aston.lab.loanrequest.demo.data.model.LoanPurpose
import aston.lab.loanrequest.demo.data.model.LoanStatus
import aston.lab.loanrequest.dto.LoanStatusDto
import aston.lab.loanrequest.dto.PledgeDto
import aston.lab.loanrequest.dto.PurposeDto

class DictionaryUtil {

    companion object {
        val expectedPledges = listOf(
            PledgeDto(1, "GUARANTEE_OF_FOUNDERS", "Поручительство учредителей"),
            PledgeDto(2, "GUARANTEE_OF_THIRD_PARTIES", "Поручительство третьих лиц"),
            PledgeDto(3, "REAL_ESTATE_COLLATERAL", "Залог недвижимости"),
            PledgeDto(4, "MOVABLE_PROPERTY_COLLATERAL", "Залог движимого имущества"),
            PledgeDto(5, "BANK_GUARANTEE", "Банковская гарантия"),
            PledgeDto(6, "INSURANCE_GUARANTEE", "Страховая гарантия")
        )

        val expectedPurposes = listOf(
            PurposeDto(1, "WORKING_CAPITAL", "Пополнение оборотных средств"),
            PurposeDto(2, "EXPANSION", "Расширение бизнеса"),
            PurposeDto(3, "REFINANCE", "Рефинансирование"),
            PurposeDto(4, "ASSET_FINANCE", "Приобретение оборудования/средств бизнеса"),
            PurposeDto(5, "CONTRACT_44FZ", "Исполнение контракта 44-ФЗ"),
            PurposeDto(6, "CONTRACT_223FZ", "Исполнение контракта 223-ФЗ")
        )

        val expectedStatuses = listOf(
            LoanStatusDto(1, "DRAFT", "Черновик"),
            LoanStatusDto(2, "APPROVED", "Одобрена"),
            LoanStatusDto(3, "PRELIMINARY_APPROVED", "Предварительно одобрена"),
            LoanStatusDto(4, "REJECTED_BY_BANK_INITIATIVE", "Отказ по инициативе банка"),
            LoanStatusDto(5, "REJECTED_BY_CLIENT_INITIATIVE", "Отказ по инициативе клиента"),
            LoanStatusDto(6, "REJECTED_DUE_TO_EXPIRY", "Отказ по истечению срока действия"),
            LoanStatusDto(7, "UNDER_REVIEW", "На рассмотрении"),
            LoanStatusDto(8, "UNDER_APPROVAL", "На согласовании"),
            LoanStatusDto(9, "CLOSED", "Закрыта"),
            LoanStatusDto(10, "DELETED", "Удалено")
        )

        val pledgeEntities = listOf(
            LoanPledge(1, "GUARANTEE_OF_FOUNDERS", "Поручительство учредителей"),
            LoanPledge(2, "GUARANTEE_OF_THIRD_PARTIES", "Поручительство третьих лиц"),
            LoanPledge(3, "REAL_ESTATE_COLLATERAL", "Залог недвижимости"),
            LoanPledge(4, "MOVABLE_PROPERTY_COLLATERAL", "Залог движимого имущества"),
            LoanPledge(5, "BANK_GUARANTEE", "Банковская гарантия"),
            LoanPledge(6, "INSURANCE_GUARANTEE", "Страховая гарантия")
        )

        val purposeEntities = listOf(
            LoanPurpose(1, "WORKING_CAPITAL", "Пополнение оборотных средств"),
            LoanPurpose(2, "EXPANSION", "Расширение бизнеса"),
            LoanPurpose(3, "REFINANCE", "Рефинансирование"),
            LoanPurpose(4, "ASSET_FINANCE", "Приобретение оборудования/средств бизнеса"),
            LoanPurpose(5, "CONTRACT_44FZ", "Исполнение контракта 44-ФЗ"),
            LoanPurpose(6, "CONTRACT_223FZ", "Исполнение контракта 223-ФЗ")
        )

        val statusEntities = listOf(
            LoanStatus(1, "DRAFT", "Черновик"),
            LoanStatus(2, "APPROVED", "Одобрена"),
            LoanStatus(3, "PRELIMINARY_APPROVED", "Предварительно одобрена"),
            LoanStatus(4, "REJECTED_BY_BANK_INITIATIVE", "Отказ по инициативе банка"),
            LoanStatus(5, "REJECTED_BY_CLIENT_INITIATIVE", "Отказ по инициативе клиента"),
            LoanStatus(6, "REJECTED_DUE_TO_EXPIRY", "Отказ по истечению срока действия"),
            LoanStatus(7, "UNDER_REVIEW", "На рассмотрении"),
            LoanStatus(8, "UNDER_APPROVAL", "На согласовании"),
            LoanStatus(9, "CLOSED", "Закрыта"),
            LoanStatus(10, "DELETED", "Удалено")
        )
    }
}