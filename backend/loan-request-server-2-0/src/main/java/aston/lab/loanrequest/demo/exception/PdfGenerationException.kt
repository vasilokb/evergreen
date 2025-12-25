package aston.lab.loanrequest.demo.exception

class PdfGenerationException(
    message: String,
    cause: Throwable
) : RuntimeException(message, cause)
