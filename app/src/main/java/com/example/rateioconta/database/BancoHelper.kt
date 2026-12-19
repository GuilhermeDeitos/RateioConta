package com.example.rateioconta.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa
import androidx.core.database.sqlite.transaction

class BancoHelper(context: Context): SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // UNIQUE COLLATE NOCASE: "Ana" e "ana" contam como o mesmo nome, e o banco recusa a repetição
        db.execSQL("CREATE TABLE ${PessoaObj.TABLE} (${PessoaObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${PessoaObj.COLUMN_NAME} TEXT NOT NULL UNIQUE COLLATE NOCASE)")
        db.execSQL("CREATE TABLE ${RateioObj.TABLE} (${RateioObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${RateioObj.COLUMN_NAME} TEXT NOT NULL UNIQUE COLLATE NOCASE, $COLUNA_PAGO)")
        // Os CHECKs são a última barreira: valor > 0, compartilhada é 0/1 (SQLite não tem boolean) -> Ideia do gemini para melhorar a validação.
        db.execSQL(
            "CREATE TABLE ${DespesaObj.TABLE} (" +
                    "${DespesaObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "${DespesaObj.COLUMN_VALOR} REAL NOT NULL CHECK (${DespesaObj.COLUMN_VALOR} > 0), " +
                    "${DespesaObj.COLUMN_COMPARTILHADA} INTEGER NOT NULL CHECK (${DespesaObj.COLUMN_COMPARTILHADA} IN (0, 1)), " +
                    "${DespesaObj.COLUMN_QUEM_PAGA} TEXT, " +
                    "CHECK ((${DespesaObj.COLUMN_COMPARTILHADA} = 1 AND ${DespesaObj.COLUMN_QUEM_PAGA} IS NULL) " +
                    "OR (${DespesaObj.COLUMN_COMPARTILHADA} = 0 AND ${DespesaObj.COLUMN_QUEM_PAGA} IS NOT NULL)))"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) db.execSQL("ALTER TABLE rateio ADD COLUMN $COLUNA_PAGO")
    }

    fun inserirPessoa(nome: String): Boolean {
        val dados = ContentValues().apply { put("nome", nome) }
        var inseriu = false
        writableDatabase.transaction {
            // Um nome do histórico pode voltar em outra conta.
            insertWithOnConflict("pessoa", null, dados, SQLiteDatabase.CONFLICT_IGNORE)
            inseriu = insertWithOnConflict("rateio", null, dados, SQLiteDatabase.CONFLICT_IGNORE) != -1L
            if (inseriu) execSQL("UPDATE rateio SET pago = 0")
        }
        return inseriu
    }

    fun pessoasQuePagaram(): Set<Long> {
        val ids = mutableSetOf<Long>()
        readableDatabase.rawQuery("SELECT id FROM rateio WHERE pago = 1", null).use {
            while (it.moveToNext()) ids.add(it.getLong(0))
        }
        return ids
    }

    fun marcarPago(pessoaId: Long, pago: Boolean) {
        val dados = ContentValues().apply { put("pago", pago) }
        writableDatabase.update("rateio", dados, "id = ?", arrayOf(pessoaId.toString()))
    }

    fun fecharConta() {
        writableDatabase.transaction {
            delete("despesas", null, null)
            delete("rateio", null, null)
        }
    }

    fun buscarSugestoes(nome: String): List<String> {
        val nomes = mutableListOf<String>()
        this.readableDatabase.query(
            PessoaObj.TABLE,
            arrayOf(PessoaObj.COLUMN_NAME),
            "${PessoaObj.COLUMN_NAME} LIKE ?",
            arrayOf("$nome%"),
            null,
            null,
            "${PessoaObj.COLUMN_NAME} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                nomes.add(cursor.getString(0))
            }
        }
        return nomes
    }

    fun listarPessoasRateio(): List<Pessoa> {
        val nomes = mutableListOf<Pessoa>()
        this.readableDatabase.query(
            RateioObj.TABLE,
            arrayOf(RateioObj.COLUMN_ID, RateioObj.COLUMN_NAME),
            null,
            null,
            null,
            null,
            "${RateioObj.COLUMN_ID} ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                nomes.add(Pessoa(cursor.getLong(0), cursor.getString(1)))
            }
        }
        return nomes
    }

    fun adicionarDespesa(despesa: Despesa) {
        val values = ContentValues()
        values.put("valor", despesa.valor)
        values.put("compartilhada", if (despesa.compartilhada) 1 else 0)
        if(despesa.quemPaga != null) {
            values.put("quemPaga", despesa.quemPaga.nome)
        } else {
            values.putNull("quemPaga")
        }

        writableDatabase.transaction {
            insertOrThrow(DespesaObj.TABLE, null, values)
            execSQL("UPDATE rateio SET pago = 0")
        }
    }

    fun listarDespesas(): List<Despesa> {
        val despesas = mutableListOf<Despesa>()
        this.readableDatabase.rawQuery(
            "SELECT d.valor, d.compartilhada, p.id, p.nome FROM ${DespesaObj.TABLE} d " +
                "LEFT JOIN ${RateioObj.TABLE} p ON p.nome = d.quemPaga",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val quemPaga = if (cursor.isNull(2)) null else Pessoa(
                    cursor.getLong(2),
                    cursor.getString(3)
                )
                despesas.add(Despesa(cursor.getDouble(0), cursor.getInt(1) == 1, quemPaga))

            }
            return despesas
        }
    }

    companion object {
        const val DATABASE_NAME = "banco"
        const val DATABASE_VERSION = 2
        private const val COLUNA_PAGO = "pago INTEGER NOT NULL DEFAULT 0 CHECK (pago IN (0, 1))"

        object PessoaObj {
            const val TABLE = "pessoa"
            const val COLUMN_ID = "id"
            const val COLUMN_NAME = "nome"
        }

        object RateioObj {
            const val TABLE = "rateio"
            const val COLUMN_ID = "id"
            const val COLUMN_NAME = "nome"

        }

        object DespesaObj {
            const val TABLE = "despesas"
            const val COLUMN_ID = "id"
            const val COLUMN_VALOR = "valor"
            const val COLUMN_COMPARTILHADA = "compartilhada"
            const val COLUMN_QUEM_PAGA = "quemPaga"
        }

        @Volatile
        private var INSTANCE: BancoHelper? = null
        fun getInstance(context: Context) =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: BancoHelper(context.applicationContext).also { INSTANCE = it }
            }
    }

}