package aston.lab.loanrequest.demo.configuration.kafka

enum class Topic(val description: String) {
    REJECTED("request-status-rejected"),
    PRELIMINARY_APPROVED("limit-status-preliminary-approved")
}
