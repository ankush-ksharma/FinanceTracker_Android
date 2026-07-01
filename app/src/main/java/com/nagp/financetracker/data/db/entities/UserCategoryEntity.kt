package com.nagp.financetracker.data.db.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.nagp.financetracker.data.db.Converters
import com.nagp.financetracker.domain.model.Category

@Entity(tableName = "user_categories")
@TypeConverters(Converters::class)
data class UserCategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "keywords")
    val keywords: List<String>,

    @ColumnInfo(name = "color_hex")
    val colorHex: String,

    @ColumnInfo(name = "icon_name")
    val iconName: String,

    @ColumnInfo(name = "is_default")
    val isDefault: Boolean = false
)

fun UserCategoryEntity.toDomain() = Category(
    id = id,
    name = name,
    keywords = keywords,
    colorHex = colorHex,
    iconName = iconName,
    isDefault = isDefault
)

fun Category.toEntity() = UserCategoryEntity(
    id = id,
    name = name,
    keywords = keywords,
    colorHex = colorHex,
    iconName = iconName,
    isDefault = isDefault
)
