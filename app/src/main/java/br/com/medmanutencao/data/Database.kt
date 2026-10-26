package br.com.medmanutencao.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface EquipamentoDao {
    @Query("SELECT * FROM equipamentos ORDER BY nome")
    fun observarTodos(): Flow<List<Equipamento>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(item: Equipamento): Long

    @Update
    suspend fun atualizar(item: Equipamento)

    @Delete
    suspend fun excluir(item: Equipamento)

    @Query("SELECT COUNT(*) FROM equipamentos")
    fun contar(): Flow<Int>
}

@Dao
interface ManutencaoDao {
    @Query("SELECT * FROM manutencoes ORDER BY data DESC")
    fun observarTodas(): Flow<List<Manutencao>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(item: Manutencao)

    @Query("DELETE FROM manutencoes WHERE equipamentoId = :equipamentoId")
    suspend fun excluirDoEquipamento(equipamentoId: Long)
}

@Database(entities = [Equipamento::class, Manutencao::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun equipamentoDao(): EquipamentoDao
    abstract fun manutencaoDao(): ManutencaoDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun get(context: Context): AppDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext, AppDatabase::class.java, "medmanutencao.db"
            ).build().also { INSTANCE = it }
        }
    }
}
