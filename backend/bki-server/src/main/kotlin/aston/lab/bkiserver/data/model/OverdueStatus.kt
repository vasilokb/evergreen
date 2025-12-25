package aston.lab.bkiserver.data.model

enum class OverdueStatus(val value: String) {
    NONE("none"),
    LIGHT("light"),
    MODERATE("moderate"),
    SERVER("server"),
    BLOCKING("blocking")
}