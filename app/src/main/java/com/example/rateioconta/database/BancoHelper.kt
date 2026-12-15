package com.example.rateioconta.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.rateioconta.entity.Despesa
import com.example.rateioconta.entity.Pessoa
import java.util.Hashtable

class BancoHelper(context: Context): SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // UNIQUE COLLATE NOCASE: "Ana" e "ana" contam como o mesmo nome, e o banco recusa a repetição
        db.execSQL("CREATE TABLE ${PessoaObj.TABLE} (${PessoaObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${PessoaObj.COLUMN_NAME} TEXT NOT NULL UNIQUE COLLATE NOCASE)")
        db.execSQL("CREATE TABLE ${RateioObj.TABLE} (${RateioObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${RateioObj.COLUMN_NAME} TEXT NOT NULL UNIQUE COLLATE NOCASE)")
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
        db.execSQL("DROP TABLE IF EXISTS ${PessoaObj.TABLE};")
        db.execSQL("DROP TABLE IF EXISTS ${RateioObj.TABLE};")
        db.execSQL("DROP TABLE IF EXISTS ${DespesaObj.TABLE};")
        onCreate(db)

    }


    fun inserirPessoa(nome: String): Boolean {
        try {
            val db = this.writableDatabase
            val values = ContentValues()
            values.put(PessoaObj.COLUMN_NAME, nome)
            db.insertWithOnConflict(PessoaObj.TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE) //Tive que adicionar isso pois estava dando erro de duplicidade (Ana e ana por exemplo vinham como duas pessoas diferentes, Gemini me mostrou esse metodo)
            val id = db.insertWithOnConflict(RateioObj.TABLE, null, values, SQLiteDatabase.CONFLICT_IGNORE)
            return id != -1L
        } catch (e: Exception) {
            return false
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
            PessoaObj.TABLE,
            arrayOf(PessoaObj.COLUMN_ID, PessoaObj.COLUMN_NAME),
            null,
            null,
            null,
            null,
            "${PessoaObj.COLUMN_ID} ASC"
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

        val db = this.writableDatabase
        db.insert(DespesaObj.TABLE, null, values)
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
        const val DATABASE_VERSION = 1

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
                INSTANCE ?: BancoHelper(context).also { INSTANCE = it }
            }
    }

}