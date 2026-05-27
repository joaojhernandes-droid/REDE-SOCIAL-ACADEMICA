// DatabaseHelper.java (VERSÃO COMPLETA COM TODOS OS MÉTODOS)
package com.example.ap3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "uninetwork.db";
    private static final int DATABASE_VERSION = 2;

    // Tabela de Usuários
    public static final String TABLE_USUARIOS = "usuarios";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NOME_COMPLETO = "nome_completo";
    public static final String COLUMN_NOME_PUBLICO = "nome_publico";
    public static final String COLUMN_IDADE = "idade";
    public static final String COLUMN_CURSO = "curso";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_SENHA = "senha";
    public static final String COLUMN_FOTO = "foto";

    // Tabela de Posts
    public static final String TABLE_POSTS = "posts";
    public static final String COLUMN_POST_ID = "post_id";
    public static final String COLUMN_USUARIO_ID = "usuario_id";
    public static final String COLUMN_TEXTO = "texto";
    public static final String COLUMN_IMAGEM = "imagem";
    public static final String COLUMN_DATA_HORA = "data_hora";
    public static final String COLUMN_TOTAL_CURTIDAS = "total_curtidas";

    // Tabela de Curtidas
    public static final String TABLE_CURTIDAS = "curtidas";
    public static final String COLUMN_CURTIDA_ID = "curtida_id";
    public static final String COLUMN_POST_ID_CURTIDA = "post_id";
    public static final String COLUMN_USUARIO_ID_CURTIDA = "usuario_id";

    // Tabela de Comentários
    public static final String TABLE_COMENTARIOS = "comentarios";
    public static final String COLUMN_COMENTARIO_ID = "comentario_id";
    public static final String COLUMN_POST_ID_COMENTARIO = "post_id";
    public static final String COLUMN_USUARIO_ID_COMENTARIO = "usuario_id";
    public static final String COLUMN_COMENTARIO = "comentario";
    public static final String COLUMN_DATA_HORA_COMENTARIO = "data_hora";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Tabela de Usuários
        String createTableUsuarios = "CREATE TABLE " + TABLE_USUARIOS + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NOME_COMPLETO + " TEXT NOT NULL, " +
                COLUMN_NOME_PUBLICO + " TEXT NOT NULL, " +
                COLUMN_IDADE + " INTEGER NOT NULL, " +
                COLUMN_CURSO + " TEXT NOT NULL, " +
                COLUMN_EMAIL + " TEXT NOT NULL UNIQUE, " +
                COLUMN_SENHA + " TEXT NOT NULL, " +
                COLUMN_FOTO + " TEXT)";
        db.execSQL(createTableUsuarios);

        // Tabela de Posts
        String createTablePosts = "CREATE TABLE " + TABLE_POSTS + " (" +
                COLUMN_POST_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USUARIO_ID + " INTEGER NOT NULL, " +
                COLUMN_TEXTO + " TEXT, " +
                COLUMN_IMAGEM + " TEXT, " +
                COLUMN_DATA_HORA + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                COLUMN_TOTAL_CURTIDAS + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY(" + COLUMN_USUARIO_ID + ") REFERENCES " +
                TABLE_USUARIOS + "(" + COLUMN_ID + ") ON DELETE CASCADE)";
        db.execSQL(createTablePosts);

        // Tabela de Curtidas
        String createTableCurtidas = "CREATE TABLE " + TABLE_CURTIDAS + " (" +
                COLUMN_CURTIDA_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_POST_ID_CURTIDA + " INTEGER NOT NULL, " +
                COLUMN_USUARIO_ID_CURTIDA + " INTEGER NOT NULL, " +
                "UNIQUE(" + COLUMN_POST_ID_CURTIDA + ", " + COLUMN_USUARIO_ID_CURTIDA + "), " +
                "FOREIGN KEY(" + COLUMN_POST_ID_CURTIDA + ") REFERENCES " +
                TABLE_POSTS + "(" + COLUMN_POST_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COLUMN_USUARIO_ID_CURTIDA + ") REFERENCES " +
                TABLE_USUARIOS + "(" + COLUMN_ID + ") ON DELETE CASCADE)";
        db.execSQL(createTableCurtidas);

        // Tabela de Comentários
        String createTableComentarios = "CREATE TABLE " + TABLE_COMENTARIOS + " (" +
                COLUMN_COMENTARIO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_POST_ID_COMENTARIO + " INTEGER NOT NULL, " +
                COLUMN_USUARIO_ID_COMENTARIO + " INTEGER NOT NULL, " +
                COLUMN_COMENTARIO + " TEXT NOT NULL, " +
                COLUMN_DATA_HORA_COMENTARIO + " DATETIME DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY(" + COLUMN_POST_ID_COMENTARIO + ") REFERENCES " +
                TABLE_POSTS + "(" + COLUMN_POST_ID + ") ON DELETE CASCADE, " +
                "FOREIGN KEY(" + COLUMN_USUARIO_ID_COMENTARIO + ") REFERENCES " +
                TABLE_USUARIOS + "(" + COLUMN_ID + ") ON DELETE CASCADE)";
        db.execSQL(createTableComentarios);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_COMENTARIOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CURTIDAS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_POSTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USUARIOS);
        onCreate(db);
    }

    // ==================== MÉTODOS DE CADASTRO ====================

    public boolean cadastrarUsuario(String nomeCompleto, String nomePublico,
                                    int idade, String curso, String email,
                                    String senha, String fotoPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_NOME_COMPLETO, nomeCompleto);
        values.put(COLUMN_NOME_PUBLICO, nomePublico);
        values.put(COLUMN_IDADE, idade);
        values.put(COLUMN_CURSO, curso);
        values.put(COLUMN_EMAIL, email);
        values.put(COLUMN_SENHA, senha);
        values.put(COLUMN_FOTO, fotoPath);

        long result = db.insert(TABLE_USUARIOS, null, values);
        db.close();
        return result != -1;
    }

    // ==================== MÉTODOS DE VERIFICAÇÃO ====================

    public boolean emailExiste(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        boolean existe = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return existe;
    }

    public boolean validarLogin(String email, String senha) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIOS + " WHERE " +
                COLUMN_EMAIL + " = ? AND " + COLUMN_SENHA + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email, senha});
        boolean valido = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return valido;
    }

    // ==================== MÉTODOS PARA POSTS ====================

    public boolean criarPost(int usuarioId, String texto) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USUARIO_ID, usuarioId);
        values.put(COLUMN_TEXTO, texto);
        long result = db.insert(TABLE_POSTS, null, values);
        db.close();
        return result != -1;
    }

    public boolean criarPost(int usuarioId, String texto, String imagemPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USUARIO_ID, usuarioId);
        values.put(COLUMN_TEXTO, texto);
        if (imagemPath != null) {
            values.put(COLUMN_IMAGEM, imagemPath);
        }
        long result = db.insert(TABLE_POSTS, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getAllPosts() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, u." + COLUMN_NOME_PUBLICO +
                " FROM " + TABLE_POSTS + " p" +
                " INNER JOIN " + TABLE_USUARIOS + " u ON p." + COLUMN_USUARIO_ID + " = u." + COLUMN_ID +
                " ORDER BY p." + COLUMN_DATA_HORA + " DESC";
        return db.rawQuery(query, null);
    }

    public Cursor getPostPorId(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, u." + COLUMN_NOME_PUBLICO +
                " FROM " + TABLE_POSTS + " p" +
                " INNER JOIN " + TABLE_USUARIOS + " u ON p." + COLUMN_USUARIO_ID + " = u." + COLUMN_ID +
                " WHERE p." + COLUMN_POST_ID + " = ?";
        return db.rawQuery(query, new String[]{String.valueOf(postId)});
    }

    // ==================== MÉTODOS PARA CURTIDAS ====================

    public boolean usuarioCurtiuPost(int postId, int usuarioId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_CURTIDAS +
                " WHERE " + COLUMN_POST_ID_CURTIDA + " = ? AND " +
                COLUMN_USUARIO_ID_CURTIDA + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(postId), String.valueOf(usuarioId)});

        boolean curtiu = cursor.getCount() > 0;
        cursor.close();
        db.close();

        return curtiu;
    }

    public boolean curtirPost(int postId, int usuarioId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_POST_ID_CURTIDA, postId);
        values.put(COLUMN_USUARIO_ID_CURTIDA, usuarioId);

        long result = db.insert(TABLE_CURTIDAS, null, values);

        if (result != -1) {
            db.execSQL("UPDATE " + TABLE_POSTS +
                    " SET " + COLUMN_TOTAL_CURTIDAS + " = " + COLUMN_TOTAL_CURTIDAS + " + 1" +
                    " WHERE " + COLUMN_POST_ID + " = ?", new String[]{String.valueOf(postId)});
        }

        db.close();
        return result != -1;
    }

    public boolean descurtirPost(int postId, int usuarioId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_CURTIDAS,
                COLUMN_POST_ID_CURTIDA + " = ? AND " + COLUMN_USUARIO_ID_CURTIDA + " = ?",
                new String[]{String.valueOf(postId), String.valueOf(usuarioId)});

        if (result > 0) {
            db.execSQL("UPDATE " + TABLE_POSTS +
                    " SET " + COLUMN_TOTAL_CURTIDAS + " = " + COLUMN_TOTAL_CURTIDAS + " - 1" +
                    " WHERE " + COLUMN_POST_ID + " = ?", new String[]{String.valueOf(postId)});
        }

        db.close();
        return result > 0;
    }

    public int getTotalCurtidas(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_TOTAL_CURTIDAS + " FROM " + TABLE_POSTS +
                " WHERE " + COLUMN_POST_ID + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(postId)});

        int total = 0;
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_TOTAL_CURTIDAS);
            if (columnIndex != -1) {
                total = cursor.getInt(columnIndex);
            }
        }

        cursor.close();
        db.close();
        return total;
    }

    // ==================== MÉTODOS PARA COMENTÁRIOS ====================

    public boolean adicionarComentario(int postId, int usuarioId, String comentario) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_POST_ID_COMENTARIO, postId);
        values.put(COLUMN_USUARIO_ID_COMENTARIO, usuarioId);
        values.put(COLUMN_COMENTARIO, comentario);
        long result = db.insert(TABLE_COMENTARIOS, null, values);
        db.close();
        return result != -1;
    }

    public Cursor getComentariosPorPost(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT c.*, u." + COLUMN_NOME_PUBLICO + ", u." + COLUMN_FOTO +
                " FROM " + TABLE_COMENTARIOS + " c" +
                " INNER JOIN " + TABLE_USUARIOS + " u ON c." + COLUMN_USUARIO_ID_COMENTARIO + " = u." + COLUMN_ID +
                " WHERE c." + COLUMN_POST_ID_COMENTARIO + " = ?" +
                " ORDER BY c." + COLUMN_DATA_HORA_COMENTARIO + " DESC";
        return db.rawQuery(query, new String[]{String.valueOf(postId)});
    }

    public int getTotalComentarios(int postId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_COMENTARIOS + " WHERE " + COLUMN_POST_ID_COMENTARIO + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(postId)});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public boolean deletarComentario(int comentarioId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_COMENTARIOS,
                COLUMN_COMENTARIO_ID + " = ?",
                new String[]{String.valueOf(comentarioId)});
        db.close();
        return result > 0;
    }

    // ==================== MÉTODOS PARA RECUPERAR DADOS DO USUÁRIO ====================

    public int getUsuarioId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_ID + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        int id = -1;
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_ID);
            if (columnIndex != -1) {
                id = cursor.getInt(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return id;
    }

    public String getNomePublico(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_NOME_PUBLICO + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        String nome = "";
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_NOME_PUBLICO);
            if (columnIndex != -1) {
                nome = cursor.getString(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return nome;
    }

    public String getNomeCompleto(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_NOME_COMPLETO + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        String nome = "";
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_NOME_COMPLETO);
            if (columnIndex != -1) {
                nome = cursor.getString(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return nome;
    }

    public String getCurso(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_CURSO + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        String curso = "";
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_CURSO);
            if (columnIndex != -1) {
                curso = cursor.getString(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return curso;
    }

    public int getIdade(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_IDADE + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        int idade = 0;
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_IDADE);
            if (columnIndex != -1) {
                idade = cursor.getInt(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return idade;
    }

    public String getFotoPath(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT " + COLUMN_FOTO + " FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_EMAIL + " = ?";
        Cursor cursor = db.rawQuery(query, new String[]{email});
        String fotoPath = null;
        if (cursor.moveToFirst()) {
            int columnIndex = cursor.getColumnIndex(COLUMN_FOTO);
            if (columnIndex != -1) {
                fotoPath = cursor.getString(columnIndex);
            }
        }
        cursor.close();
        db.close();
        return fotoPath;
    }

    public Cursor getAllUsuarios() {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIOS;
        return db.rawQuery(query, null);
    }

    // ==================== MÉTODOS DE ATUALIZAÇÃO ====================

    public boolean atualizarUsuario(String email, String nomeCompleto, String nomePublico,
                                    int idade, String curso, String fotoPath) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NOME_COMPLETO, nomeCompleto);
        values.put(COLUMN_NOME_PUBLICO, nomePublico);
        values.put(COLUMN_IDADE, idade);
        values.put(COLUMN_CURSO, curso);
        if (fotoPath != null) {
            values.put(COLUMN_FOTO, fotoPath);
        }
        int result = db.update(TABLE_USUARIOS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();
        return result > 0;
    }

    public boolean atualizarSenha(String email, String novaSenha) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_SENHA, novaSenha);
        int result = db.update(TABLE_USUARIOS, values, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();
        return result > 0;
    }

    // ==================== MÉTODOS DE REMOÇÃO ====================

    public boolean deletarUsuario(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_USUARIOS, COLUMN_EMAIL + " = ?", new String[]{email});
        db.close();
        return result > 0;
    }

    public boolean deletarUsuario(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_USUARIOS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return result > 0;
    }

    // ==================== MÉTODOS DE CONTAGEM ====================

    public int getTotalUsuarios() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USUARIOS, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    // ==================== MÉTODOS DE BUSCA ====================

    public Cursor buscarUsuariosPorNome(String nomePesquisa) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIOS +
                " WHERE " + COLUMN_NOME_PUBLICO + " LIKE ? OR " +
                COLUMN_NOME_COMPLETO + " LIKE ?";
        String[] args = new String[]{"%" + nomePesquisa + "%", "%" + nomePesquisa + "%"};
        return db.rawQuery(query, args);
    }

    public Cursor buscarUsuariosPorCurso(String curso) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_USUARIOS + " WHERE " + COLUMN_CURSO + " = ?";
        return db.rawQuery(query, new String[]{curso});
    }
}