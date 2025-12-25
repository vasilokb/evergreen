package aston.lab.loandealserver.data.constant

enum class AgreementStatus {

    AGREED,
    APPROVAL_PROCESS,
    NOT_AGREED;

    companion object {
        fun fromString(value: String?): AgreementStatus? {
            return try {
                value?.let { enumValueOf<AgreementStatus>(it.uppercase()) }
            } catch (e: IllegalArgumentException) {
                null
            }
        }
    }
}
