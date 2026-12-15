package com.example.rateioconta.database

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.util.Hashtable

class BancoHelper(context: Context): SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE ${PessoaObj.TABLE} ( ${PessoaObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${PessoaObj.COLUMN_NAME} TEXT NOT NULL);")
        db.execSQL("CREATE TABLE ${RateioObj.TABLE} ( ${RateioObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${RateioObj.COLUMN_NAME} TEXT NOT NULL);")
        db.execSQL("CREATE TABLE ${DespesaObj.TABLE} ( ${DespesaObj.COLUMN_ID} INTEGER PRIMARY KEY AUTOINCREMENT, ${DespesaObj.COLUMN_NAME} TEXT NOT NULL);")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS ${PessoaObj.TABLE};")
        db.execSQL("DROP TABLE IF EXISTS ${RateioObj.TABLE};")
        db.execSQL("DROP TABLE IF EXISTS ${DespesaObj.TABLE};")
        onCreate(db)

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
            const val TABLE = "despesa"
            const val COLUMN_ID = "id"
            const val COLUMN_NAME = "nome"

        }

        @Volatile
        private var INSTANCE: BancoHelper? = null
        fun getInstance(context: Context) =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: BancoHelper(context).also { INSTANCE = it }
            }
    }

}