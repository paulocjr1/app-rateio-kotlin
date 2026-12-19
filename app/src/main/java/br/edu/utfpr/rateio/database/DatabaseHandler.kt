package br.edu.utfpr.rateio.database

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import br.edu.utfpr.rateio.entity.Despesa
import br.edu.utfpr.rateio.entity.Pessoa

class DatabaseHandler(context: Context) :
    SQLiteOpenHelper(context, "RateioDB", null, 1) {

    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.setForeignKeyConstraintsEnabled(true)
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE todasAsPessoas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL COLLATE NOCASE UNIQUE
            )"""
        )
        db.execSQL(
            """CREATE TABLE pessoaParaRatear (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nome TEXT NOT NULL COLLATE NOCASE UNIQUE
            )"""
        )
        db.execSQL(
            """CREATE TABLE despesas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                valor REAL NOT NULL,
                compartilhada INTEGER NOT NULL,
                pessoa_id INTEGER,
                FOREIGN KEY (pessoa_id) REFERENCES pessoaParaRatear(id)
            )"""
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // A versão atual não exige migrações.
    }

    /** Salva o nome no histórico e inclui a pessoa na lista deste rateio. */
    fun inserirPessoa(nome: String): Boolean {
        val valores = ContentValues().apply { put("nome", nome.trim()) }
        val db = writableDatabase
        db.beginTransaction()
        return try {
            db.insertWithOnConflict(
                "todasAsPessoas", null, valores, SQLiteDatabase.CONFLICT_IGNORE
            )
            val resultado = db.insertWithOnConflict(
                "pessoaParaRatear", null, valores, SQLiteDatabase.CONFLICT_IGNORE
            )
            db.setTransactionSuccessful()
            resultado != -1L
        } finally {
            db.endTransaction()
        }
    }

    fun buscarSugestoesPessoa(termo: String): List<String> {
        val registros = mutableListOf<String>()
        readableDatabase.rawQuery(
            "SELECT nome FROM todasAsPessoas WHERE nome LIKE ? ORDER BY nome LIMIT 20",
            arrayOf("%${termo.trim()}%")
        ).use { cursor ->
            while (cursor.moveToNext()) registros.add(cursor.getString(0))
        }
        return registros
    }

    fun listarPessoas(): List<Pessoa> {
        val registros = mutableListOf<Pessoa>()
        readableDatabase.rawQuery(
            "SELECT id, nome FROM pessoaParaRatear ORDER BY nome COLLATE NOCASE",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                registros.add(Pessoa(cursor.getInt(0), cursor.getString(1)))
            }
        }
        return registros
    }

    fun inserirDespesa(despesa: Despesa): Long {
        val valores = ContentValues().apply {
            put("valor", despesa.valor)
            put("compartilhada", if (despesa.compartilhada) 1 else 0)
            if (despesa.compartilhada || despesa.pessoaId == null) {
                putNull("pessoa_id")
            } else {
                put("pessoa_id", despesa.pessoaId)
            }
        }
        return writableDatabase.insert("despesas", null, valores)
    }

    fun listarDespesas(): List<Despesa> {
        val registros = mutableListOf<Despesa>()
        readableDatabase.rawQuery(
            "SELECT id, valor, compartilhada, pessoa_id FROM despesas ORDER BY id",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val pessoaId = if (cursor.isNull(3)) null else cursor.getInt(3)
                registros.add(
                    Despesa(
                        cursor.getInt(0),
                        cursor.getDouble(1),
                        cursor.getInt(2) == 1,
                        pessoaId
                    )
                )
            }
        }
        return registros
    }
}
