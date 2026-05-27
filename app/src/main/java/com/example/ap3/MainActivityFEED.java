package com.example.ap3;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivityFEED extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private LinearLayout feedContainer;
    private int usuarioId;
    private String usuarioNome;
    private String usuarioEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.feed_post);

        usuarioId = getIntent().getIntExtra("user_id", 1);
        usuarioNome = getIntent().getStringExtra("user_nome");
        usuarioEmail = getIntent().getStringExtra("user_email");

        if (usuarioId == 1 && usuarioNome == null) {
            buscarUsuarioTeste();
        }

        databaseHelper = new DatabaseHelper(this);
        feedContainer = findViewById(R.id.feedContainer);

        ImageButton btnCreatePost = findViewById(R.id.btnCreatePost);
        btnCreatePost.setOnClickListener(v -> mostrarDialogCriarPost());

        carregarPosts();
    }

    private void buscarUsuarioTeste() {
        Cursor cursor = databaseHelper.getAllUsuarios();
        if (cursor != null && cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_ID);
            int nomeIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NOME_PUBLICO);
            int emailIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_EMAIL);

            if (idIndex != -1) usuarioId = cursor.getInt(idIndex);
            if (nomeIndex != -1) usuarioNome = cursor.getString(nomeIndex);
            if (emailIndex != -1) usuarioEmail = cursor.getString(emailIndex);
            cursor.close();
        }
    }

    private void carregarPosts() {
        feedContainer.removeAllViews();
        Cursor cursor = databaseHelper.getAllPosts();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                int postIdIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_POST_ID);
                int textoIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_TEXTO);
                int nomeIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_NOME_PUBLICO);
                int curtidasIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_TOTAL_CURTIDAS);
                int imagemIndex = cursor.getColumnIndex(DatabaseHelper.COLUMN_IMAGEM);

                if (postIdIndex == -1 || textoIndex == -1 || nomeIndex == -1) {
                    continue;
                }

                int postId = cursor.getInt(postIdIndex);
                String texto = cursor.getString(textoIndex);
                String nomeUsuario = cursor.getString(nomeIndex);
                int totalCurtidas = (curtidasIndex != -1) ? cursor.getInt(curtidasIndex) : 0;
                String imagemPath = (imagemIndex != -1) ? cursor.getString(imagemIndex) : null;

                boolean usuarioCurtiu = databaseHelper.usuarioCurtiuPost(postId, usuarioId);
                Cursor comentariosCursor = databaseHelper.getComentariosPorPost(postId);

                View postView = criarPostView(postId, nomeUsuario, texto, totalCurtidas, usuarioCurtiu, comentariosCursor);
                feedContainer.addView(postView);

                if (comentariosCursor != null) {
                    comentariosCursor.close();
                }
            } while (cursor.moveToNext());
            cursor.close();
        } else {
            TextView msgView = new TextView(this);
            msgView.setText("Nenhum post ainda. Clique no + para criar o primeiro post!");
            msgView.setPadding(20, 50, 20, 50);
            msgView.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
            feedContainer.addView(msgView);
        }
    }

    private View criarPostView(final int postId, String nomeUsuario, String texto,
                               int totalCurtidas, boolean usuarioCurtiu,
                               Cursor comentariosCursor) {
        View postView = LayoutInflater.from(this).inflate(R.layout.item_post, null);

        TextView txtNomeUsuario = postView.findViewById(R.id.txtNomeUsuario);
        TextView txtTextoPost = postView.findViewById(R.id.txtTextoPost);
        TextView txtLikes = postView.findViewById(R.id.txtLikes);
        Button btnLike = postView.findViewById(R.id.btnLike);
        Button btnComentar = postView.findViewById(R.id.btnComentar);
        LinearLayout comentariosContainer = postView.findViewById(R.id.comentariosContainer);

        txtNomeUsuario.setText(nomeUsuario);
        txtTextoPost.setText(texto);
        txtLikes.setText(totalCurtidas + " curtidas");
        btnLike.setText(usuarioCurtiu ? "Descurtir" : "Curtir");

        btnLike.setOnClickListener(v -> {
            if (databaseHelper.usuarioCurtiuPost(postId, usuarioId)) {
                databaseHelper.descurtirPost(postId, usuarioId);
                btnLike.setText("Curtir");
                int novoTotal = databaseHelper.getTotalCurtidas(postId);
                txtLikes.setText(novoTotal + " curtidas");
            } else {
                databaseHelper.curtirPost(postId, usuarioId);
                btnLike.setText("Descurtir");
                int novoTotal = databaseHelper.getTotalCurtidas(postId);
                txtLikes.setText(novoTotal + " curtidas");
            }
        });

        btnComentar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivityFEED.this, MainActivityComentarios.class);
            intent.putExtra("post_id", postId);
            intent.putExtra("usuario_id", usuarioId);
            intent.putExtra("usuario_nome", usuarioNome);
            startActivity(intent);
        });

        if (comentariosCursor != null && comentariosCursor.moveToFirst()) {
            do {
                int nomeIndex = comentariosCursor.getColumnIndex(DatabaseHelper.COLUMN_NOME_PUBLICO);
                int comentarioIndex = comentariosCursor.getColumnIndex(DatabaseHelper.COLUMN_COMENTARIO);

                if (nomeIndex != -1 && comentarioIndex != -1) {
                    String nome = comentariosCursor.getString(nomeIndex);
                    String comentario = comentariosCursor.getString(comentarioIndex);

                    TextView comentarioView = new TextView(this);
                    comentarioView.setText(nome + ": " + comentario);
                    comentarioView.setPadding(0, 8, 0, 8);
                    comentarioView.setTextSize(14);
                    comentariosContainer.addView(comentarioView);
                }
            } while (comentariosCursor.moveToNext());
        }

        return postView;
    }

    private void mostrarDialogCriarPost() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Criar Novo Post");

        final EditText input = new EditText(this);
        input.setHint("O que você está pensando?");
        input.setPadding(50, 30, 50, 30);

        builder.setView(input);
        builder.setPositiveButton("Publicar", (dialog, which) -> {
            String texto = input.getText().toString().trim();
            if (!texto.isEmpty()) {
                if (databaseHelper.criarPost(usuarioId, texto)) {
                    Toast.makeText(this, "Post publicado!", Toast.LENGTH_SHORT).show();
                    carregarPosts();
                } else {
                    Toast.makeText(this, "Erro ao publicar post", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Digite algo para publicar", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarPosts();
    }
}