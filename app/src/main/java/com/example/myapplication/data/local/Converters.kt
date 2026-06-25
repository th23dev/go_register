package com.example.myapplication.data.local

import androidx.room.TypeConverter
import com.example.myapplication.data.model.MovementType
import com.example.myapplication.data.model.PaymentMethod
import com.example.myapplication.data.model.UserRole

class Converters {
    @TypeConverter
    fun fromUserRole(value: UserRole) = value.name

    @TypeConverter
    fun toUserRole(value: String) = UserRole.valueOf(value)

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod) = value.name

    @TypeConverter
    fun toPaymentMethod(value: String) = PaymentMethod.valueOf(value)

    @TypeConverter
    fun fromMovementType(value: MovementType) = value.name

    @TypeConverter
    fun toMovementType(value: String) = MovementType.valueOf(value)
}
