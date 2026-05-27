package com.example.ap3;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivityComentarios extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private LinearLayout layoutComentarios;
    private EditText edtComentario;
    private ImageButton btnEnviar;
    private ImageButton btnVoltar;

    private int postId;
    private int usuarioId;
    private String usuarioNome;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_comentarios);

        // Recuperar dados enviados da tela de feed
        postId = getIntent().getIntExtra("post_id", -1);
        usuarioId = getIntent().getIntExtra("usuario_id", -1);
        usuarioNome = getIntent().getStringExtra("usuario_nome");

        if (postId == -1 || usuarioId == -1) {
            Toast.makeText(this, "Erro ao carregar comentários", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        databaseHelper = new DatabaseHelper(this);

        // Inicializar views
        layoutComentarios = findViewById(R.id.layoutComentarios);
        edtComentario = findViewById(R.id.edtComentario);
        btnEnviar = findViewById(R.id.btnEnviar);
        btnVoltar = findViewById(R.id.btnVoltar);

        // Carregar informações do post original
        carregarPostOriginal();

        // Carregar comentários existentes
        carregarComentarios();

        // Configurar botão voltar
        btnVoltar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        // Configurar botão enviar comentário
        btnEnviar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                enviarComentario();
            }
        });
    }

    private void carregarPostOriginal() {
        Cursor cursor = databaseHelper.getPostPorId(postId);

        if (cursor != null && cursor.moveToFirst()) {
            // Pegar views do post original
            ViewGroup postOriginalView = (ViewGroup) findViewById(R.id.layoutPostOriginal);

            TextView txtNomeUsuario = postOriginalView.findViewById(R.id.txtPostNomeUsuario);
            TextView txtUserAt = postOriginalView.findViewById(R.id.txtPostUserAt);
            TextView txtTextoPost = postOriginalView.findViewById(R.id.txtPostTexto);
            ImageView imgPerfil = postOriginalView.findViewById(R.id.imgPostPerfil);

            // Pegar dados do cursor
            int nomeIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NOME_PUBLICO);
            int textoIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_TEXTO);

            String nomeUsuario = "";
            String textoPost = "";

            if (nomeIndex != -1) nomeUsuario = cursor.getString(nomeIndex);
            if (textoIndex != -1) textoPost = cursor.getString(textoIndex);

            // Preencher views
            txtNomeUsuario.setText(nomeUsuario);
            txtUserAt.setText("@" + nomeUsuario.toLowerCase().replace(" ", ""));
            txtTextoPost.setText(textoPost);

            cursor.close();
        }
    }

    private void carregarComentarios() {
        // Limpar comentários antigos
        layoutComentarios.removeAllViews();

        // Buscar comentários do banco
        Cursor cursor = databaseHelper.getComentariosPorPost(postId);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                // Pegar dados do comentário
                int nomeIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NOME_PUBLICO);
                int comentarioIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_COMENTARIO);

                String nomeUsuario = "";
                String textoComentario = "";

                if (nomeIndex != -1) nomeUsuario = cursor.getString(nomeIndex);
                if (comentarioIndex != -1) textoComentario = cursor.getString(comentarioIndex);

                // Criar view do comentário
                View comentarioView = getLayoutInflater().inflate(R.layout.item_comentario, null);

                TextView txtNome = comentarioView.findViewById(R.id.txtComentarioNome);
                TextView txtTexto = comentarioView.findViewById(R.id.txtComentarioTexto);
                ImageView imgPerfil = comentarioView.findViewById(R.id.imgComentarioPerfil);

                txtNome.setText(nomeUsuario);
                txtTexto.setText(textoComentario);

                layoutComentarios.addView(comentarioView);

            } while (cursor.moveToNext());
            cursor.close();
        } else {
            // Mostrar mensagem se não houver comentários
            TextView msgView = new TextView(this);
            msgView.setText("Nenhum comentário ainda. Seja o primeiro a comentar!");
            msgView.setPadding(20, 30, 20, 30);
            msgView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            msgView.setTextColor(getResources().getColor(android.R.color.darker_gray));
            layoutComentarios.addView(msgView);
        }
    }

    private void enviarComentario() {
        String comentario = edtComentario.getText().toString().trim();

        if (comentario.isEmpty()) {
            edtComentario.setError("Digite um comentário");
            return;
        }

        // Salvar comentário no banco
        if (databaseHelper.adicionarComentario(postId, usuarioId, comentario)) {
            Toast.makeText(this, "Comentário adicionado!", Toast.LENGTH_SHORT).show();
            edtComentario.setText(""); // Limpar campo
            carregarComentarios(); // Recarregar lista de comentários
        } else {
            Toast.makeText(this, "Erro ao adicionar comentário", Toast.LENGTH_SHORT).show();
        }
    }
}