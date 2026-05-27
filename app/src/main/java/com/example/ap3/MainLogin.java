// MainActivityLogin.java
package com.example.ap3;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainLogin extends AppCompatActivity {

    private EditText editEmail, editSenha;
    private Button btnLogin, btnCadastro;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.tela_login);

        // Inicializar DatabaseHelper
        databaseHelper = new DatabaseHelper(this);

        // Inicializar views
        editEmail = findViewById(R.id.editEmail);
        editSenha = findViewById(R.id.editSenha);
        btnLogin = findViewById(R.id.btnLogin);
        btnCadastro = findViewById(R.id.btnCadastro);

        // Configurar clique do botão login
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                realizarLogin();
            }
        });

        // Configurar clique do botão cadastro
        btnCadastro.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mudarTelaCadastro();
            }
        });
    }

    private void realizarLogin() {
        // Pegar valores dos campos
        String email = editEmail.getText().toString().trim();
        String senha = editSenha.getText().toString().trim();

        // Validar campos
        if (email.isEmpty()) {
            editEmail.setError("Email é obrigatório");
            editEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            editEmail.setError("Email inválido");
            editEmail.requestFocus();
            return;
        }

        if (senha.isEmpty()) {
            editSenha.setError("Senha é obrigatória");
            editSenha.requestFocus();
            return;
        }

        if (senha.length() < 6) {
            editSenha.setError("Senha deve ter no mínimo 6 caracteres");
            editSenha.requestFocus();
            return;
        }

        // Verificar se email existe no banco
        if (!databaseHelper.emailExiste(email)) {
            editEmail.setError("Email não cadastrado");
            editEmail.requestFocus();
            Toast.makeText(this, "Email não encontrado. Faça seu cadastro primeiro.", Toast.LENGTH_LONG).show();
            return;
        }

        // Validar login no banco de dados
        boolean loginValido = databaseHelper.validarLogin(email, senha);

        if (loginValido) {
            // Login bem sucedido
            Toast.makeText(this, "Login realizado com sucesso!", Toast.LENGTH_SHORT).show();

            // Limpar campos
            limparCampos();

            // Redirecionar para tela de feed
            Intent intent = new Intent(MainLogin.this, MainActivityFEED.class);
            // Opcional: passar dados do usuário para próxima tela
            intent.putExtra("email_usuario", email);
            startActivity(intent);
            finish(); // Finaliza a tela de login
        } else {
            // Senha incorreta
            editSenha.setError("Senha incorreta");
            editSenha.requestFocus();
            Toast.makeText(this, "Senha incorreta. Tente novamente.", Toast.LENGTH_LONG).show();
        }
    }

    private void mudarTelaCadastro() {
        Intent intent = new Intent(MainLogin.this, MainActivityCadastro.class);
        startActivity(intent);
        // Não finaliza a tela de login para permitir voltar
    }

    private void limparCampos() {
        editEmail.setText("");
        editSenha.setText("");
    }
}