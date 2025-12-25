package aston.lab.loanrequest.demo.configuration.retry

class RetryConfig {

    companion object {
        const val MAX_ATTEMPTS: Int = 3
        const val DELAY: Long = 1000
        const val MULTIPLIER: Double = 2.0
        const val MAX_DELAY: Long = 10000
    }
}
