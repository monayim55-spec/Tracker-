package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KhorochDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    fun observeTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY date DESC, createdAt DESC")
    suspend fun getTransactionsOnce(): List<TransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(entity: TransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransactions(entities: List<TransactionEntity>)

    @Query("DELETE FROM transactions WHERE id IN (:ids)")
    suspend fun deleteTransactionsByIds(ids: List<String>)

    @Query("DELETE FROM transactions")
    suspend fun clearTransactions()

    @Query("SELECT * FROM trash ORDER BY deletedAt DESC LIMIT 100")
    fun observeTrash(): Flow<List<TrashEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrash(entities: List<TrashEntity>)

    @Query("DELETE FROM trash WHERE id = :id")
    suspend fun deleteTrashById(id: String)

    @Query("DELETE FROM trash WHERE id IN (:ids)")
    suspend fun deleteTrashByIds(ids: List<String>)

    @Query("DELETE FROM trash")
    suspend fun clearTrash()

    @Query("SELECT * FROM smart_items ORDER BY nextDate ASC")
    fun observeSmartItems(): Flow<List<SmartItemEntity>>

    @Query("SELECT * FROM smart_items")
    suspend fun getSmartItemsOnce(): List<SmartItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSmartItem(entity: SmartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSmartItems(entities: List<SmartItemEntity>)

    @Query("DELETE FROM smart_items WHERE id = :id")
    suspend fun deleteSmartItem(id: String)

    @Query("DELETE FROM smart_items")
    suspend fun clearSmartItems()

    @Query("SELECT * FROM custom_categories")
    fun observeCustomCategories(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_categories")
    suspend fun getCustomCategoriesOnce(): List<CustomCategoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomCategory(entity: CustomCategoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomCategories(entities: List<CustomCategoryEntity>)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteCustomCategory(id: String)

    @Query("DELETE FROM custom_categories")
    suspend fun clearCustomCategories()

    @Query("SELECT * FROM custom_wallets")
    fun observeCustomWallets(): Flow<List<CustomWalletEntity>>

    @Query("SELECT * FROM custom_wallets")
    suspend fun getCustomWalletsOnce(): List<CustomWalletEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWallet(entity: CustomWalletEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWallets(entities: List<CustomWalletEntity>)

    @Query("DELETE FROM custom_wallets WHERE id = :id")
    suspend fun deleteCustomWallet(id: String)

    @Query("DELETE FROM custom_wallets")
    suspend fun clearCustomWallets()

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<SettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): SettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(entity: SettingsEntity)
}
