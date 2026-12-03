package io.github.trysac.design_doc_rfc_review

/**
 * Base error of this library. [code] is a stable machine-readable identifier such as `usage`,
 * `empty_input`, `input_too_large` or `io`.
 */
public open class RfcReviewException(
    /** Stable machine-readable error code. */
    public val code: String,
    message: String,
    cause: Throwable? = null,
) : IllegalArgumentException(message, cause)
