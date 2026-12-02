package com.gymtracker.app.utils

import kotlin.math.roundToLong

/** Validation for user-entered weights. Pure Kotlin so it can be unit tested on the JVM. */
object WeightValidator {

    const val MIN_BODY_KG = 20
    const val MAX_BODY_KG = 500
    const val MAX_LIFT_KG = 1000

    sealed class Result {
        /** [value] is null only for an empty optional field. */
        data class Valid(val value: Double?) : Result()
        data class Invalid(val error: Error) : Result()
    }

    enum class Error { EMPTY, NOT_A_NUMBER, OUT_OF_RANGE }

    /** Body weight is required and must be between 20 and 500 kg. */
    fun validateBodyWeight(raw: String?): Result =
        parse(raw, MIN_BODY_KG.toDouble(), MAX_BODY_KG.toDouble(), required = true)

    /** Weight used for an exercise is optional: empty is fine, otherwise 0 to 1000 kg. */
    fun validateLiftWeight(raw: String?): Result =
        parse(raw, 0.0, MAX_LIFT_KG.toDouble(), required = false)

    private fun parse(raw: String?, min: Double, max: Double, required: Boolean): Result {
        val text = raw?.trim()?.replace(',', '.').orEmpty()
        if (text.isEmpty()) {
            return if (required) Result.Invalid(Error.EMPTY) else Result.Valid(null)
        }
        val number = text.toDoubleOrNull()
        if (number == null || number.isNaN() || number.isInfinite()) {
            return Result.Invalid(Error.NOT_A_NUMBER)
        }
        if (number < min || number > max) return Result.Invalid(Error.OUT_OF_RANGE)
        return Result.Valid((number * 10).roundToLong() / 10.0) // keep one decimal place
    }
}
