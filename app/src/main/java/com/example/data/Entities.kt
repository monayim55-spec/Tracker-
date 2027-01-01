package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: String,
    val amount: Double,
    val category: String,
    val account: String,
    val toAccount: String?,
    val note: String,
    val personal: String,
    val tagsCsv: String,
    val date: String,
    val time: String,
    val photoUri: String,
    val createdAt: Long
)

@Entity(tableName = "trash")
data class TrashEntity(
    @PrimaryKey val id: String,
    val type: String,
    val amount: Double,
    val category: String,
    val account: String,
    val toAccount: String?,
    val note: String,
    val personal: String,
    val tagsCsv: String,
    val date: String,
    val time: String,
    val photoUri: String,
    val createdAt: Long,
    val deletedAt: Long
)

@Entity(tableName = "smart_items")
data class SmartItemEntity(
    @PrimaryKey val id: String,
    val kind: String,
    val name: String,
    val amount: Double,
    val type: String,
    val direction: String,
    val frequency: String,
    val nextDate: String,
    val account: String,
    val category: String,
    val saved: Double,
    val settled: Boolean,
    val active: Boolean
)

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val type: String,
    val name: String,
    val colorHex: Long,
    val iconKey: String
)

@Entity(tableName = "custom_wallets")
data class CustomWalletEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortLabel: String,
    val colorHex: Long
)

@Entity(tableName = "app_settings")
data class SettingsEntity(
    @PrimaryKey val id: Int = 1,
    val payloadJson: String
)

fun TransactionEntity.toDomain(): TransactionItem = TransactionItem(
    id = id,
    type = TxType.fromRaw(type),
    amount = amount,
    category = category,
    account = account,
    toAccount = toAccount,
    note = note,
    personal = personal,
    tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    date = date,
    time = time,
    photoUri = photoUri,
    createdAt = createdAt
)

fun TransactionItem.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type.raw,
    amount = amount,
    category = category,
    account = account,
    toAccount = toAccount,
    note = note,
    personal = personal,
    tagsCsv = tags.joinToString(","),
    date = date,
    time = time,
    photoUri = photoUri,
    createdAt = createdAt
)

fun TrashEntity.toDomain(): TransactionItem = TransactionItem(
    id = id,
    type = TxType.fromRaw(type),
    amount = amount,
    category = category,
    account = account,
    toAccount = toAccount,
    note = note,
    personal = personal,
    tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
    date = date,
    time = time,
    photoUri = photoUri,
    createdAt = createdAt,
    deletedAt = deletedAt
)

fun TransactionItem.toTrashEntity(now: Long = System.currentTimeMillis()): TrashEntity = TrashEntity(
    id = id,
    type = type.raw,
    amount = amount,
    category = category,
    account = account,
    toAccount = toAccount,
    note = note,
    personal = personal,
    tagsCsv = tags.joinToString(","),
    date = date,
    time = time,
    photoUri = photoUri,
    createdAt = createdAt,
    deletedAt = now
)

fun SmartItemEntity.toDomain(): SmartItem = SmartItem(
    id = id,
    kind = kind,
    name = name,
    amount = amount,
    type = type,
    direction = direction,
    frequency = frequency,
    nextDate = nextDate,
    account = account,
    category = category,
    saved = saved,
    settled = settled,
    active = active
)

fun SmartItem.toEntity(): SmartItemEntity = SmartItemEntity(
    id = id,
    kind = kind,
    name = name,
    amount = amount,
    type = type,
    direction = direction,
    frequency = frequency,
    nextDate = nextDate,
    account = account,
    category = category,
    saved = saved,
    settled = settled,
    active = active
)
