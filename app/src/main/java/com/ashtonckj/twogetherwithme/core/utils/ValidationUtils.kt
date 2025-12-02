package com.ashtonckj.twogetherwithme.core.utils

object ValidationUtils {

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )

    fun validateName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult(false, "Name cannot be empty")
            name.length < 2 -> ValidationResult(false, "Name must be at least 2 characters")
            name.length > 100 -> ValidationResult(false, "Name must not exceed 100 characters")
            !name.matches(Regex("^[a-zA-Z\\s'-]+$")) -> ValidationResult(
                false,
                "Name can only contain letters, spaces, hyphens, and apostrophes"
            )
            else -> ValidationResult(true)
        }
    }

    fun validateAddress(address: String): ValidationResult {
        return when {
            address.isBlank() -> ValidationResult(false, "Address cannot be empty")
            address.length < 5 -> ValidationResult(false, "Address must be at least 5 characters")
            address.length > 500 -> ValidationResult(false, "Address must not exceed 500 characters")
            else -> ValidationResult(true)
        }
    }

    fun validatePhoneNumber(phone: String): ValidationResult {
        val cleanPhone = phone.replace(Regex("[\\s-]"), "")
        return when {
            cleanPhone.isBlank() -> ValidationResult(false, "Phone number cannot be empty")
            !cleanPhone.matches(Regex("^\\+?[0-9]{10,15}$")) -> ValidationResult(
                false,
                "Invalid phone number format"
            )
            else -> ValidationResult(true)
        }
    }

    fun validateMalaysianIC(icNumber: String): ValidationResult {
        val cleanIC = icNumber.replace("-", "")
        return when {
            cleanIC.isBlank() -> ValidationResult(false, "IC number cannot be empty")
            cleanIC.length != 12 -> ValidationResult(
                false,
                "IC number must be 12 digits (YYMMDD-PB-###G)"
            )
            !cleanIC.matches(Regex("^[0-9]{12}$")) -> ValidationResult(
                false,
                "IC number must contain only numbers"
            )
            else -> {
                // Validate date portion
                val year = cleanIC.substring(0, 2).toIntOrNull() ?: return ValidationResult(
                    false,
                    "Invalid year in IC"
                )
                val month = cleanIC.substring(2, 4).toIntOrNull() ?: return ValidationResult(
                    false,
                    "Invalid month in IC"
                )
                val day = cleanIC.substring(4, 6).toIntOrNull() ?: return ValidationResult(
                    false,
                    "Invalid day in IC"
                )

                if (month !in 1..12) {
                    return ValidationResult(false, "Month must be between 01 and 12")
                }
                if (day !in 1..31) {
                    return ValidationResult(false, "Day must be between 01 and 31")
                }

                ValidationResult(true)
            }
        }
    }

    fun validateBloodType(bloodType: String): ValidationResult {
        val validBloodTypes = setOf("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-", "")
        return when {
            bloodType.isNotEmpty() && bloodType.uppercase() !in validBloodTypes -> ValidationResult(
                false,
                "Invalid blood type. Must be A+, A-, B+, B-, AB+, AB-, O+, or O-"
            )
            else -> ValidationResult(true)
        }
    }

    fun validateMedicalField(text: String, fieldName: String, maxLength: Int = 500): ValidationResult {
        return when {
            text.length > maxLength -> ValidationResult(
                false,
                "$fieldName must not exceed $maxLength characters"
            )
            else -> ValidationResult(true)
        }
    }

    fun validateEmergencyContactName(name: String): ValidationResult {
        return when {
            name.isBlank() -> ValidationResult(false, "Emergency contact name cannot be empty")
            name.length < 2 -> ValidationResult(
                false,
                "Emergency contact name must be at least 2 characters"
            )
            name.length > 100 -> ValidationResult(
                false,
                "Emergency contact name must not exceed 100 characters"
            )
            !name.matches(Regex("^[a-zA-Z\\s'-]+$")) -> ValidationResult(
                false,
                "Name can only contain letters, spaces, hyphens, and apostrophes"
            )
            else -> ValidationResult(true)
        }
    }

    fun validatePassword(password: String): ValidationResult {
        val passwordPattern = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&])[A-Za-z\\d@\$!%*?&]{8,}$"
        return when {
            password.isBlank() -> ValidationResult(false, "Password cannot be empty")
            !password.matches(Regex(passwordPattern)) -> ValidationResult(
                false,
                "Password must have at least 8 characters, 1 uppercase, 1 lowercase, 1 number, and 1 special character"
            )
            else -> ValidationResult(true)
        }
    }
}